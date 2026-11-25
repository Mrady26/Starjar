package com.example.starjar.ui

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.starjar.R
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Creates a backup file and opens Android's share sheet (Drive, WhatsApp, email...).
 * Returns the id of an error message, or null if all went well.
 */
suspend fun shareBackup(context: Context, vm: AppViewModel): Int? {
    return try {
        val dir = File(context.cacheDir, "backups").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val file = File(dir, "starjar-backup-$stamp.zip")
        file.outputStream().use { vm.backup.export(it) }
        vm.prefs.lastBackupAt = System.currentTimeMillis()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, context.getString(R.string.backup_share_title)))
        null
    } catch (e: Exception) {
        R.string.backup_failed
    }
}
