package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MainUiState
import com.example.data.model.ReactionType
import com.example.data.model.VideoComment
import com.example.data.model.VideoItem
import com.example.ui.AiInsightUiState
import com.example.ui.components.ChannelAvatar
import com.example.ui.components.StreamFreeVideoPlayer
import com.example.ui.components.UpNextVideoRow
import com.example.ui.components.VideoAiInsightsCard
import com.example.ui.components.formatCompactCount
import com.example.ui.components.shareVideoIntent

@Composable
fun WatchScreen(
    video: VideoItem,
    state: MainUiState,
    aiState: AiInsightUiState,
    onBack: () -> Unit,
    onSelectVideo: (VideoItem) -> Unit,
    onToggleSubscribe: () -> Unit,
    onToggleReaction: (ReactionType) -> Unit,
    onToggleWatchLater: () -> Unit,
    onToggleTheaterMode: () -> Unit,
    onSetFullscreen: (Boolean) -> Unit,
    onPostComment: (String) -> Unit,
    onSaveProgress: (Long) -> Unit,
    onSummarizeVideo: () -> Unit,
    onAskVideoQuestion: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        if (state.isFullscreen) {
            onSetFullscreen(false)
        } else {
            onBack()
        }
    }

    val context = LocalContext.current
    val isSubscribed = video.channel.id in state.subscribedChannelIds
    val reaction = state.reactions[video.id]
    val isSaved = video.id in state.watchLaterIds
    val comments = state.commentsByVideo[video.id].orEmpty()
    val upNext = remember(state.allVideos, video.id) {
        state.allVideos.filter { it.id != video.id && !it.isShort }
    }

    if (state.isFullscreen) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            StreamFreeVideoPlayer(
                video = video,
                isTheaterMode = false,
                isFullscreen = true,
                showTheaterToggle = false,
                onToggleTheaterMode = {},
                onToggleFullscreen = { onSetFullscreen(false) },
                onProgressSaved = onSaveProgress,
                modifier = Modifier.fillMaxSize(),
            )
        }
        return
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        val wideLayout = maxWidth >= 900.dp

        if (wideLayout && !state.isTheaterMode) {
            // Canonical tablet/desktop two-pane watch layout
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1.9f)
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
                ) {
                    WatchBackRow(videoTitle = video.title, onBack = onBack)
                    StreamFreeVideoPlayer(
                        video = video,
                        isTheaterMode = false,
                        isFullscreen = false,
                        showTheaterToggle = true,
                        onToggleTheaterMode = onToggleTheaterMode,
                        onToggleFullscreen = { onSetFullscreen(true) },
                        onProgressSaved = onSaveProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    VideoDetailsAndActions(
                        video = video,
                        isSubscribed = isSubscribed,
                        reaction = reaction,
                        isSaved = isSaved,
                        onToggleSubscribe = onToggleSubscribe,
                        onToggleReaction = onToggleReaction,
                        onToggleWatchLater = onToggleWatchLater,
                        onShare = { shareVideoIntent(context, video) },
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    VideoAiInsightsCard(
                        aiState = aiState,
                        onSummarize = onSummarizeVideo,
                        onAskQuestion = onAskVideoQuestion,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    CommentsSection(
                        comments = comments,
                        onPostComment = onPostComment,
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1.0f)
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(end = 16.dp, bottom = 28.dp, top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.up_next),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                    )
                    upNext.forEach { nextVideo ->
                        UpNextVideoRow(
                            video = nextVideo,
                            onClick = { onSelectVideo(nextVideo) },
                        )
                    }
                }
            }
        } else {
            // Theater mode or compact handheld vertical watch flow
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding(),
            ) {
                WatchBackRow(videoTitle = video.title, onBack = onBack)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center,
                ) {
                    StreamFreeVideoPlayer(
                        video = video,
                        isTheaterMode = state.isTheaterMode,
                        isFullscreen = false,
                        showTheaterToggle = wideLayout,
                        onToggleTheaterMode = onToggleTheaterMode,
                        onToggleFullscreen = { onSetFullscreen(true) },
                        onProgressSaved = onSaveProgress,
                        modifier = Modifier
                            .fillMaxWidth(if (state.isTheaterMode && wideLayout) 0.88f else 1f)
                            .aspectRatio(16f / 9f),
                    )
                }

                if (wideLayout && state.isTheaterMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Column(modifier = Modifier.weight(1.8f)) {
                            VideoDetailsAndActions(
                                video = video,
                                isSubscribed = isSubscribed,
                                reaction = reaction,
                                isSaved = isSaved,
                                onToggleSubscribe = onToggleSubscribe,
                                onToggleReaction = onToggleReaction,
                                onToggleWatchLater = onToggleWatchLater,
                                onShare = { shareVideoIntent(context, video) },
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            VideoAiInsightsCard(
                                aiState = aiState,
                                onSummarize = onSummarizeVideo,
                                onAskQuestion = onAskVideoQuestion,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            CommentsSection(
                                comments = comments,
                                onPostComment = onPostComment,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.up_next),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            upNext.forEach { nextVideo ->
                                UpNextVideoRow(
                                    video = nextVideo,
                                    onClick = { onSelectVideo(nextVideo) },
                                )
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        VideoDetailsAndActions(
                            video = video,
                            isSubscribed = isSubscribed,
                            reaction = reaction,
                            isSaved = isSaved,
                            onToggleSubscribe = onToggleSubscribe,
                            onToggleReaction = onToggleReaction,
                            onToggleWatchLater = onToggleWatchLater,
                            onShare = { shareVideoIntent(context, video) },
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        VideoAiInsightsCard(
                            aiState = aiState,
                            onSummarize = onSummarizeVideo,
                            onAskQuestion = onAskVideoQuestion,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        CommentsSection(
                            comments = comments,
                            onPostComment = onPostComment,
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Text(
                            text = stringResource(R.string.up_next),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        upNext.forEach { nextVideo ->
                            UpNextVideoRow(
                                video = nextVideo,
                                onClick = { onSelectVideo(nextVideo) },
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchBackRow(
    videoTitle: String,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("watch_back_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = videoTitle,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 12.dp),
        )
    }
}

@Composable
private fun VideoDetailsAndActions(
    video: VideoItem,
    isSubscribed: Boolean,
    reaction: ReactionType?,
    isSaved: Boolean,
    onToggleSubscribe: () -> Unit,
    onToggleReaction: (ReactionType) -> Unit,
    onToggleWatchLater: () -> Unit,
    onShare: () -> Unit,
) {
    var descriptionExpanded by remember(video.id) { mutableStateOf(false) }

    val likesCount = video.initialLikes + if (reaction == ReactionType.LIKE) 1 else 0
    val dislikesCount = video.initialDislikes + if (reaction == ReactionType.DISLIKE) 1 else 0

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = video.title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (video.isLive) {
                "${formatCompactCount(video.viewsCount)} watching now · Live stream"
            } else {
                "${formatCompactCount(video.viewsCount)} views · ${video.uploadTimeLabel} · #${video.category.label}"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Channel row + Subscribe button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChannelAvatar(channel = video.channel, size = 42.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = video.channel.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (video.channel.isVerified) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Verified",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Text(
                    text = video.channel.subscribersLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Button(
                onClick = onToggleSubscribe,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSubscribed) MaterialTheme.colorScheme.surfaceVariant
                    else MaterialTheme.colorScheme.onBackground,
                    contentColor = if (isSubscribed) MaterialTheme.colorScheme.onBackground
                    else MaterialTheme.colorScheme.background,
                ),
                modifier = Modifier
                    .height(42.dp)
                    .testTag("subscribe_button"),
            ) {
                if (isSubscribed) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = if (isSubscribed) stringResource(R.string.action_subscribed)
                    else stringResource(R.string.action_subscribe),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Action pills row (Like / Dislike segmented pill, Share, Save)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clickable { onToggleReaction(ReactionType.LIKE) }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("like_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (reaction == ReactionType.LIKE) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = stringResource(R.string.action_like),
                        tint = if (reaction == ReactionType.LIKE) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = formatCompactCount(likesCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                VerticalDivider(
                    modifier = Modifier.height(22.dp),
                    color = MaterialTheme.colorScheme.outline,
                )
                Row(
                    modifier = Modifier
                        .clickable { onToggleReaction(ReactionType.DISLIKE) }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("dislike_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (reaction == ReactionType.DISLIKE) Icons.Rounded.ThumbDown else Icons.Outlined.ThumbDown,
                        contentDescription = stringResource(R.string.action_dislike),
                        tint = if (reaction == ReactionType.DISLIKE) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(18.dp),
                    )
                    if (dislikesCount > 0) {
                        Text(
                            text = formatCompactCount(dislikesCount),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }

            ActionPill(
                icon = Icons.Outlined.Share,
                label = stringResource(R.string.action_share),
                highlighted = false,
                onClick = onShare,
                testTag = "share_button",
            )

            ActionPill(
                icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkAdd,
                label = if (isSaved) stringResource(R.string.action_saved) else stringResource(R.string.action_save),
                highlighted = isSaved,
                onClick = onToggleWatchLater,
                testTag = "watch_later_button",
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Expandable description card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .animateContentSize()
                .clickable { descriptionExpanded = !descriptionExpanded }
                .padding(14.dp)
                .testTag("description_box"),
        ) {
            Text(
                text = video.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = if (descriptionExpanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (descriptionExpanded) stringResource(R.string.action_show_less)
                else stringResource(R.string.action_show_more),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun ActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (highlighted) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
        )
    }
}

@Composable
private fun CommentsSection(
    comments: List<VideoComment>,
    onPostComment: (String) -> Unit,
) {
    var draft by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "${stringResource(R.string.comments_header)} · ${comments.size}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (draft.isEmpty()) {
                    Text(
                        text = stringResource(R.string.add_comment_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comment_input"),
                )
            }
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        onPostComment(draft)
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank(),
                modifier = Modifier.testTag("post_comment_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = stringResource(R.string.post_comment),
                    tint = if (draft.isNotBlank()) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        comments.forEach { comment ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (comment.isLocalUser) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = comment.authorName.firstOrNull()?.uppercase() ?: "Y",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = comment.authorName,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = comment.timestampLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = comment.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}
