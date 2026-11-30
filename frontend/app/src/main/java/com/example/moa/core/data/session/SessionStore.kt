package com.example.moa.core.data.session

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.moa.core.model.User
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/** Tokens + user returned by /auth/login, /auth/signup and /auth/refresh. */
data class Session(
    /** Sent as `Authorization: Bearer <idToken>`; valid ~1 hour. */
    val idToken: String,
    /** Traded at /auth/refresh for a new idToken. */
    val refreshToken: String,
    val user: User,
)

/**
 * Keeps the logged-in session in memory and on disk, so the user stays logged in across restarts.
 *
 * On disk every value is encrypted with an AES-GCM key from the Android Keystore ([KeystoreCipher])
 * before it goes into SharedPreferences. This file is excluded from backups (see backup_rules.xml and
 * data_extraction_rules.xml in res/xml):
 * the Keystore key can't be backed up, so restored data could never be decrypted anyway.
 *
 * Reads are synchronous because OkHttp interceptors need them; the decrypted session is cached in memory.
 */
class SessionStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val cipher = KeystoreCipher(KEY_ALIAS)

    private val _session = MutableStateFlow(loadInitialSession())

    /** Current session, or null when logged out. */
    val session: StateFlow<Session?> = _session.asStateFlow()

    val current: Session? get() = _session.value
    val isLoggedIn: Boolean get() = _session.value != null

    private val _expired = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** Emits when the session could not be refreshed → the app must send the user to Login. */
    val expired: SharedFlow<Unit> = _expired.asSharedFlow()

    @Synchronized
    fun save(session: Session) {
        prefs.edit {
            putEncrypted(KEY_ID_TOKEN, session.idToken)
            putEncrypted(KEY_REFRESH_TOKEN, session.refreshToken)
            putEncrypted(KEY_UID, session.user.uid)
            putEncrypted(KEY_NAME, session.user.name)
            putEncrypted(KEY_EMAIL, session.user.email)
        }
        _session.value = session
    }

    /** After /auth/refresh: same user, new tokens. */
    @Synchronized
    fun updateTokens(idToken: String, refreshToken: String) {
        val current = _session.value ?: return
        save(current.copy(idToken = idToken, refreshToken = refreshToken))
    }

    @Synchronized
    fun clear() {
        prefs.edit { clear() }
        _session.value = null
    }

    /** Refresh failed: forget the session and tell the UI to go back to Login. */
    fun expire() {
        clear()
        _expired.tryEmit(Unit)
    }

    private fun loadInitialSession(): Session? {
        // v1 stored the tokens unencrypted: delete that file (the user logs in once more).
        appContext.deleteSharedPreferences(LEGACY_PREFS_NAME)

        if (!prefs.contains(KEY_ID_TOKEN)) return null
        val session = readFromDisk()
        if (session == null) {
            // Unreadable (key reset, data from another device…): start clean.
            prefs.edit { clear() }
            cipher.deleteKey()
        }
        return session
    }

    private fun readFromDisk(): Session? {
        val idToken = getDecrypted(KEY_ID_TOKEN) ?: return null
        val refreshToken = getDecrypted(KEY_REFRESH_TOKEN) ?: return null
        return Session(
            idToken = idToken,
            refreshToken = refreshToken,
            user = User(
                uid = getDecrypted(KEY_UID).orEmpty(),
                name = getDecrypted(KEY_NAME).orEmpty(),
                email = getDecrypted(KEY_EMAIL).orEmpty(),
            ),
        )
    }

    private fun SharedPreferences.Editor.putEncrypted(key: String, value: String) {
        putString(key, cipher.encrypt(value))
    }

    private fun getDecrypted(key: String): String? = prefs.getString(key, null)?.let(cipher::decrypt)

    private companion object {
        /** Must match the <exclude> entries in res/xml/backup_rules.xml and data_extraction_rules.xml. */
        const val PREFS_NAME = "moa_session_v2"
        const val LEGACY_PREFS_NAME = "moa_session"
        const val KEY_ALIAS = "moa_session_key"
        const val KEY_ID_TOKEN = "id_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_UID = "uid"
        const val KEY_NAME = "name"
        const val KEY_EMAIL = "email"
    }
}
