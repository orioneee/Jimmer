package com.orioneee.jimmer.private

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.orioneee.jimmer.Jimmer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.orioneee.jimmer.private.room.HttpRequestRepo
import com.orioneee.jimmer.private.room.JimmerDatabase

class ClearTableBroadcast: BroadcastReceiver() {
    override fun onReceive(p0: Context?, p1: Intent?) {
        (p0?.applicationContext as? Application)?.let {
            println("Clear table")
            Jimmer.init(it)
            val repo = HttpRequestRepo(JimmerDatabase.getDataBase())
            val notificationManager = it.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.cancelAll()
            CoroutineScope(Dispatchers.IO).launch {
                repo.clear()
            }
        }
    }

}