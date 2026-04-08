package com.whidpdonk.hadre.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.whidpdonk.hadre.MainActivity
import com.whidpdonk.hadre.R
import com.whidpdonk.hadre.data.repository.UserRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HadreFCMService : FirebaseMessagingService() {

    @Inject lateinit var userRepository: UserRepository

    companion object {
        const val CHANNEL_ID      = "hadre_messages"
        const val CHANNEL_NAME    = "New Messages"
        const val CHANNEL_DESC    = "Notifications for new Hadre messages"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        CoroutineScope(Dispatchers.IO).launch {
            try { userRepository.updateFcmToken(token) } catch (_: Exception) {}
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val data         = message.data
        val title        = message.notification?.title ?: data["senderName"] ?: "New Message"
        val body         = message.notification?.body  ?: data["text"] ?: ""
        val convId       = data["conversationId"] ?: ""
        val otherUid     = data["senderId"] ?: ""

        showNotification(title, body, convId, otherUid)
    }

    private fun showNotification(
        title: String,
        body: String,
        conversationId: String,
        otherUserId: String
    ) {
        val notifManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create channel (required for API 26+)
        val channel = NotificationChannel(
            CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description    = CHANNEL_DESC
            enableVibration(true)
            setShowBadge(true)
        }
        notifManager.createNotificationChannel(channel)

        // Deep-link intent to open the conversation
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("conversationId", conversationId)
            putExtra("otherUserId",    otherUserId)
        }
        val pendingIntent = PendingIntent.getActivity(
            this, conversationId.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_email) // replace with app icon
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            .setVibrate(longArrayOf(0, 250, 100, 250))
            .setContentIntent(pendingIntent)
            .build()

        notifManager.notify(conversationId.hashCode(), notification)
    }
}
