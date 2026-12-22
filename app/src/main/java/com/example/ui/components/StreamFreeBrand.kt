package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChannelInfo
import com.example.data.model.VideoItem
import com.example.ui.theme.StreamCoral
import com.example.ui.theme.StreamCrimson
import kotlin.math.abs

@Composable
fun StreamFreeLogo(
    modifier: Modifier = Modifier,
    showAdFreeBadge: Boolean = true,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(StreamCrimson, StreamCoral))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
        )
        if (showAdFreeBadge) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(6.dp),
                    )
                    .padding(horizontal = 5.dp, vertical = 2.dp),
            ) {
                Text(
                    text = stringResource(R.string.brand_badge_ad_free),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun ChannelAvatar(
    channel: ChannelInfo,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
) {
    val bgColor = Color(channel.avatarColorHex)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(bgColor, bgColor.copy(alpha = 0.72f))
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = channel.initials,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = (size.value * 0.36f).sp,
                fontWeight = FontWeight.Bold,
            ),
            color = Color.White,
        )
    }
}

fun formatCompactCount(count: Long): String {
    val value = abs(count)
    return when {
        value >= 1_000_000L -> {
            val m = value / 1_000_000.0
            if (m >= 10.0) "${m.toInt()}M" else "%.1fM".format(m).replace(".0M", "M")
        }
        value >= 1_000L -> {
            val k = value / 1_000.0
            if (k >= 10.0) "${k.toInt()}K" else "%.1fK".format(k).replace(".0K", "K")
        }
        else -> value.toString()
    }
}

fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

fun shareVideoIntent(context: Context, video: VideoItem) {
    val link = when {
        video.youtubeVideoId != null -> "https://www.youtube.com/watch?v=${video.youtubeVideoId}"
        video.streamUrl != null -> video.streamUrl
        else -> "StreamFree: ${video.title}"
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, video.title)
        putExtra(Intent.EXTRA_TEXT, "${video.title} — ${video.channel.name}\n$link")
    }
    context.startActivity(Intent.createChooser(intent, "Share video"))
}
