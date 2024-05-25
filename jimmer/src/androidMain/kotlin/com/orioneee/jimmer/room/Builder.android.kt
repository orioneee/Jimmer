package com.orioneee.jimmer.room

import androidx.room.Room
import androidx.room.RoomDatabase
import room.JimmerDatabase
import java.util.concurrent.Executors

lateinit var application: android.app.Application
actual fun getDataBaseBuilder(): RoomDatabase.Builder<JimmerDatabase> {
    val dbFile = application.getDatabasePath("my_room.db")
    return Room.databaseBuilder<JimmerDatabase>(
        context = application,
        name = dbFile.absolutePath
    ).setQueryCallback(
        { sqlQuery, bindArgs ->
            println("Query: $sqlQuery")
            println("BindArgs: $bindArgs")
        },
        Executors.newSingleThreadExecutor()
    )
}