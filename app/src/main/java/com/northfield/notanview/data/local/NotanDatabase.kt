package com.northfield.notanview.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
        @Volatile
        private var instance: NotanDatabase? = null

        fun getInstance(context: Context): NotanDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NotanDatabase::class.java,
                    "notanview_studio.db",
                ).build().also { instance = it }
            }
    }
}
