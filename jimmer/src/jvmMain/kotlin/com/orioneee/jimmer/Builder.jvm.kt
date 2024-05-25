package com.orioneee.jimmer

import androidx.room.Room
import androidx.room.RoomDatabase
import room.JimmerDatabase
import java.io.File

actual fun getDataBaseBuilder(): RoomDatabase.Builder<JimmerDatabase> {
    val dbFile = File(System.getProperty("java.io.tmpdir"), "my_room.db")
    return Room.databaseBuilder<JimmerDatabase>(
        name = dbFile.absolutePath,
    )
}