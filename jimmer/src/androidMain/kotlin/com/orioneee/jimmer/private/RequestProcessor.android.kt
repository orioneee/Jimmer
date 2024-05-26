package com.orioneee.jimmer.private

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.orioneee.jimmer.Jimmer
import com.orioneee.jimmer.R
import com.orioneee.jimmer.private.room.HttpRequest
import com.orioneee.jimmer.private.room.HttpRequestRepo
import com.orioneee.jimmer.private.room.JimmerDatabase

val showedIds = mutableListOf<Int>()

actual suspend fun onRequestUpdate(request: HttpRequest) {
    val database = JimmerDatabase.getDataBase()
    val repo = HttpRequestRepo(database)
    val noticationManager = Jimmer.getApplication()
        .getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val chanel = NotificationChannel("jimmer", "jimmer", NotificationManager.IMPORTANCE_LOW)
        noticationManager.createNotificationChannel(chanel)
    } else {
        TODO("VERSION.SDK_INT < O")
    }
    val pIntent = Intent(Jimmer.getApplication(), JimmerActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(
        Jimmer.getApplication(),
        0,
        pIntent,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )
    val clearAllIntent = Intent(Jimmer.getApplication(), ClearTableBroadcast::class.java)
        .setAction("com.orioneee.jimmer.CLEAR_TABLE")
    val builder = android.app.Notification.Builder(Jimmer.getApplication(), "jimmer")
        .setContentTitle("Jimmer")
        .setContentText(request.title)
        .setSmallIcon(R.drawable.ic_network)
        .setContentIntent(pendingIntent)
        .addAction(
            R.drawable.ic_network,
            "Clear",
            PendingIntent.getBroadcast(
                Jimmer.getApplication(),
                1744,
                clearAllIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        )
//        .build()
    val all = repo.getAll()
    val inboxStyle = Notification.InboxStyle()
    if (all.size > 1) {
        inboxStyle.setBigContentTitle("Requests")
    }
    all.forEach {
        inboxStyle.addLine(it.noticationTitle)
    }
    builder.setStyle(inboxStyle)
    println("Notification: ${request.id}")
    noticationManager.notify(0, builder.build())
}