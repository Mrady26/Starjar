package com.example.starjar.data

import android.content.Context

/** Small switches that live outside the database. */
class AppPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("app", Context.MODE_PRIVATE)

    var guideSeen: Boolean
        get() = prefs.getBoolean("guide_seen", false)
        set(value) { prefs.edit().putBoolean("guide_seen", value).apply() }

    /** Time of the last backup, or 0 if there has never been one. */
    var lastBackupAt: Long
        get() = prefs.getLong("last_backup_at", 0L)
        set(value) { prefs.edit().putLong("last_backup_at", value).apply() }
}
