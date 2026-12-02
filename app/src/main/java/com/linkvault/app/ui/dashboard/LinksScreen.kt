package com.linkvault.app.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.linkvault.app.ui.components.ConfirmDialog
import com.linkvault.app.ui.components.EmptyState
import com.linkvault.app.ui.components.LinkItemCard
import com.linkvault.app.ui.components.SearchField
import com.linkvault.app.viewmodel.LinkUiState

@Composable
fun LinksScreen(
    state: LinkUiState,
    onQueryChange: (String) -> Unit,
    onToggle: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onDeselectAll: () -> Unit,
    onCopyAll: () -> Unit,
    onCopySelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onCopy: (String) -> Unit,
    onDelete: (Long) -> Unit
) {
    var confirmDeleteSelected by rememberSaveable { mutableStateOf(false) }
    val searching = state.query.isNotBlank()

    if (confirmDeleteSelected) {
        ConfirmDialog(
            title = "Delete selected links?",
            message = "${state.selectedCount} link(s) will be permanently deleted.",
            confirmLabel = "Delete",
            onConfirm = {
                confirmDeleteSelected = false
                onDeleteSelected()
            },
            onDismiss = { confirmDeleteSelected = false }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Saved Links", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${state.total} saved - ${state.selectedCount} selected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { SearchField(state.query, onQueryChange) }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = if (state.allVisibleSelected) onDeselectAll else onSelectAll,
                        enabled = state.items.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            if (state.allVisibleSelected) Icons.Default.Deselect else Icons.Default.SelectAll,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(if (state.allVisibleSelected) "  Deselect All" else "  Select All")
                    }
                    Button(
                        onClick = onCopyAll,
                        enabled = state.total > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  Copy All")
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = onCopySelected,
                        enabled = state.selectedCount > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  Copy Selected")
                    }
                    FilledTonalButton(
                        onClick = { confirmDeleteSelected = true },
                        enabled = state.selectedCount > 0,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  Delete Selected")
                    }
                }
            }
        }

        if (state.items.isEmpty()) {
            item { EmptyState(searching = searching) }
        } else {
            items(state.items, key = { it.id }) { item ->
                LinkItemCard(
                    item = item,
                    onToggle = { onToggle(item.id) },
                    onCopy = { onCopy(item.url) },
                    onDelete = { onDelete(item.id) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}
