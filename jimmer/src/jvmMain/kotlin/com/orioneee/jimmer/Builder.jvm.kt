package com.orioneee.jimmer

import androidx.room.Room
import androidx.room.RoomDatabase
import com.orioneee.jimmer.private.room.JimmerDatabase
import java.io.File

actual fun getDataBaseBuilder(): RoomDatabase.Builder<JimmerDatabase> {
    val dbFile = File("my_room.db")
    return Room.databaseBuilder<JimmerDatabase>(
        name = dbFile.absolutePath,
    )
}