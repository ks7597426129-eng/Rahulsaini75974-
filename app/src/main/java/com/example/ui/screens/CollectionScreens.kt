package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.WatchLater
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.WatchLater
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MainUiState
import com.example.data.model.StreamDestination
import com.example.data.model.VideoItem
import com.example.ui.components.ChannelAvatar
import com.example.ui.components.UpNextVideoRow
import com.example.ui.components.VideoCard
import com.example.ui.components.shareVideoIntent

@Composable
fun SubscriptionsScreen(
    state: MainUiState,
    onVideoClick: (VideoItem) -> Unit,
    onToggleWatchLater: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val channels = state.subscribedChannels
    val videos = state.subscriptionVideos

    if (channels.isEmpty()) {
        EmptyStatePane(
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Subscriptions,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp),
                )
            },
            message = stringResource(R.string.empty_subscriptions),
            modifier = modifier,
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Text(
            text = stringResource(R.string.nav_subscriptions),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(channels, key = { it.id }) { channel ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(68.dp),
                ) {
                    ChannelAvatar(channel = channel, size = 54.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = channel.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        VideoCollectionGrid(
            videos = videos,
            watchLaterIds = state.watchLaterIds,
            onVideoClick = onVideoClick,
            onToggleWatchLater = onToggleWatchLater,
            onShare = { shareVideoIntent(context, it) },
        )
    }
}

@Composable
fun LibraryScreen(
    state: MainUiState,
    onOpenDestination: (StreamDestination) -> Unit,
    onVideoClick: (VideoItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.nav_library),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Text(
            text = "Saved locally on this device — no login required.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LibraryStatTile(
                icon = Icons.Rounded.WatchLater,
                title = "Watch Later",
                count = state.watchLaterVideos.size,
                onClick = { onOpenDestination(StreamDestination.WATCH_LATER) },
                modifier = Modifier.weight(1f),
                testTag = "library_watch_later_card",
            )
            LibraryStatTile(
                icon = Icons.Rounded.History,
                title = "History",
                count = state.historyVideos.size,
                onClick = { onOpenDestination(StreamDestination.HISTORY) },
                modifier = Modifier.weight(1f),
                testTag = "library_history_card",
            )
            LibraryStatTile(
                icon = Icons.Rounded.ThumbUp,
                title = "Liked",
                count = state.likedVideos.size,
                onClick = { onOpenDestination(StreamDestination.LIKED) },
                modifier = Modifier.weight(1f),
                testTag = "library_liked_card",
            )
        }

        LibraryPreviewSection(
            title = stringResource(R.string.nav_history),
            videos = state.historyVideos.take(4),
            emptyHint = stringResource(R.string.empty_history),
            onViewAll = { onOpenDestination(StreamDestination.HISTORY) },
            onVideoClick = onVideoClick,
        )

        LibraryPreviewSection(
            title = stringResource(R.string.nav_watch_later),
            videos = state.watchLaterVideos.take(4),
            emptyHint = stringResource(R.string.empty_watch_later),
            onViewAll = { onOpenDestination(StreamDestination.WATCH_LATER) },
            onVideoClick = onVideoClick,
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun LibraryStatTile(
    icon: ImageVector,
    title: String,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LibraryPreviewSection(
    title: String,
    videos: List<VideoItem>,
    emptyHint: String,
    onViewAll: () -> Unit,
    onVideoClick: (VideoItem) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onViewAll),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "View all $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (videos.isEmpty()) {
            Text(
                text = emptyHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            videos.forEach { video ->
                UpNextVideoRow(
                    video = video,
                    onClick = { onVideoClick(video) },
                )
            }
        }
    }
}

@Composable
fun CollectionListScreen(
    title: String,
    videos: List<VideoItem>,
    watchLaterIds: Set<String>,
    emptyIcon: ImageVector,
    emptyMessage: String,
    onVideoClick: (VideoItem) -> Unit,
    onToggleWatchLater: (String) -> Unit,
    onClearAll: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (onClearAll != null && videos.isNotEmpty()) {
                TextButton(
                    onClick = onClearAll,
                    modifier = Modifier.testTag("clear_history_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.clear_history),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        if (videos.isEmpty()) {
            EmptyStatePane(
                icon = {
                    Icon(
                        imageVector = emptyIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp),
                    )
                },
                message = emptyMessage,
            )
        } else {
            VideoCollectionGrid(
                videos = videos,
                watchLaterIds = watchLaterIds,
                onVideoClick = onVideoClick,
                onToggleWatchLater = onToggleWatchLater,
                onShare = { shareVideoIntent(context, it) },
            )
        }
    }
}

@Composable
private fun VideoCollectionGrid(
    videos: List<VideoItem>,
    watchLaterIds: Set<String>,
    onVideoClick: (VideoItem) -> Unit,
    onToggleWatchLater: (String) -> Unit,
    onShare: (VideoItem) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 1200.dp -> 4
            maxWidth >= 860.dp -> 3
            maxWidth >= 560.dp -> 2
            else -> 1
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(videos, key = { it.id }) { video ->
                VideoCard(
                    video = video,
                    isSavedWatchLater = video.id in watchLaterIds,
                    onClick = { onVideoClick(video) },
                    onToggleWatchLater = { onToggleWatchLater(video.id) },
                    onShare = { onShare(video) },
                )
            }
        }
    }
}

@Composable
fun HistoryCollectionScreen(
    state: MainUiState,
    onVideoClick: (VideoItem) -> Unit,
    onToggleWatchLater: (String) -> Unit,
    onClearHistory: () -> Unit,
) = CollectionListScreen(
    title = stringResource(R.string.nav_history),
    videos = state.historyVideos,
    watchLaterIds = state.watchLaterIds,
    emptyIcon = Icons.Outlined.History,
    emptyMessage = stringResource(R.string.empty_history),
    onVideoClick = onVideoClick,
    onToggleWatchLater = onToggleWatchLater,
    onClearAll = onClearHistory,
)

@Composable
fun WatchLaterCollectionScreen(
    state: MainUiState,
    onVideoClick: (VideoItem) -> Unit,
    onToggleWatchLater: (String) -> Unit,
) = CollectionListScreen(
    title = stringResource(R.string.nav_watch_later),
    videos = state.watchLaterVideos,
    watchLaterIds = state.watchLaterIds,
    emptyIcon = Icons.Outlined.WatchLater,
    emptyMessage = stringResource(R.string.empty_watch_later),
    onVideoClick = onVideoClick,
    onToggleWatchLater = onToggleWatchLater,
)

@Composable
fun LikedCollectionScreen(
    state: MainUiState,
    onVideoClick: (VideoItem) -> Unit,
    onToggleWatchLater: (String) -> Unit,
) = CollectionListScreen(
    title = stringResource(R.string.nav_liked),
    videos = state.likedVideos,
    watchLaterIds = state.watchLaterIds,
    emptyIcon = Icons.Outlined.ThumbUp,
    emptyMessage = stringResource(R.string.empty_liked),
    onVideoClick = onVideoClick,
    onToggleWatchLater = onToggleWatchLater,
)
