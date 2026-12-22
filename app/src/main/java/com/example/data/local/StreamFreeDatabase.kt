package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SubscriptionEntity::class,
        VideoReactionEntity::class,
        WatchHistoryEntity::class,
        WatchLaterEntity::class,
        CommentEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class StreamFreeDatabase : RoomDatabase() {
    abstract fun streamFreeDao(): StreamFreeDao

    companion object {
        @Volatile
        private var INSTANCE: StreamFreeDatabase? = null

        fun getInstance(context: Context): StreamFreeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StreamFreeDatabase::class.java,
                    "streamfree_local.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
