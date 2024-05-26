package com.orioneee.jimmer.private.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.orioneee.jimmer.getDataBaseBuilder
import kotlinx.coroutines.Dispatchers

@Database(
    entities = [HttpRequest::class],
    version = 1
)
@TypeConverters(BodyTypeTypeConvertor::class)
abstract class JimmerDatabase: RoomDatabase() {
    abstract fun getHttpRequestDao(): HttpRequestDao
    companion object{
        private var instanse: JimmerDatabase? = null
        fun getDataBase(): JimmerDatabase {
            return instanse ?: synchronized(this) {
                instanse ?: createDataBase().also { instanse = it }
            }
        }
        private fun createDataBase(): JimmerDatabase {
           return getDataBaseBuilder()
                .fallbackToDestructiveMigration(false)
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
        }
    }
}