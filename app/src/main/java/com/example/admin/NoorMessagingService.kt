package com.example.admin

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.util.UUID

/**
 * Receives real FCM push. Messages are sent data-only with high
 * priority (see [FcmSender]) so [onMessageReceived] runs and posts
 * the notification itself even when the app process was killed —
 * a notification-payload message would go straight to the system
 * tray in background and bypass the shared dedupe with the
 * Firestore listener fallback.
 */
class NoorMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        runCatching { AdminNotifications.updateFcmToken(this, token) }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val title = data["title"].orEmpty()
            .ifBlank { message.notification?.title.orEmpty() }
        val body = data["body"].orEmpty()
            .ifBlank { message.notification?.body.orEmpty() }
        val link = data["link"].orEmpty()
        val id = data["notificationId"].orEmpty()
            .ifBlank { message.messageId.orEmpty() }
            .ifBlank { UUID.randomUUID().toString() }
        runCatching {
            AdminNotifications.showNotification(this, id, title, body, link)
        }
    }
}
