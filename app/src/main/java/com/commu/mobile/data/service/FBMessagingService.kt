package com.commu.mobile.data.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.commu.mobile.R
import com.commu.mobile.data.enums.AppScreen
import com.commu.mobile.data.enums.NotificationType
import com.commu.mobile.data.repository.call.CallRepository
import com.commu.mobile.data.repository.chat.MessageRepository
import com.commu.mobile.data.repository.user.UserRepository
import com.commu.mobile.model.Call
import com.commu.mobile.model.CallWithToken
import com.commu.mobile.model.Message
import com.commu.mobile.presentation.CallActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject

@AndroidEntryPoint
class FBMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var userRepository: UserRepository
    @Inject
    lateinit var callRepository: CallRepository
    @Inject
    lateinit var messageRepository: MessageRepository

    // SupervisorJob ensures that if one coroutine fails, the others keep running.
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val json = Json { ignoreUnknownKeys = true }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val data = remoteMessage.data

        // Early return if payload is empty
        if (data.isEmpty()) return

        val typeStr = data["type"] ?: return

        // Global Try-Catch to prevent Service crashes from malformed payloads
        try {
            when (NotificationType.Companion.fromString(typeStr)) {
                NotificationType.MESSAGE -> handleMessageNotification(data)
                NotificationType.CALL -> handleCallNotification(data)
                NotificationType.UPDATE_STATUS -> handleStatusUpdate(data)
                null -> Log.w("FCM", "Received unknown notification type: $typeStr")
            }
        } catch (e: Exception) {
            Log.e("FCM", "Error processing FCM payload", e)
        }
    }

    private fun handleMessageNotification(data: Map<String, String>) {
        val msgString = data["message"] ?: return
        val message: Message = json.decodeFromString(msgString)

        serviceScope.launch {
            messageRepository.saveMessage(message)
            showChatNotification(message)
        }
    }

    private fun handleCallNotification(data: Map<String, String>) {
        val reqStr = data["data"] ?: return
        val body: CallWithToken = json.decodeFromString(reqStr)

        serviceScope.launch {

            callRepository.saveCallLocally(body.call)
            callRepository.saveAgoraToken(body.tokenRequest)

            showIncomingCallNotification(body.call)
        }
    }

    private fun handleStatusUpdate(data: Map<String, String>) {
        val bodyStr = data["data"] ?: return
        val req: Map<String, String> = json.decodeFromString(bodyStr)

        val callId = req["call_id"] ?: return
        val status = req["call_status"] ?: return

        serviceScope.launch {
            callRepository.updateCallStatus(callId, status)
        }
    }

    private fun showIncomingCallNotification(call: Call) {
        val context = applicationContext
        val notificationManager = context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        // Ensure channel exists (Optimization: only create if needed)
        ensureChannelExists(
            manager = notificationManager,
            channelId = "calls_channel",
            channelName = "Incoming Calls",
            importance = NotificationManager.IMPORTANCE_HIGH,
            soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        )

        // 1. Create the Full Screen Intent (Opens the Call Screen)
        val fullScreenIntent = Intent(context, CallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("callId", call.id)
            putExtra("otherUserId", call.callerId)
            putExtra("otherUserName", call.callerName)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            call.id.hashCode(), // Unique Request Code per call
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 2. Build the Notification
        val notificationBuilder = NotificationCompat.Builder(context, "calls_channel")
            .setSmallIcon(R.drawable.ic_call) // Make sure this resource exists
            .setContentTitle("Incoming Call")
            .setContentText(call.callerName)
            .setPriority(NotificationCompat.PRIORITY_MAX) // MAX is required for heads-up
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setAutoCancel(true)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            // Optional: Add vibration pattern
            .setVibrate(longArrayOf(0, 1000, 500, 1000))

        // 3. Show it (Use a fixed ID for calls to prevent stacking)
        notificationManager.notify(1234, notificationBuilder.build())
    }

    private fun showChatNotification(msg: Message) {
        val channelId = "default_channel"
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        ensureChannelExists(
            manager = notificationManager,
            channelId = channelId,
            channelName = "Messages",
            importance = NotificationManager.IMPORTANCE_HIGH
        )

        // Deep link to specific chat
        val deepLinkIntent = Intent(
            Intent.ACTION_VIEW,
            "myapp://navigation/${AppScreen.CHAT_SCREEN.name}/${msg.authorUserId}/${msg.chatId}".toUri()
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            msg.chatId.hashCode(), // Use ChatID hash to reuse intent for same chat
            deepLinkIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with valid icon
            .setContentTitle(msg.authorName)
            .setContentText(msg.content)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        // Use chatId.hashCode() as ID.
        // This ensures multiple messages from the SAME chat update the single notification,
        // rather than flooding the status bar with 50 notifications.
        notificationManager.notify(msg.chatId.hashCode(), builder.build())
    }

    private fun ensureChannelExists(
        manager: NotificationManager,
        channelId: String,
        channelName: String,
        importance: Int,
        soundUri: Uri? = null
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Check if channel already exists to avoid overhead
            if (manager.getNotificationChannel(channelId) != null) return

            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = "Notifications for $channelName"
                if (soundUri != null) {
                    setSound(soundUri, Notification.AUDIO_ATTRIBUTES_DEFAULT)
                }
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        serviceScope.launch {
            try {
                userRepository.syncFcmToken(token)
            } catch (e: Exception) {
                Log.e("FCM", "Failed to sync token", e)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel() // Clean up coroutines to prevent memory leaks
    }
}