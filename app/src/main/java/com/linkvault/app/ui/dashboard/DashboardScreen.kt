package com.linkvault.app.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.linkvault.app.ui.components.EmptyState
import com.linkvault.app.ui.components.LinkItemCard
import com.linkvault.app.ui.components.SearchField
import com.linkvault.app.ui.components.StatCard
import com.linkvault.app.ui.components.StatusCard
import com.linkvault.app.viewmodel.LinkUiState

private const val RECENT_LIMIT = 5

@Composable
fun DashboardScreen(
    state: LinkUiState,
    detectionEnabled: Boolean,
    onQueryChange: (String) -> Unit,
    onCopyAll: () -> Unit,
    onExport: () -> Unit,
    onViewAll: () -> Unit,
    onToggle: (Long) -> Unit,
    onCopy: (String) -> Unit,
    onDelete: (Long) -> Unit
) {
    val searching = state.query.isNotBlank()
    // While searching show every match; otherwise just the most recent few.
    val visible = if (searching) state.items else state.items.take(RECENT_LIMIT)

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            androidx.compose.foundation.layout.Column {
                Text("LinkVault", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Your Facebook link collection",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    title = "Total saved links",
                    value = state.total.toString(),
                    icon = Icons.Default.Link,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Selected links",
                    value = state.selectedCount.toString(),
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.weight(1f),
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    content = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        item { StatusCard(detectionEnabled) }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onCopyAll,
                    enabled = state.total > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("  Copy All")
                }
                FilledTonalButton(
                    onClick = onExport,
                    enabled = state.total > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("  Export TXT")
                }
            }
        }

        item { SearchField(state.query, onQueryChange) }

        item {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (searching) "Search results (${state.items.size})" else "Recent links",
                    style = MaterialTheme.typography.titleMedium
                )
                if (!searching && state.total > RECENT_LIMIT) {
                    TextButton(onClick = onViewAll) { Text("View all") }
                }
            }
        }

        if (visible.isEmpty()) {
            item { EmptyState(searching = searching) }
        } else {
            items(visible, key = { it.id }) { item ->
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
