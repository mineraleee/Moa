package com.example.moa.core.push

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * App-wide signal: "a push from moa-backend just arrived while the app is open".
 *
 * A push means the backend has new data (a payment or a budget alert), so screens that show
 * that data (e.g. Home and its notification badge) listen here and reload quietly.
 */
object PushEvents {

    private val _received = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    val received: SharedFlow<Unit> = _received.asSharedFlow()

    /** Called from [MoaMessagingService.onMessageReceived] (any thread). */
    fun notifyReceived() {
        _received.tryEmit(Unit)
    }
}
