package com.example.moa.core.push

import com.example.moa.core.di.AppContainer
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Receives Firebase Cloud Messaging events.
 *
 * moa-backend sends "notification" messages for new card payments ("₩5,600 at 스타벅스 강남점")
 * and 80% / 100% budget alerts:
 * - app in the background/closed → Android shows them itself (channel from the manifest);
 * - app open → [onMessageReceived] is called and we show them via [PushNotifications].
 */
class MoaMessagingService : FirebaseMessagingService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** FCM issued a (new) token for this phone: keep it and tell the backend, if someone is logged in. */
    override fun onRegistered(token: String) {
        AppContainer.pushTokenProvider.onTokenRegistered(token)
        scope.launch { AppContainer.pushRepository.registerToken(token) }
    }

    /** The token is no longer valid: forget it (a new one comes through [onRegistered]). */
    override fun onUnregistered(token: String) {
        AppContainer.pushTokenProvider.onTokenUnregistered()
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: return
        val body = message.notification?.body ?: message.data["body"].orEmpty()
        PushNotifications.show(applicationContext, title, body)
        // New data on the backend → let open screens (Home badge…) reload.
        PushEvents.notifyReceived()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
