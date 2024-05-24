package com.orioneee.jimmer

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.orioneee.jimmer.db.JimmerDatabase
import org.company.app.AndroidApp

lateinit var androidApp: AndroidApp

actual fun provideDbDriver(): SqlDriver {
    return AndroidSqliteDriver(JimmerDatabase.Schema, androidApp, "jimmer.db")
}