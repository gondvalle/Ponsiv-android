package com.ponsiv.infrastructure.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.serialization.kotlinx.json.json
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessagingRealtimeClient @Inject constructor() {
    private val client = HttpClient(CIO) {
        install(WebSockets)
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    fun connect(
        scope: CoroutineScope,
        userId: UUID,
        onEvent: suspend (String?) -> Unit
    ): Job {
        return scope.launch {
            while (isActive) {
                try {
                    val url = "ws://127.0.0.1:8000/ws/messages?userId=$userId"
                    client.webSocket(urlString = url) {
                        Timber.i("Realtime WS connected")
                        for (frame in incoming) {
                            if (frame is Frame.Text) {
                                onEvent(frame.readText())
                            } else {
                                onEvent(null)
                            }
                        }
                    }
                } catch (e: Exception) {
                    Timber.w(e, "Realtime WS error, retrying")
                    delay(3000)
                }
            }
        }
    }
}
