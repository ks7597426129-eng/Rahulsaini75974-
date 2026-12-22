package com.example.data.model

import androidx.annotation.DrawableRes

enum class VideoCategory(val label: String) {
    ALL("All"),
    TRENDING("Trending"),
    MUSIC("Music"),
    GAMING("Gaming"),
    TECH("Tech"),
    NEWS("News"),
    PODCASTS("Podcasts"),
    LIVE("Live"),
}

enum class StreamDestination(val label: String) {
    HOME("Home"),
    SHORTS("Shorts"),
    SUBSCRIPTIONS("Subscriptions"),
    LIBRARY("Library"),
    HISTORY("History"),
    WATCH_LATER("Watch Later"),
    LIKED("Liked Videos"),
}

enum class ReactionType {
    LIKE,
    DISLIKE,
}

enum class ApiSourceMode {
    CURATED_LOCAL,
    YOUTUBE_LIVE,
}

data class ChannelInfo(
    val id: String,
    val name: String,
    val avatarColorHex: Long,
    val initials: String,
    val subscribersLabel: String,
    val isVerified: Boolean = false,
)

data class VideoItem(
    val id: String,
    val title: String,
    val description: String,
    val channel: ChannelInfo,
    val category: VideoCategory,
    val thumbnailUrl: String? = null,
    @DrawableRes val fallbackThumbnailRes: Int,
    val streamUrl: String? = null,
    val youtubeVideoId: String? = null,
    val durationLabel: String,
    val viewsCount: Long,
    val uploadTimeLabel: String,
    val initialLikes: Long,
    val initialDislikes: Long = 0L,
    val isLive: Boolean = false,
    val isShort: Boolean = false,
    val tags: List<String> = emptyList(),
)

data class VideoComment(
    val id: Long,
    val videoId: String,
    val authorName: String,
    val text: String,
    val timestampLabel: String,
    val likesCount: Int,
    val isLocalUser: Boolean = false,
)

data class MainUiState(
    val destination: StreamDestination = StreamDestination.HOME,
    val selectedCategory: VideoCategory = VideoCategory.ALL,
    val searchQuery: String = "",
    val allVideos: List<VideoItem> = emptyList(),
    val activeVideo: VideoItem? = null,
    val isTheaterMode: Boolean = false,
    val isFullscreen: Boolean = false,
    val isSidebarExpanded: Boolean = true,
    val subscribedChannelIds: Set<String> = emptySet(),
    val reactions: Map<String, ReactionType> = emptyMap(),
    val watchLaterIds: Set<String> = emptySet(),
    val watchHistoryIds: List<String> = emptyList(),
    val watchPositionsMs: Map<String, Long> = emptyMap(),
    val commentsByVideo: Map<String, List<VideoComment>> = emptyMap(),
    val apiSourceMode: ApiSourceMode = ApiSourceMode.CURATED_LOCAL,
    val isLoadingFeed: Boolean = false,
    val statusMessage: String? = null,
    val isYouTubeApiConfigured: Boolean = false,
) {
    val homeVideos: List<VideoItem>
        get() {
            val base = allVideos.filter { !it.isShort }
            val byCategory = when (selectedCategory) {
                VideoCategory.ALL -> base
                VideoCategory.LIVE -> base.filter { it.isLive || it.category == VideoCategory.LIVE }
                VideoCategory.TRENDING -> base.sortedByDescending { it.viewsCount }
                else -> base.filter { it.category == selectedCategory }
            }
            val q = searchQuery.trim().lowercase()
            return if (q.isEmpty()) byCategory
            else byCategory.filter { video ->
                video.title.lowercase().contains(q) ||
                    video.channel.name.lowercase().contains(q) ||
                    video.category.label.lowercase().contains(q) ||
                    video.tags.any { it.lowercase().contains(q) }
            }
        }

    val shortsVideos: List<VideoItem>
        get() = allVideos.filter { it.isShort }

    val subscriptionVideos: List<VideoItem>
        get() = allVideos.filter { !it.isShort && it.channel.id in subscribedChannelIds }

    val subscribedChannels: List<ChannelInfo>
        get() = allVideos
            .map { it.channel }
            .distinctBy { it.id }
            .filter { it.id in subscribedChannelIds }

    val historyVideos: List<VideoItem>
        get() {
            val map = allVideos.associateBy { it.id }
            return watchHistoryIds.mapNotNull { map[it] }
        }

    val watchLaterVideos: List<VideoItem>
        get() = allVideos.filter { it.id in watchLaterIds }

    val likedVideos: List<VideoItem>
        get() = allVideos.filter { reactions[it.id] == ReactionType.LIKE }
}
