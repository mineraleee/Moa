package com.example.moa.core.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant

/**
 * Remembers when the user last read their notifications (on disk, survives restarts).
 * Notifications newer than [lastReadFlow] are unread.
 *
 * Local-only for now: when the backend gets a /notifications endpoint, read state moves there.
 */
class NotificationReadStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _lastReadFlow = MutableStateFlow(load())

    /** [Instant.EPOCH] until the user marks anything read → everything is unread on first install. */
    val lastReadFlow: StateFlow<Instant> = _lastReadFlow.asStateFlow()

    fun markAllRead() {
        val now = Instant.now()
        prefs.edit { putLong(KEY_LAST_READ, now.toEpochMilli()) }
        _lastReadFlow.value = now
    }

    private fun load(): Instant = Instant.ofEpochMilli(prefs.getLong(KEY_LAST_READ, 0L))

    private companion object {
        const val PREFS_NAME = "moa_notifications"
        const val KEY_LAST_READ = "last_read_timestamp"
    }
}
