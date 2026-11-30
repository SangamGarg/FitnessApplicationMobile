package com.muscleplay.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MusclePlayFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        latestFcmToken = token
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = applicationContext as? android.app.Application
                if (app != null) {
                    val container = com.muscleplay.app.core.di.AppContainer()
                    container.notificationRepository.registerCurrentDevice(fcmToken = token, force = true)
                }
            } catch (e: Throwable) {
                if (e is kotlinx.coroutines.CancellationException) throw e
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.data["title"]
            ?: message.notification?.title
            ?: "MusclePlay Update 🔥"

        val body = message.data["body"]
            ?: message.notification?.body
            ?: "You have a new fitness notification."

        val targetRoute = message.data["targetRoute"] ?: "notifications"

        showCustomNotification(this, title, body, targetRoute)
    }

    companion object {
        var latestFcmToken: String? = null

        fun showCustomNotification(
            context: Context,
            title: String,
            body: String,
            targetRoute: String = "notifications"
        ) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channelId = "muscleplay_custom_notifications_channel_v2"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    "MusclePlay Notifications",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Workout reminders, challenge alerts & community updates"
                    enableLights(true)
                    lightColor = 0xFFFF5722.toInt()
                    enableVibration(true)
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                }
                notificationManager.createNotificationChannel(channel)
            }

            val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                ?: Intent(context, MainActivity::class.java)

            launchIntent.apply {
                putExtra("targetRoute", targetRoute)
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                System.currentTimeMillis().toInt(),
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val pkgName = context.packageName

            // Collapsed Custom RemoteViews Layout
            val collapsedView = RemoteViews(pkgName, R.layout.notification_collapsed).apply {
                setTextViewText(R.id.notification_title, title)
                setTextViewText(R.id.notification_body, body)
            }

            // Expanded Custom RemoteViews Layout
            val expandedView = RemoteViews(pkgName, R.layout.notification_expanded).apply {
                setTextViewText(R.id.notification_expanded_title, title)
                setTextViewText(R.id.notification_expanded_body, body)
                setOnClickPendingIntent(R.id.notification_action_button, pendingIntent)
            }

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher_round)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setCustomContentView(collapsedView)
                .setCustomBigContentView(expandedView)
                .setCustomHeadsUpContentView(expandedView)
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .setColor(0xFFFF5722.toInt())
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)

            notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }
}
