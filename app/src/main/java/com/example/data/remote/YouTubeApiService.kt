package com.example.data.remote

import com.example.BuildConfig
import com.example.R
import com.example.data.model.ChannelInfo
import com.example.data.model.VideoCategory
import com.example.data.model.VideoItem
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import kotlin.math.abs

/**
 * YouTube Data API v3 service pre-configured to pull live trending videos and search results.
 *
 * HOW TO ENABLE LIVE YOUTUBE DATA:
 * 1. Create a free Google Cloud project and enable "YouTube Data API v3".
 * 2. Generate an API key in Google Cloud Console.
 * 3. Add `YOUTUBE_API_KEY=<your_key>` in the AI Studio Secrets panel (backed by `.env.example` -> `BuildConfig.YOUTUBE_API_KEY`).
 * 4. StreamFree automatically switches to live feeds once `BuildConfig.YOUTUBE_API_KEY` is non-empty,
 *    and gracefully falls back to the built-in ad-free curated catalog if unset or unreachable.
 */
interface YouTubeApiService {

    @GET("youtube/v3/videos")
    suspend fun getMostPopularVideos(
        @Query("part") part: String = "snippet,contentDetails,statistics",
        @Query("chart") chart: String = "mostPopular",
        @Query("regionCode") regionCode: String = "US",
        @Query("maxResults") maxResults: Int = 20,
        @Query("videoCategoryId") videoCategoryId: String? = null,
        @Query("key") apiKey: String = BuildConfig.YOUTUBE_API_KEY,
    ): YouTubeVideosResponse

    @GET("youtube/v3/search")
    suspend fun searchVideos(
        @Query("part") part: String = "snippet",
        @Query("q") query: String,
        @Query("type") type: String = "video",
        @Query("maxResults") maxResults: Int = 18,
        @Query("safeSearch") safeSearch: String = "moderate",
        @Query("key") apiKey: String = BuildConfig.YOUTUBE_API_KEY,
    ): YouTubeSearchResponse
}

