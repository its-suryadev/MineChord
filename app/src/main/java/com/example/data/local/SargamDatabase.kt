package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LikedTrackEntity::class,
        RecentTrackEntity::class,
        OfflineTrackEntity::class,
        PlaylistEntity::class,
        PlaylistTrackEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SargamDatabase : RoomDatabase() {
    abstract fun sargamDao(): SargamDao

    companion object {
        @Volatile
        private var instance: SargamDatabase? = null

        fun getInstance(context: Context): SargamDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SargamDatabase::class.java,
                    "sargam_library.db"
                ).build().also { instance = it }
            }
        }
    }
}
