package com.linkvault.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.linkvault.app.BuildConfig
import com.linkvault.app.ui.components.ConfirmDialog
import com.linkvault.app.utils.ThemeMode

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    detectionEnabled: Boolean,
    totalLinks: Int,
    onThemeChange: (ThemeMode) -> Unit,
    onDetectionChange: (Boolean) -> Unit,
    onClearAll: () -> Unit
) {
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }

    if (confirmClear) {
        ConfirmDialog(
            title = "Clear all data?",
            message = "All $totalLinks saved link(s) will be permanently deleted from this device. This cannot be undone.",
            confirmLabel = "Clear all",
            onConfirm = {
                confirmClear = false
                onClearAll()
            },
            onDismiss = { confirmClear = false }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("About LinkVault") },
            text = {
                Text(
                    "LinkVault ${BuildConfig.VERSION_NAME}\n\n" +
                        "Collect Facebook Reels, videos and post links one by one, then copy or " +
                        "export them all at once.\n\n" +
                        "Privacy: all links stay on this device. LinkVault has no internet access " +
                        "permission, does not upload anything and never asks for your Facebook login."
                )
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("OK") } }
        )
    }

    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        SettingsCard(title = "Appearance") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeChip("System", Icons.Default.SettingsBrightness, themeMode == ThemeMode.SYSTEM) {
                    onThemeChange(ThemeMode.SYSTEM)
                }
                ThemeChip("Light", Icons.Default.LightMode, themeMode == ThemeMode.LIGHT) {
                    onThemeChange(ThemeMode.LIGHT)
                }
                ThemeChip("Dark", Icons.Default.DarkMode, themeMode == ThemeMode.DARK) {
                    onThemeChange(ThemeMode.DARK)
                }
            }
        }

        SettingsCard(title = "Clipboard detection") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Auto-save copied links", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        if (detectionEnabled) "On" else "Off",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = detectionEnabled, onCheckedChange = onDetectionChange)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "How it works: while LinkVault is open and in front, it checks the clipboard. " +
                    "When you copy a Facebook link and return to LinkVault, the link is saved " +
                    "automatically.\n\n" +
                    "Android limitation: since Android 10, apps in the background cannot read the " +
                    "clipboard. LinkVault respects this and does not try to bypass it, so a link is " +
                    "saved only when LinkVault is on screen. Tip: in Facebook use Share > LinkVault " +
                    "to save a link without switching apps manually.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SettingsCard(title = "Data") {
            Button(
                onClick = { confirmClear = true },
                enabled = totalLinks > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("  Clear All Data")
            }
        }

        SettingsCard(title = "About") {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("App version", style = MaterialTheme.typography.bodyLarge)
                Text(
                    BuildConfig.VERSION_NAME,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { showAbout = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("  About LinkVault")
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ThemeChip(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) }
    )
}
