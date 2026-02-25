package com.example.docvault.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.docvault.data.local.converters.RoomConverters
import com.example.docvault.data.local.dao.DocumentDao
import com.example.docvault.data.local.entity.ScannedDocument

@Database(
    entities = [ScannedDocument::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {

    public  abstract fun documentDao(): DocumentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "docvault.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
