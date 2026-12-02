package com.linkvault.app.clipboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.linkvault.app.utils.SettingsStore

/**
 * Watches the system clipboard while the Activity is in the foreground.
 *
 * Android 10+ only lets the app that currently has input focus read the clipboard,
 * so this is intentionally started in onResume and stopped in onPause. No background
 * access is attempted and no Accessibility Service is used.
 */
class ClipboardWatcher(
    context: Context,
    private val store: SettingsStore,
    private val isEnabled: () -> Boolean,
    private val onClipText: (String) -> Unit
) : ClipboardManager.OnPrimaryClipChangedListener {

    private val appContext = context.applicationContext
    private val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    private var registered = false

    fun start() {
        if (registered) return
        clipboard.addPrimaryClipChangedListener(this)
        registered = true
    }

    fun stop() {
        if (!registered) return
        clipboard.removePrimaryClipChangedListener(this)
        registered = false
    }

    /** Called when the window gains focus: picks up a link copied while we were in the background. */
    fun checkNow() = handle(force = false)

    override fun onPrimaryClipChanged() = handle(force = true)

    private fun handle(force: Boolean) {
        if (!isEnabled()) return
        try {
            val clip = clipboard.primaryClip ?: return
            if (clip.itemCount == 0) return
            val text = clip.getItemAt(0).coerceToText(appContext)?.toString() ?: return
            if (text.isBlank()) return

            // Ignore text that LinkVault itself just put on the clipboard (Copy All etc.).
            if (text == ownText) return
            ownText = null

            val hash = text.hashCode()
            if (!force && hash == store.lastClipHash) return
            store.lastClipHash = hash

            onClipText(text.take(MAX_CLIP_CHARS))
        } catch (e: Exception) {
            // Clipboard can be unavailable or throw SecurityException - never crash.
        }
    }

    companion object {
        private const val MAX_CLIP_CHARS = 100_000

        @Volatile
        internal var ownText: String? = null
    }
}

/** Writes text to the clipboard and tells the watcher to ignore it. */
object ClipboardHelper {
    fun copy(context: Context, text: String, label: String = "LinkVault") {
        val cm = context.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        ClipboardWatcher.ownText = text
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
