package com.linkvault.app.share

import android.content.Intent

/** Reads text delivered through ACTION_SEND (Facebook > Share > LinkVault). */
object ShareHandler {

    /** Returns the shared text, or null when [intent] is not a text share. */
    fun sharedText(intent: Intent?): String? {
        if (intent == null || intent.action != Intent.ACTION_SEND) return null
        val type = intent.type ?: return null
        if (!type.startsWith("text/")) return null
        return intent.getStringExtra(Intent.EXTRA_TEXT)
    }

    /** True if this intent is a share request (even if its text turns out to be empty). */
    fun isShareIntent(intent: Intent?): Boolean =
        intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true
}
