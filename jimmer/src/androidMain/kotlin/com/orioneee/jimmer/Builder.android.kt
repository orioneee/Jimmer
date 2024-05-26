package com.orioneee.jimmer

import android.app.Application
import androidx.room.Room
import androidx.room.RoomDatabase
import com.orioneee.jimmer.private.room.JimmerDatabase

object Jimmer {
    private var application: Application? = null
    fun init(application: Application) {
        this.application = application
    }

    internal fun getApplication(): Application {
        println("Get application")
        return application ?: throw IllegalStateException("Jimmer is not initialized")
    }
}

actual fun getDataBaseBuilder(): RoomDatabase.Builder<JimmerDatabase> {
    val dbFile = Jimmer.getApplication().getDatabasePath("my_room.db")
    return Room.databaseBuilder<JimmerDatabase>(
        context = Jimmer.getApplication(),
        name = dbFile.absolutePath
    )
}