@JsonClass(generateAdapter = true)
data class YouTubeVideosResponse(
    @Json(name = "items") val items: List<YouTubeVideoDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class YouTubeVideoDto(
    @Json(name = "id") val id: String,
    @Json(name = "snippet") val snippet: YouTubeSnippetDto,
    @Json(name = "contentDetails") val contentDetails: YouTubeContentDetailsDto? = null,
    @Json(name = "statistics") val statistics: YouTubeStatisticsDto? = null,
)

@JsonClass(generateAdapter = true)
data class YouTubeSearchResponse(
    @Json(name = "items") val items: List<YouTubeSearchItemDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class YouTubeSearchItemDto(
    @Json(name = "id") val id: YouTubeSearchIdDto,
    @Json(name = "snippet") val snippet: YouTubeSnippetDto,
)

@JsonClass(generateAdapter = true)
data class YouTubeSearchIdDto(
    @Json(name = "videoId") val videoId: String? = null,
)

@JsonClass(generateAdapter = true)
data class YouTubeSnippetDto(
    @Json(name = "title") val title: String = "",
    @Json(name = "description") val description: String = "",
    @Json(name = "channelId") val channelId: String = "",
    @Json(name = "channelTitle") val channelTitle: String = "",
    @Json(name = "publishedAt") val publishedAt: String = "",
    @Json(name = "liveBroadcastContent") val liveBroadcastContent: String = "none",
    @Json(name = "categoryId") val categoryId: String? = null,
    @Json(name = "thumbnails") val thumbnails: YouTubeThumbnailsDto? = null,
)

@JsonClass(generateAdapter = true)
data class YouTubeThumbnailsDto(
    @Json(name = "high") val high: YouTubeThumbnailDto? = null,
    @Json(name = "maxres") val maxres: YouTubeThumbnailDto? = null,
    @Json(name = "medium") val medium: YouTubeThumbnailDto? = null,
)

@JsonClass(generateAdapter = true)
data class YouTubeThumbnailDto(
    @Json(name = "url") val url: String? = null,
)

@JsonClass(generateAdapter = true)
data class YouTubeContentDetailsDto(
    @Json(name = "duration") val duration: String? = null,
)

@JsonClass(generateAdapter = true)
data class YouTubeStatisticsDto(
    @Json(name = "viewCount") val viewCount: String? = null,
    @Json(name = "likeCount") val likeCount: String? = null,
)

object YouTubeApiClient {
    private const val BASE_URL = "https://www.googleapis.com/"

    val isConfigured: Boolean
        get() = BuildConfig.YOUTUBE_API_KEY.isNotBlank() &&
            !BuildConfig.YOUTUBE_API_KEY.startsWith("MY_")

    val service: YouTubeApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(YouTubeApiService::class.java)
    }

    fun categoryIdFor(category: VideoCategory): String? = when (category) {
        VideoCategory.MUSIC -> "10"
        VideoCategory.GAMING -> "20"
        VideoCategory.NEWS -> "25"
        VideoCategory.TECH -> "28"
        else -> null
    }

    fun mapToVideoItem(dto: YouTubeVideoDto): VideoItem {
        val snippet = dto.snippet
        val isLive = snippet.liveBroadcastContent.equals("live", ignoreCase = true)
        val duration = if (isLive) "LIVE" else formatIsoDuration(dto.contentDetails?.duration)
        val category = when (snippet.categoryId) {
            "10" -> VideoCategory.MUSIC
            "20" -> VideoCategory.GAMING
            "25" -> VideoCategory.NEWS
            "28" -> VideoCategory.TECH
            else -> if (isLive) VideoCategory.LIVE else VideoCategory.TRENDING
        }
        return VideoItem(
            id = "yt_${dto.id}",
            title = snippet.title,
            description = snippet.description.ifBlank { "Streamed live via YouTube Data API v3." },
            channel = buildChannel(snippet.channelId, snippet.channelTitle),
            category = category,
            thumbnailUrl = snippet.thumbnails?.maxres?.url
                ?: snippet.thumbnails?.high?.url
                ?: snippet.thumbnails?.medium?.url
                ?: "https://i.ytimg.com/vi/${dto.id}/hqdefault.jpg",
            fallbackThumbnailRes = fallbackForCategory(category),
            streamUrl = null,
            youtubeVideoId = dto.id,
            durationLabel = duration,
            viewsCount = dto.statistics?.viewCount?.toLongOrNull() ?: 0L,
            uploadTimeLabel = snippet.publishedAt.take(10),
            initialLikes = dto.statistics?.likeCount?.toLongOrNull() ?: 0L,
            isLive = isLive,
        )
    }

    fun mapSearchToVideoItem(dto: YouTubeSearchItemDto): VideoItem? {
        val videoId = dto.id.videoId ?: return null
        val snippet = dto.snippet
        val isLive = snippet.liveBroadcastContent.equals("live", ignoreCase = true)
        return VideoItem(
            id = "yt_$videoId",
            title = snippet.title,
            description = snippet.description,
            channel = buildChannel(snippet.channelId, snippet.channelTitle),
            category = if (isLive) VideoCategory.LIVE else VideoCategory.TRENDING,
            thumbnailUrl = snippet.thumbnails?.high?.url
                ?: snippet.thumbnails?.medium?.url
                ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
            fallbackThumbnailRes = fallbackForCategory(VideoCategory.TECH),
            youtubeVideoId = videoId,
            durationLabel = if (isLive) "LIVE" else "HD",
            viewsCount = 0L,
            uploadTimeLabel = snippet.publishedAt.take(10),
            initialLikes = 0L,
            isLive = isLive,
        )
    }

    private fun buildChannel(channelId: String, title: String): ChannelInfo {
        val palette = listOf(0xFFE63946L, 0xFF457B9DL, 0xFF2A9D8FL, 0xFFE76F51L, 0xFF8E44ADL, 0xFFD4A373L)
        val color = palette[abs(channelId.hashCode()) % palette.size]
        val initials = title.split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }.ifBlank { "SF" }
        return ChannelInfo(
            id = channelId.ifBlank { "ch_yt" },
            name = title.ifBlank { "Creator" },
            avatarColorHex = color,
            initials = initials,
            subscribersLabel = "YouTube Creator",
            isVerified = true,
        )
    }

    private fun fallbackForCategory(category: VideoCategory): Int = when (category) {
        VideoCategory.MUSIC -> R.drawable.img_thumb_music_1797949361164
        VideoCategory.GAMING -> R.drawable.img_thumb_gaming_1797949362643
        VideoCategory.TECH -> R.drawable.img_thumb_tech_1797949362837
        else -> R.drawable.img_thumb_nature_1797949359730
    }

    private fun formatIsoDuration(iso: String?): String {
        if (iso.isNullOrBlank()) return "HD"
        val regex = Regex("""PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?""")
        val match = regex.matchEntire(iso) ?: return "HD"
        val h = match.groupValues[1].toIntOrNull() ?: 0
        val m = match.groupValues[2].toIntOrNull() ?: 0
        val s = match.groupValues[3].toIntOrNull() ?: 0
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }
}
