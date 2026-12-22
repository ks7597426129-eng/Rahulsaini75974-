package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.mock.CuratedVideoCatalog
import com.example.data.model.ChannelInfo
import com.example.data.model.MainUiState
import com.example.data.model.ReactionType
import com.example.data.model.StreamDestination
import com.example.data.model.VideoCategory
import com.example.data.model.VideoItem
import com.example.data.repository.StreamFreeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StreamFreeViewModel(
    private val repository: StreamFreeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MainUiState(
            allVideos = CuratedVideoCatalog.videos,
            isYouTubeApiConfigured = repository.isYouTubeApiConfigured,
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        observeLocalPersistence()
        refreshFeed()
    }

    private fun observeLocalPersistence() {
        viewModelScope.launch {
            combine(
                repository.observeSubscribedChannelIds(),
                repository.observeReactions(),
                repository.observeWatchLaterIds(),
                repository.observeWatchHistory(),
                repository.observeComments(),
            ) { subscribed, reactions, watchLater, history, comments ->
                LocalSnapshot(
                    subscribed = subscribed,
                    reactions = reactions,
                    watchLater = watchLater,
                    historyIds = history.map { it.videoId },
                    historyPositions = history.associate { it.videoId to it.lastPositionMs },
                    comments = comments,
                )
            }.collect { snap ->
                _uiState.update { state ->
                    state.copy(
                        subscribedChannelIds = snap.subscribed,
                        reactions = snap.reactions,
                        watchLaterIds = snap.watchLater,
                        watchHistoryIds = snap.historyIds,
                        watchPositionsMs = snap.historyPositions,
                        commentsByVideo = snap.comments,
                    )
                }
            }
        }
    }

    fun refreshFeed() {
        viewModelScope.launch {
            val current = _uiState.value
            _uiState.update { it.copy(isLoadingFeed = true, statusMessage = null) }
            val result = repository.loadVideos(
                category = current.selectedCategory,
                searchQuery = current.searchQuery,
            )
            _uiState.update {
                it.copy(
                    allVideos = result.videos,
                    apiSourceMode = result.sourceMode,
                    isLoadingFeed = false,
                    statusMessage = result.message,
                )
            }
        }
    }

    fun selectDestination(destination: StreamDestination) {
        _uiState.update {
            it.copy(
                destination = destination,
                activeVideo = null,
                isFullscreen = false,
            )
        }
    }

    fun selectCategory(category: VideoCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
        if (repository.isYouTubeApiConfigured) {
            refreshFeed()
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                destination = if (query.isNotEmpty() && it.activeVideo != null) it.destination else it.destination,
            )
        }
    }

    fun submitSearch() {
        _uiState.update {
            it.copy(
                destination = StreamDestination.HOME,
                activeVideo = null,
                isFullscreen = false,
            )
        }
        if (repository.isYouTubeApiConfigured) {
            refreshFeed()
        }
    }

    fun toggleSidebar() {
        _uiState.update { it.copy(isSidebarExpanded = !it.isSidebarExpanded) }
    }

    fun openVideo(video: VideoItem) {
        _uiState.update {
            it.copy(
                activeVideo = video,
                isFullscreen = false,
            )
        }
        viewModelScope.launch {
            repository.recordWatchHistory(video.id)
        }
    }

    fun closeWatchPage() {
        _uiState.update {
            it.copy(
                activeVideo = null,
                isFullscreen = false,
                isTheaterMode = false,
            )
        }
    }

    fun toggleTheaterMode() {
        _uiState.update { it.copy(isTheaterMode = !it.isTheaterMode, isFullscreen = false) }
    }

    fun setFullscreen(fullscreen: Boolean) {
        _uiState.update { it.copy(isFullscreen = fullscreen) }
    }

    fun toggleSubscription(channel: ChannelInfo) {
        val isSub = channel.id in _uiState.value.subscribedChannelIds
        viewModelScope.launch {
            repository.toggleSubscription(channel, isSub)
        }
    }

    fun toggleReaction(videoId: String, reaction: ReactionType) {
        val current = _uiState.value.reactions[videoId]
        viewModelScope.launch {
            repository.setReaction(videoId, current, reaction)
        }
    }

    fun toggleWatchLater(videoId: String) {
        val isSaved = videoId in _uiState.value.watchLaterIds
        viewModelScope.launch {
            repository.toggleWatchLater(videoId, isSaved)
        }
    }

    fun savePlaybackPosition(videoId: String, positionMs: Long) {
        if (positionMs <= 0L) return
        viewModelScope.launch {
            repository.recordWatchHistory(videoId, positionMs)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearWatchHistory()
        }
    }

    fun postComment(videoId: String, text: String) {
        viewModelScope.launch {
            repository.addComment(videoId, text)
        }
    }

    private data class LocalSnapshot(
        val subscribed: Set<String>,
        val reactions: Map<String, ReactionType>,
        val watchLater: Set<String>,
        val historyIds: List<String>,
        val historyPositions: Map<String, Long>,
        val comments: Map<String, List<com.example.data.model.VideoComment>>,
    )

    class Factory(private val repository: StreamFreeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StreamFreeViewModel(repository) as T
        }
    }
}
