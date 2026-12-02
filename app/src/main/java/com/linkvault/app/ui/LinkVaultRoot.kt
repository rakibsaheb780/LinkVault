package com.linkvault.app.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.linkvault.app.R
import com.linkvault.app.ui.dashboard.DashboardScreen
import com.linkvault.app.ui.dashboard.LinksScreen
import com.linkvault.app.ui.dashboard.SplashScreen
import com.linkvault.app.ui.settings.SettingsScreen
import com.linkvault.app.utils.Exporter
import com.linkvault.app.viewmodel.LinkViewModel
import kotlinx.coroutines.launch

private object Routes {
    const val SPLASH = "splash"
    const val DASHBOARD = "dashboard"
    const val LINKS = "links"
    const val SETTINGS = "settings"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.DASHBOARD, "Dashboard", Icons.Default.Dashboard),
    Tab(Routes.LINKS, "Links", Icons.Default.Link),
    Tab(Routes.SETTINGS, "Settings", Icons.Default.Settings)
)

@Composable
fun LinkVaultRoot(vm: LinkViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val detection by vm.detectionEnabled.collectAsStateWithLifecycle()
    val theme by vm.themeMode.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    // Show one-shot messages (saved / copied / deleted ...).
    LaunchedEffect(Unit) {
        vm.messages.collect { message ->
            snackbar.currentSnackbarData?.dismiss()
            launch { snackbar.showSnackbar(message) }
        }
    }

    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route

    // ---- Export (TXT) ----
    var showExport by rememberSaveable { mutableStateOf(false) }
    var exportSelectedOnly by rememberSaveable { mutableStateOf(false) }
    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) vm.writeExport(uri, exportSelectedOnly)
    }

    val onExportClick: () -> Unit = {
        if (state.total == 0) {
            vm.postRes(R.string.msg_nothing_to_export)
        } else {
            exportSelectedOnly = state.selectedCount > 0
            showExport = true
        }
    }

    if (showExport) {
        AlertDialog(
            onDismissRequest = { showExport = false },
            title = { Text("Export links") },
            text = {
                Text(
                    if (exportSelectedOnly) {
                        "Export the ${state.selectedCount} selected link(s) as ${Exporter.FILE_NAME}."
                    } else {
                        "Export all ${state.total} link(s) as ${Exporter.FILE_NAME}, one per line."
                    }
                )
            },
            confirmButton = {
                Row {
                    TextButton(onClick = {
                        showExport = false
                        scope.launch {
                            val intent = vm.buildShareIntent(exportSelectedOnly)
                            try {
                                if (intent != null) context.startActivity(intent)
                                else vm.postRes(R.string.msg_export_failed)
                            } catch (e: ActivityNotFoundException) {
                                vm.postRes(R.string.msg_share_failed)
                            }
                        }
                    }) { Text("Share") }
                    TextButton(onClick = {
                        showExport = false
                        saveLauncher.launch(Exporter.FILE_NAME)
                    }) { Text("Save to device") }
                }
            },
            dismissButton = { TextButton(onClick = { showExport = false }) { Text("Cancel") } }
        )
    }

    fun goToTab(target: String) {
        nav.navigate(target) {
            popUpTo(Routes.DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (tabs.any { it.route == route }) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = { if (route != tab.route) goToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(onFinished = {
                    nav.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                })
            }
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    state = state,
                    detectionEnabled = detection,
                    onQueryChange = vm::setQuery,
                    onCopyAll = vm::copyAll,
                    onExport = onExportClick,
                    onViewAll = { goToTab(Routes.LINKS) },
                    onToggle = vm::toggleSelection,
                    onCopy = vm::copyOne,
                    onDelete = vm::deleteLink
                )
            }
            composable(Routes.LINKS) {
                LinksScreen(
                    state = state,
                    onQueryChange = vm::setQuery,
                    onToggle = vm::toggleSelection,
                    onSelectAll = vm::selectAllVisible,
                    onDeselectAll = vm::deselectAll,
                    onCopyAll = vm::copyAll,
                    onCopySelected = vm::copySelected,
                    onDeleteSelected = vm::deleteSelected,
                    onCopy = vm::copyOne,
                    onDelete = vm::deleteLink
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    themeMode = theme,
                    detectionEnabled = detection,
                    totalLinks = state.total,
                    onThemeChange = vm::setThemeMode,
                    onDetectionChange = vm::setDetectionEnabled,
                    onClearAll = vm::clearAll
                )
            }
        }
    }
}
