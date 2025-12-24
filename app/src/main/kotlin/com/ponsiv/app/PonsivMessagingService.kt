package com.ponsiv.app

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ponsiv.infrastructure.support.NotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PonsivMessagingService : FirebaseMessagingService() {

    @Inject lateinit var notificationHelper: NotificationHelper

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: "Nuevo mensaje"
        val body = message.notification?.body ?: message.data["body"] ?: "Tienes un mensaje nuevo"
        notificationHelper.notifyMessage(title, body)
    }
}
