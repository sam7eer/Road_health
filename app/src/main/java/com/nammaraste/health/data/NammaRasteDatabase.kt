package com.nammaraste.health.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [RoadEntity::class, DamageReportEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NammaRasteDatabase : RoomDatabase() {
    abstract fun roadDao(): RoadDao

    companion object {
        @Volatile
        private var instance: NammaRasteDatabase? = null

        fun getDatabase(context: Context): NammaRasteDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NammaRasteDatabase::class.java,
                    "namma_raste_health.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
        }
    }
}
