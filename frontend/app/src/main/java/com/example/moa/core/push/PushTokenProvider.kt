package com.example.moa.core.push

import android.content.Context
import androidx.core.content.edit
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.cancellation.CancellationException

//dis phone's fcm token: the "address" moa-backend sends pushes to
interface PushTokenProvider {
    /** The current token, registering with FCM first if needed. Null if FCM is unavailable. */
    suspend fun currentToken(): String?

    /** Called by [MoaMessagingService.onRegistered] when FCM hands out a (new) token. */
    fun onTokenRegistered(token: String)

    /** Called by [MoaMessagingService.onUnregistered] when the token stops being valid. */
    fun onTokenUnregistered()
}

/**
 * firebase-messaging 26+ API: `FirebaseMessaging.register()` asks for a token, which then arrives
 * in `FirebaseMessagingService.onRegistered()` (the old `getToken()` / `onNewToken()` are deprecated).
 * There is no getter anymore, so the last token is kept here (app-private prefs, excluded from backup:
 * a token belongs to this device only).
 */
class FirebasePushTokenProvider(context: Context) : PushTokenProvider {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val token = MutableStateFlow(prefs.getString(KEY_TOKEN, null))

    override suspend fun currentToken(): String? {
        token.value?.let { return it }
        return try {
            FirebaseMessaging.getInstance().register().await()
            // The token is delivered asynchronously to MoaMessagingService.onRegistered().
            withTimeoutOrNull(REGISTER_TIMEOUT_MS) { token.filterNotNull().first() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null // no Google Play services, offline on first start…
        }
    }

    override fun onTokenRegistered(token: String) {
        prefs.edit { putString(KEY_TOKEN, token) }
        this.token.value = token
    }

    override fun onTokenUnregistered() {
        prefs.edit { remove(KEY_TOKEN) }
        token.value = null
    }

    private companion object {
        /** Must match the <exclude> entries in res/xml/backup_rules.xml and data_extraction_rules.xml. */
        const val PREFS_NAME = "moa_push"
        const val KEY_TOKEN = "fcm_token"
        const val REGISTER_TIMEOUT_MS = 15_000L
    }
}
