package com.orioneee.jimmer

import app.cash.sqldelight.db.SqlDriver
import com.orioneee.jimmer.db.JimmerDatabase

expect fun createDriver(): SqlDriver

object Builder {
    private val instance: JimmerDatabase? = null

    fun getDataBase(): JimmerDatabase {
        return instance ?: JimmerDatabase(createDriver())
    }
}