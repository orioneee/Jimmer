package com.orioneee.jimmer

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.orioneee.jimmer.db.JimmerDatabase
import java.io.File

actual fun createDriver(): SqlDriver {
    val driver = JdbcSqliteDriver(url = "jdbc:sqlite:jimmer.db")
    if (!File("jimmer.db").exists())  // check if database alread created or not
    {
        JimmerDatabase.Schema.create(driver)
    }
    return driver
}