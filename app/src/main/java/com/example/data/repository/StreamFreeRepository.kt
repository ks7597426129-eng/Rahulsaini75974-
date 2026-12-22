package com.example.data.repository

import com.example.data.local.CommentEntity
import com.example.data.local.StreamFreeDao
import com.example.data.local.SubscriptionEntity
import com.example.data.local.VideoReactionEntity
import com.example.data.local.WatchHistoryEntity
import com.example.data.local.WatchLaterEntity
import com.example.data.mock.CuratedVideoCatalog
import com.example.data.model.ApiSourceMode
import com.example.data.model.ChannelInfo
import com.example.data.model.ReactionType
import com.example.data.model.VideoCategory
import com.example.data.model.VideoComment
import com.example.data.model.VideoItem
import com.example.data.remote.YouTubeApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class FeedLoadResult(
    val videos: List<VideoItem>,
    val sourceMode: ApiSourceMode,
    val message: String? = null,
)

class StreamFreeRepository(private val dao: StreamFreeDao) {

    val isYouTubeApiConfigured: Boolean
        get() = YouTubeApiClient.isConfigured

    fun observeSubscribedChannelIds(): Flow<Set<String>> =
        dao.observeSubscriptions().map { list -> list.map { it.channelId }.toSet() }

    fun observeReactions(): Flow<Map<String, ReactionType>> =
        dao.observeReactions().map { list ->
            list.mapNotNull { entry ->
                val type = runCatching { ReactionType.valueOf(entry.reaction) }.getOrNull()
                type?.let { entry.videoId to it }
            }.toMap()
        }

    fun observeWatchHistory(): Flow<List<WatchHistoryEntity>> = dao.observeWatchHistory()

    fun observeWatchLaterIds(): Flow<Set<String>> =
        dao.observeWatchLater().map { list -> list.map { it.videoId }.toSet() }

    fun observeComments(): Flow<Map<String, List<VideoComment>>> =
        dao.observeAllComments().map { entities ->
            val localByVideo = entities.groupBy { it.videoId }.mapValues { (_, list) ->
                list.map { entity ->
                    VideoComment(
                        id = entity.id,
                        videoId = entity.videoId,
                        authorName = entity.authorName,
                        text = entity.text,
                        timestampLabel = formatRelativeTime(entity.createdAt),
                        likesCount = entity.likesCount,
                        isLocalUser = entity.isLocalUser,
                    )
                }
            }
            val merged = mutableMapOf<String, List<VideoComment>>()
            val allKeys = (CuratedVideoCatalog.seedComments.keys + localByVideo.keys).distinct()
            allKeys.forEach { videoId ->
                val local = localByVideo[videoId].orEmpty()
                val seeded = CuratedVideoCatalog.seedComments[videoId].orEmpty()
                merged[videoId] = local + seeded
            }
            merged
        }

    suspend fun loadVideos(
        category: VideoCategory = VideoCategory.ALL,
        searchQuery: String = "",
    ): FeedLoadResult {
        if (!YouTubeApiClient.isConfigured) {
            return FeedLoadResult(
                videos = CuratedVideoCatalog.videos,
                sourceMode = ApiSourceMode.CURATED_LOCAL,
            )
        }
        return runCatching {
            val remoteVideos = if (searchQuery.isNotBlank()) {
                YouTubeApiClient.service.searchVideos(query = searchQuery.trim()).items
                    .mapNotNull { YouTubeApiClient.mapSearchToVideoItem(it) }
            } else {
                YouTubeApiClient.service.getMostPopularVideos(
                    videoCategoryId = YouTubeApiClient.categoryIdFor(category),
                ).items.map { YouTubeApiClient.mapToVideoItem(it) }
            }
            if (remoteVideos.isEmpty()) {
                FeedLoadResult(
                    videos = CuratedVideoCatalog.videos,
                    sourceMode = ApiSourceMode.CURATED_LOCAL,
                    message = "YouTube returned no items; showing curated catalog.",
                )
            } else {
                // Keep local shorts available alongside live videos
                val shorts = CuratedVideoCatalog.videos.filter { it.isShort }
                FeedLoadResult(
                    videos = remoteVideos + shorts,
                    sourceMode = ApiSourceMode.YOUTUBE_LIVE,
                )
            }
        }.getOrElse { error ->
            FeedLoadResult(
                videos = CuratedVideoCatalog.videos,
                sourceMode = ApiSourceMode.CURATED_LOCAL,
                message = "Live feed unavailable (${error.message ?: "network error"}); showing curated catalog.",
            )
        }
    }

    suspend fun toggleSubscription(channel: ChannelInfo, currentlySubscribed: Boolean) {
        if (currentlySubscribed) {
            dao.deleteSubscription(channel.id)
        } else {
            dao.insertSubscription(
                SubscriptionEntity(
                    channelId = channel.id,
                    channelName = channel.name,
                )
            )
        }
    }

    suspend fun setReaction(videoId: String, current: ReactionType?, tapped: ReactionType) {
        if (current == tapped) {
            dao.deleteReaction(videoId)
        } else {
            dao.upsertReaction(VideoReactionEntity(videoId = videoId, reaction = tapped.name))
        }
    }

    suspend fun toggleWatchLater(videoId: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.deleteWatchLater(videoId)
        } else {
            dao.insertWatchLater(WatchLaterEntity(videoId = videoId))
        }
    }

    suspend fun recordWatchHistory(videoId: String, positionMs: Long = 0L) {
        dao.upsertHistory(
            WatchHistoryEntity(
                videoId = videoId,
                watchedAt = System.currentTimeMillis(),
                lastPositionMs = positionMs,
            )
        )
    }

    suspend fun clearWatchHistory() {
        dao.clearHistory()
    }

    suspend fun addComment(videoId: String, text: String, authorName: String = "You") {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        dao.insertComment(
            CommentEntity(
                videoId = videoId,
                authorName = authorName,
                text = cleaned,
                isLocalUser = true,
            )
        )
    }

    private fun formatRelativeTime(timestampMs: Long): String {
        val diffSec = ((System.currentTimeMillis() - timestampMs) / 1000L).coerceAtLeast(0L)
        return when {
            diffSec < 60 -> "Just now"
            diffSec < 3600 -> "${diffSec / 60}m ago"
            diffSec < 86400 -> "${diffSec / 3600}h ago"
            else -> "${diffSec / 86400}d ago"
        }
    }
}
