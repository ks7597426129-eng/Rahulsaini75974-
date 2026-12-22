package com.example

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.StreamFreeDatabase
import com.example.data.model.ReactionType
import com.example.data.model.StreamDestination
import com.example.data.repository.StreamFreeRepository
import com.example.ui.AiInsightUiState
import com.example.ui.StreamFreeAiViewModel
import com.example.ui.StreamFreeViewModel
import com.example.ui.components.StreamFreeBottomBar
import com.example.ui.components.StreamFreeSidebar
import com.example.ui.components.StreamFreeTopBar
import com.example.ui.screens.HistoryCollectionScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LikedCollectionScreen
import com.example.ui.screens.ShortsScreen
import com.example.ui.screens.SubscriptionsScreen
import com.example.ui.screens.WatchLaterCollectionScreen
import com.example.ui.screens.WatchScreen
import com.example.ui.theme.StreamFreeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure App Check with launch intent before any UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        val dao = StreamFreeDatabase.getInstance(applicationContext).streamFreeDao()
        val repository = StreamFreeRepository(dao)

        setContent {
            StreamFreeTheme(darkTheme = true) {
                val viewModel: StreamFreeViewModel = viewModel(
                    factory = StreamFreeViewModel.Factory(repository)
                )
                val aiViewModel: StreamFreeAiViewModel = viewModel()
                StreamFreeApp(viewModel = viewModel, aiViewModel = aiViewModel)
            }
        }
    }
}

@Composable
fun StreamFreeApp(
    viewModel: StreamFreeViewModel,
    aiViewModel: StreamFreeAiViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val aiStates by aiViewModel.statesByVideo.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Sync system bars & orientation when entering/exiting fullscreen playback
    DisposableEffect(state.isFullscreen) {
        val activity = context as? Activity
        if (activity != null) {
            val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            if (state.isFullscreen) {
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
        onDispose {
            if (state.isFullscreen) {
                (context as? Activity)?.let { act ->
                    WindowCompat.getInsetsController(act.window, act.window.decorView)
                        .show(WindowInsetsCompat.Type.systemBars())
                    act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
        }
    }

    val activeVideo = state.activeVideo
    if (activeVideo != null) {
        WatchScreen(
            video = activeVideo,
            state = state,
            aiState = aiStates[activeVideo.id] ?: AiInsightUiState.Idle,
            onBack = { viewModel.closeWatchPage() },
            onSelectVideo = { viewModel.openVideo(it) },
            onToggleSubscribe = { viewModel.toggleSubscription(activeVideo.channel) },
            onToggleReaction = { viewModel.toggleReaction(activeVideo.id, it) },
            onToggleWatchLater = { viewModel.toggleWatchLater(activeVideo.id) },
            onToggleTheaterMode = { viewModel.toggleTheaterMode() },
            onSetFullscreen = { viewModel.setFullscreen(it) },
            onPostComment = { viewModel.postComment(activeVideo.id, it) },
            onSaveProgress = { pos -> viewModel.savePlaybackPosition(activeVideo.id, pos) },
            onSummarizeVideo = { aiViewModel.summarizeVideo(activeVideo) },
            onAskVideoQuestion = { question -> aiViewModel.askAboutVideo(activeVideo, question) },
        )
        return
    }

    if (state.destination != StreamDestination.HOME) {
        BackHandler {
            val fallback = when (state.destination) {
                StreamDestination.HISTORY,
                StreamDestination.WATCH_LATER,
                StreamDestination.LIKED -> StreamDestination.LIBRARY
                else -> StreamDestination.HOME
            }
            viewModel.selectDestination(fallback)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isWideScreen = maxWidth >= 700.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column {
                    StreamFreeTopBar(
                        searchQuery = state.searchQuery,
                        isWideScreen = isWideScreen,
                        apiSourceMode = state.apiSourceMode,
                        onSearchChange = { viewModel.updateSearchQuery(it) },
                        onSearchSubmit = { viewModel.submitSearch() },
                        onToggleSidebar = { viewModel.toggleSidebar() },
                        onLogoClick = {
                            viewModel.updateSearchQuery("")
                            viewModel.selectDestination(StreamDestination.HOME)
                        },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            },
            bottomBar = {
                if (!isWideScreen) {
                    StreamFreeBottomBar(
                        activeDestination = state.destination,
                        onSelectDestination = { viewModel.selectDestination(it) },
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isWideScreen) {
                    StreamFreeSidebar(
                        expanded = state.isSidebarExpanded,
                        activeDestination = state.destination,
                        subscribedChannels = state.subscribedChannels,
                        onSelectDestination = { viewModel.selectDestination(it) },
                        onChannelClick = { channel ->
                            viewModel.updateSearchQuery(channel.name)
                            viewModel.selectDestination(StreamDestination.HOME)
                        },
                    )
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (state.destination) {
                        StreamDestination.HOME -> HomeFeedScreen(
                            state = state,
                            onCategorySelected = { viewModel.selectCategory(it) },
                            onVideoClick = { viewModel.openVideo(it) },
                            onToggleWatchLater = { viewModel.toggleWatchLater(it) },
                            onRefresh = { viewModel.refreshFeed() },
                        )

                        StreamDestination.SHORTS -> ShortsScreen(
                            state = state,
                            onToggleSubscribe = { viewModel.toggleSubscription(it.channel) },
                            onToggleLike = { viewModel.toggleReaction(it, ReactionType.LIKE) },
                            onToggleWatchLater = { viewModel.toggleWatchLater(it) },
                        )

                        StreamDestination.SUBSCRIPTIONS -> SubscriptionsScreen(
                            state = state,
                            onVideoClick = { viewModel.openVideo(it) },
                            onToggleWatchLater = { viewModel.toggleWatchLater(it) },
                        )

                        StreamDestination.LIBRARY -> LibraryScreen(
                            state = state,
                            onOpenDestination = { viewModel.selectDestination(it) },
                            onVideoClick = { viewModel.openVideo(it) },
                        )

                        StreamDestination.HISTORY -> HistoryCollectionScreen(
                            state = state,
                            onVideoClick = { viewModel.openVideo(it) },
                            onToggleWatchLater = { viewModel.toggleWatchLater(it) },
                            onClearHistory = { viewModel.clearHistory() },
                        )

                        StreamDestination.WATCH_LATER -> WatchLaterCollectionScreen(
                            state = state,
                            onVideoClick = { viewModel.openVideo(it) },
                            onToggleWatchLater = { viewModel.toggleWatchLater(it) },
                        )

                        StreamDestination.LIKED -> LikedCollectionScreen(
                            state = state,
                            onVideoClick = { viewModel.openVideo(it) },
                            onToggleWatchLater = { viewModel.toggleWatchLater(it) },
                        )
                    }
                }
            }
        }
    }
}
