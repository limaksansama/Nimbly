package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [HeroEntity::class, RollLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NimblyDatabase : RoomDatabase() {
    abstract fun nimblyDao(): NimblyDao

    companion object {
        @Volatile
        private var INSTANCE: NimblyDatabase? = null

        fun getInstance(context: Context): NimblyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NimblyDatabase::class.java,
                    "nimbly_folio.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
