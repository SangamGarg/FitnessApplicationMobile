package com.muscleplay.app.core.network.auth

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
                val container = com.muscleplay.app.core.di.AppContainer()
                container.notificationRepository.registerCurrentDevice(fcmToken = token, force = true)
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

            launchIntent?.apply {
                putExtra("targetRoute", targetRoute)
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }

            val pendingIntent = if (launchIntent != null) {
                PendingIntent.getActivity(
                    context,
                    System.currentTimeMillis().toInt(),
                    launchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            } else null

            val pkgName = context.packageName
            val collapsedLayoutId = context.resources.getIdentifier("notification_collapsed", "layout", pkgName)
            val expandedLayoutId = context.resources.getIdentifier("notification_expanded", "layout", pkgName)
            val smallIconId = context.resources.getIdentifier("ic_launcher_round", "mipmap", pkgName).takeIf { it != 0 }
                ?: context.resources.getIdentifier("ic_launcher", "mipmap", pkgName).takeIf { it != 0 }
                ?: android.R.drawable.ic_dialog_info

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(smallIconId)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setColor(0xFFFF5722.toInt())
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)

            pendingIntent?.let { builder.setContentIntent(it) }

            if (collapsedLayoutId != 0 && expandedLayoutId != 0) {
                val titleResId = context.resources.getIdentifier("notification_title", "id", pkgName)
                val bodyResId = context.resources.getIdentifier("notification_body", "id", pkgName)
                val expTitleResId = context.resources.getIdentifier("notification_expanded_title", "id", pkgName)
                val expBodyResId = context.resources.getIdentifier("notification_expanded_body", "id", pkgName)
                val actionBtnResId = context.resources.getIdentifier("notification_action_button", "id", pkgName)

                val collapsedView = RemoteViews(pkgName, collapsedLayoutId).apply {
                    if (titleResId != 0) setTextViewText(titleResId, title)
                    if (bodyResId != 0) setTextViewText(bodyResId, body)
                }

                val expandedView = RemoteViews(pkgName, expandedLayoutId).apply {
                    if (expTitleResId != 0) setTextViewText(expTitleResId, title)
                    if (expBodyResId != 0) setTextViewText(expBodyResId, body)
                    if (actionBtnResId != 0 && pendingIntent != null) {
                        setOnClickPendingIntent(actionBtnResId, pendingIntent)
                    }
                }

                builder.setCustomContentView(collapsedView)
                    .setCustomBigContentView(expandedView)
                    .setCustomHeadsUpContentView(expandedView)
                    .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            }

            notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }
}
