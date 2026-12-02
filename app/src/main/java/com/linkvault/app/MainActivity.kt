package com.linkvault.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.linkvault.app.clipboard.ClipboardWatcher
import com.linkvault.app.share.ShareHandler
import com.linkvault.app.ui.LinkVaultRoot
import com.linkvault.app.ui.theme.LinkVaultTheme
import com.linkvault.app.utils.ThemeMode
import com.linkvault.app.viewmodel.LinkViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LinkViewModel by viewModels()
    private lateinit var clipboardWatcher: ClipboardWatcher

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        clipboardWatcher = ClipboardWatcher(
            context = this,
            store = viewModel.settings,
            isEnabled = { viewModel.detectionEnabled.value },
            onClipText = viewModel::onClipboardText
        )

        // Handle a share only on a fresh launch, not after rotation / process restore.
        if (savedInstanceState == null) handleShare(intent)

        setContent {
            val mode by viewModel.themeMode.collectAsStateWithLifecycle()
            val dark = when (mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            LinkVaultTheme(darkTheme = dark) {
                LinkVaultRoot(viewModel)
            }
        }
    }

    /** App already running (singleTask) and the user shares another link to it. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShare(intent)
    }

    override fun onResume() {
        super.onResume()
        clipboardWatcher.start()
    }

    override fun onPause() {
        clipboardWatcher.stop()
        super.onPause()
    }

    /**
     * Android 10+ lets only the focused app read the clipboard. Once we have window
     * focus, look at what the user copied while they were away (e.g. in Facebook).
     */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) clipboardWatcher.checkNow()
    }

    private fun handleShare(intent: Intent?) {
        if (!ShareHandler.isShareIntent(intent)) return
        viewModel.onSharedText(ShareHandler.sharedText(intent))
        // Consume it so it is not processed again.
        intent?.action = null
    }
}
