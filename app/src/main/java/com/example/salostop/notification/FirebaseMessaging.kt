package com.example.salostop.notification

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.Manifest
import android.app.NotificationChannel
import android.content.pm.PackageManager
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.salostop.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.util.Random

class FirebaseMessaging : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // You can send this token to your server to keep it updated
        // e.g., sendTokenToServer(token)
    }
    private val channelID = "class-update"
    private val channelName = "class-updates"


    private val notificationManager: NotificationManager by lazy {
        getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        createNotifictionChannel()
        val builder = NotificationCompat.Builder(applicationContext,channelID)
            .setSmallIcon(R.drawable.logofirst)
            .setColor(applicationContext.getColor(R.color.black))
            .setContentTitle(message.data["title"])
            .setContentText(message.data["body"])
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setOngoing(false)
            .setLights(
                ContextCompat.getColor(applicationContext,R.color.black),
                5000,
                5000
            )
        if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.TIRAMISU){
            with(NotificationManagerCompat.from(applicationContext)){
                if(ActivityCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
                    ){
                    return
                }
                notify(Random().nextInt(3000),builder.build())
            }
        }else{
            NotificationManagerCompat.from(applicationContext).notify(Random().nextInt(3000),builder.build())
        }

    }
    private fun createNotifictionChannel() {
        val channel = NotificationChannel(
            channelID,
            channelName,
            NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager.createNotificationChannel(channel)
    }
}