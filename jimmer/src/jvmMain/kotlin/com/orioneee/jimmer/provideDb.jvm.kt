package com.orioneee.jimmer

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.orioneee.jimmer.db.JimmerDatabase
import java.io.File

actual fun provideDbDriver(): SqlDriver {
    val driver = JdbcSqliteDriver(url = "jdbc:sqlite:jimmer.sqlite")
    if(!File("jimmer.sqlite").exists()) {
        JimmerDatabase.Schema.create(driver)
    }
    return driver
}