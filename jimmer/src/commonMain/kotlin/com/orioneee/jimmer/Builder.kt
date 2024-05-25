package com.orioneee.jimmer

import androidx.room.RoomDatabase
import room.JimmerDatabase

expect fun getDataBaseBuilder(): RoomDatabase.Builder<JimmerDatabase>