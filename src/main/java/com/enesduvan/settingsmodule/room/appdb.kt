package com.enesduvan.settingsmodule.room

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase

@Database(
    entities = [SettingsDb::class],
    version = 1,
    exportSchema = false
)
internal abstract class SettingsDatabase : RoomDatabase() {
    abstract fun settingsDao(): SettingsDao

    companion object {
        private const val DATABASE_NAME = "enesduvan_settings.db"

        @Volatile
        private var instance: SettingsDatabase? = null

        fun getInstance(context: Context): SettingsDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SettingsDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}
