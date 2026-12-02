package com.linkvault.app.utils

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** TXT export helpers (Storage Access Framework save + share sheet). */
object Exporter {

    const val FILE_NAME = "LinkVault_Export.txt"

    /** Writes [text] to a user-chosen document [uri] (from ACTION_CREATE_DOCUMENT). */
    suspend fun writeToUri(context: Context, uri: Uri, text: String): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                val stream = context.contentResolver.openOutputStream(uri, "wt")
                    ?: error("Cannot open output stream")
                stream.use { it.write(text.toByteArray(Charsets.UTF_8)) }
            }.isSuccess
        }

    /** Writes the export to the app cache and returns a chooser Intent to share it. */
    suspend fun buildShareIntent(context: Context, text: String): Intent? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                val file = File(dir, FILE_NAME)
                file.writeText(text, Charsets.UTF_8)
                val uri = FileProvider.getUriForFile(
                    context, "${context.packageName}.fileprovider", file
                )
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, FILE_NAME)
                    clipData = ClipData.newRawUri(FILE_NAME, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                Intent.createChooser(send, FILE_NAME).apply {
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }.getOrNull()
        }
}
