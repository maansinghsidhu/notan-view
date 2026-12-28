package com.northfield.notanview.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.util.concurrent.ConcurrentHashMap

@Database(
    entities = [
        ValueStudyEntity::class,
        PigmentCardEntity::class,
        CompositionPresetEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class NotanDatabase : RoomDatabase() {
    abstract fun notanDao(): NotanDao

    companion object {
        private val instances = ConcurrentHashMap<String, NotanDatabase>()

        fun getInstance(context: Context): NotanDatabase {
            val dbName = "notanview_studio.db"
            val key = context.applicationContext.getDatabasePath(dbName).absolutePath
            return instances.getOrPut(key) {
                Room.databaseBuilder(
                    context.applicationContext,
                    NotanDatabase::class.java,
                    dbName,
                ).build()
            }
        }
    }
}
