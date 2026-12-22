package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val channelId: String,
    val channelName: String,
    val subscribedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "video_reactions")
data class VideoReactionEntity(
    @PrimaryKey val videoId: String,
    val reaction: String, // "LIKE" or "DISLIKE"
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val videoId: String,
    val watchedAt: Long = System.currentTimeMillis(),
    val lastPositionMs: Long = 0L,
)

@Entity(tableName = "watch_later")
data class WatchLaterEntity(
    @PrimaryKey val videoId: String,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: String,
    val authorName: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val isLocalUser: Boolean = true,
)
