package com.orioneee.jimmer

import androidx.room.RoomDatabase
import app.cash.sqldelight.db.SqlDriver



actual fun createDriver(): SqlDriver {
    JdbcSqliteDriver("jdbc:sqlite:test.db")
}