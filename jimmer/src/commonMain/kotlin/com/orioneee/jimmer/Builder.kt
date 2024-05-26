package com.orioneee.jimmer

import androidx.room.RoomDatabase
import com.orioneee.jimmer.private.room.JimmerDatabase

expect fun getDataBaseBuilder(): RoomDatabase.Builder<JimmerDatabase>