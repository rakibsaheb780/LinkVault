package com.linkvault.app.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.linkvault.app.R
import com.linkvault.app.clipboard.ClipboardHelper
import com.linkvault.app.data.database.LinkDatabase
import com.linkvault.app.data.repository.LinkRepository
import com.linkvault.app.data.repository.SaveResult
import com.linkvault.app.utils.Exporter
import com.linkvault.app.utils.SettingsStore
import com.linkvault.app.utils.ThemeMode
import com.linkvault.app.utils.UrlUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LinkItem(
    val id: Long,
    val url: String,
    val createdAt: Long,
    /** 1 = first link ever collected. */
    val number: Int,
    val selected: Boolean
)

data class LinkUiState(
    val items: List<LinkItem> = emptyList(),
    val total: Int = 0,
    val selectedCount: Int = 0,
    val query: String = "",
    val allVisibleSelected: Boolean = false
)

class LinkViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val repository = LinkRepository(LinkDatabase.get(application))

    val settings = SettingsStore(application)
    val themeMode: StateFlow<ThemeMode> = settings.themeMode
    val detectionEnabled: StateFlow<Boolean> = settings.detectionEnabled

    private val query = MutableStateFlow("")
    private val selectedIds = MutableStateFlow<Set<Long>>(emptySet())

    private val messageChannel = Channel<String>(Channel.BUFFERED)

    /** One-shot user messages (snackbar). Buffered, so messages sent before the UI is up are not lost. */
    val messages: Flow<String> = messageChannel.receiveAsFlow()

    val uiState: StateFlow<LinkUiState> =
        combine(repository.links, query, selectedIds) { links, q, selected ->
            val total = links.size
            val existing = links.asSequence().map { it.id }.toHashSet()
            val validSelected = selected.filterTo(HashSet()) { it in existing }
            val needle = q.trim()

            val items = ArrayList<LinkItem>(links.size)
            links.forEachIndexed { index, entity ->
                if (needle.isEmpty() || entity.url.contains(needle, ignoreCase = true)) {
                    items += LinkItem(
                        id = entity.id,
                        url = entity.url,
                        createdAt = entity.createdAt,
                        number = total - index,
                        selected = entity.id in validSelected
                    )
                }
            }
            LinkUiState(
                items = items,
                total = total,
                selectedCount = validSelected.size,
                query = q,
                allVisibleSelected = items.isNotEmpty() && items.all { it.selected }
            )
        }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LinkUiState())

    // region Saving

    /** Called when the clipboard changes (or is found changed on return to the app). */
    fun onClipboardText(text: String) {
        val links = UrlUtils.extractFacebookLinks(text)
        if (links.isEmpty()) return // Not a Facebook link: ignore silently.
        viewModelScope.launch {
            val result = repository.saveUrls(links)
            post(saveMessage(result))
        }
    }

    /** Called with the text of an ACTION_SEND intent. */
    fun onSharedText(text: String?) {
        val links = UrlUtils.extractFacebookLinks(text)
        if (links.isEmpty()) {
            post(app.getString(R.string.msg_no_valid_link))
            return
        }
        viewModelScope.launch {
            val result = repository.saveUrls(links)
            post(saveMessage(result))
        }
    }

    private fun saveMessage(result: SaveResult): String =
        if (result.added > 0) {
            app.resources.getQuantityString(R.plurals.msg_saved, result.added, result.added)
        } else {
            app.getString(R.string.msg_already_saved)
        }

    // endregion

    // region Search & selection

    fun setQuery(value: String) {
        query.value = value
    }

    fun toggleSelection(id: Long) {
        selectedIds.value = selectedIds.value.let { if (id in it) it - id else it + id }
    }

    /** Selects every link currently visible (respects the search filter). */
    fun selectAllVisible() {
        selectedIds.value = selectedIds.value + uiState.value.items.map { it.id }
    }

    fun deselectAll() {
        selectedIds.value = emptySet()
    }

    // endregion

    // region Copy

    fun copyAll() = copyLinks(selectedOnly = false)

    fun copySelected() = copyLinks(selectedOnly = true)

    private fun copyLinks(selectedOnly: Boolean) {
        viewModelScope.launch {
            if (selectedOnly && selectedIds.value.isEmpty()) {
                post(app.getString(R.string.msg_nothing_selected))
                return@launch
            }
            val urls = urlsInCollectionOrder(selectedOnly)
            if (urls.isEmpty()) {
                post(app.getString(R.string.msg_nothing_to_copy))
                return@launch
            }
            ClipboardHelper.copy(app, urls.joinToString("\n"))
            post(app.resources.getQuantityString(R.plurals.msg_copied, urls.size, urls.size))
        }
    }

    fun copyOne(url: String) {
        ClipboardHelper.copy(app, url)
        post(app.resources.getQuantityString(R.plurals.msg_copied, 1, 1))
    }

    /** URLs oldest-first, i.e. exactly the order in which they were collected. */
    private suspend fun urlsInCollectionOrder(selectedOnly: Boolean): List<String> {
        val all = repository.chronological()
        val ids = selectedIds.value
        return (if (selectedOnly) all.filter { it.id in ids } else all).map { it.url }
    }

    // endregion

    // region Delete

    fun deleteLink(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
            selectedIds.value = selectedIds.value - id
            post(app.resources.getQuantityString(R.plurals.msg_deleted, 1, 1))
        }
    }

    fun deleteSelected() {
        viewModelScope.launch {
            val ids = selectedIds.value
            if (ids.isEmpty()) {
                post(app.getString(R.string.msg_nothing_selected))
                return@launch
            }
            repository.deleteMany(ids)
            selectedIds.value = emptySet()
            post(app.resources.getQuantityString(R.plurals.msg_deleted, ids.size, ids.size))
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clear()
            selectedIds.value = emptySet()
            post(app.getString(R.string.msg_cleared))
        }
    }

    // endregion

    // region Export

    fun writeExport(uri: Uri, selectedOnly: Boolean) {
        viewModelScope.launch {
            val urls = urlsInCollectionOrder(selectedOnly)
            val ok = Exporter.writeToUri(app, uri, exportText(urls))
            post(app.getString(if (ok) R.string.msg_export_saved else R.string.msg_export_failed))
        }
    }

    suspend fun buildShareIntent(selectedOnly: Boolean): Intent? {
        val urls = urlsInCollectionOrder(selectedOnly)
        return Exporter.buildShareIntent(app, exportText(urls))
    }

    private fun exportText(urls: List<String>): String =
        if (urls.isEmpty()) "" else urls.joinToString("\n", postfix = "\n")

    // endregion

    // region Settings

    fun setThemeMode(mode: ThemeMode) = settings.setThemeMode(mode)

    fun setDetectionEnabled(enabled: Boolean) = settings.setDetectionEnabled(enabled)

    // endregion

    fun post(message: String) {
        messageChannel.trySend(message)
    }

    fun postRes(resId: Int) = post(app.getString(resId))
}
