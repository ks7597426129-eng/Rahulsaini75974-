package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.WatchLater
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WatchLater
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ApiSourceMode
import com.example.data.model.ChannelInfo
import com.example.data.model.StreamDestination
import com.example.ui.theme.StreamMint

@Composable
fun StreamFreeTopBar(
    searchQuery: String,
    isWideScreen: Boolean,
    apiSourceMode: ApiSourceMode,
    onSearchChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onToggleSidebar: () -> Unit,
    onLogoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var compactSearchOpen by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .height(60.dp)
            .padding(horizontal = if (isWideScreen) 12.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!isWideScreen && compactSearchOpen) {
            IconButton(
                onClick = { compactSearchOpen = false },
                modifier = Modifier.testTag("close_search_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            SearchPillField(
                query = searchQuery,
                onQueryChange = onSearchChange,
                onSubmit = {
                    onSearchSubmit()
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
            )
        } else {
            if (isWideScreen) {
                IconButton(
                    onClick = onToggleSidebar,
                    modifier = Modifier.testTag("sidebar_toggle_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = stringResource(R.string.toggle_sidebar),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onLogoClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("brand_logo_button"),
            ) {
                StreamFreeLogo(showAdFreeBadge = true)
            }

            if (isWideScreen) {
                Spacer(modifier = Modifier.weight(1f))
                SearchPillField(
                    query = searchQuery,
                    onQueryChange = onSearchChange,
                    onSubmit = onSearchSubmit,
                    modifier = Modifier
                        .widthIn(min = 260.dp, max = 520.dp)
                        .weight(2f, fill = false),
                )
                Spacer(modifier = Modifier.weight(1f))
                ApiStatusPill(apiSourceMode = apiSourceMode)
            } else {
                Spacer(modifier = Modifier.weight(1f))
                ApiStatusPill(
                    apiSourceMode = apiSourceMode,
                    compact = true,
                )
                IconButton(
                    onClick = { compactSearchOpen = true },
                    modifier = Modifier.testTag("open_search_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}

@Composable
private fun ApiStatusPill(
    apiSourceMode: ApiSourceMode,
    compact: Boolean = false,
) {
    val isLive = apiSourceMode == ApiSourceMode.YOUTUBE_LIVE
    Row(
        modifier = Modifier
            .padding(end = if (compact) 2.dp else 8.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(50))
                .background(if (isLive) StreamMint else MaterialTheme.colorScheme.primary),
        )
        if (!compact) {
            Text(
                text = if (isLive) stringResource(R.string.api_status_live) else stringResource(R.string.api_status_local),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        } else {
            Text(
                text = if (isLive) "LIVE" else "FREE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun SearchPillField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input"),
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.testTag("clear_search_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.clear_search),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun StreamFreeSidebar(
    expanded: Boolean,
    activeDestination: StreamDestination,
    subscribedChannels: List<ChannelInfo>,
    onSelectDestination: (StreamDestination) -> Unit,
    onChannelClick: (ChannelInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val width = if (expanded) 224.dp else 72.dp
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(width)
            .animateContentSize()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        val primaryItems = listOf(
            StreamDestination.HOME,
            StreamDestination.SHORTS,
            StreamDestination.SUBSCRIPTIONS,
        )
        primaryItems.forEach { dest ->
            SidebarItemRow(
                destination = dest,
                selected = dest == activeDestination,
                expanded = expanded,
                onClick = { onSelectDestination(dest) },
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            color = MaterialTheme.colorScheme.outline,
        )

        val libraryItems = listOf(
            StreamDestination.LIBRARY,
            StreamDestination.HISTORY,
            StreamDestination.WATCH_LATER,
            StreamDestination.LIKED,
        )
        libraryItems.forEach { dest ->
            SidebarItemRow(
                destination = dest,
                selected = dest == activeDestination,
                expanded = expanded,
                onClick = { onSelectDestination(dest) },
            )
        }

        AnimatedVisibility(visible = expanded && subscribedChannels.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                    color = MaterialTheme.colorScheme.outline,
                )
                Text(
                    text = "Subscribed",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
                subscribedChannels.take(6).forEach { channel ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onChannelClick(channel) }
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ChannelAvatar(channel = channel, size = 26.dp)
                        Text(
                            text = channel.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarItemRow(
    destination: StreamDestination,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (selected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
    val tint = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
    val icon = destinationIcon(destination, selected)

    if (expanded) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bg)
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp)
                .testTag("sidebar_${destination.name.lowercase()}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(imageVector = icon, contentDescription = destination.label, tint = tint, modifier = Modifier.size(22.dp))
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bg)
                .clickable(onClick = onClick)
                .padding(horizontal = 4.dp)
                .testTag("rail_${destination.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(imageVector = icon, contentDescription = destination.label, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = when (destination) {
                    StreamDestination.SUBSCRIPTIONS -> "Subs"
                    StreamDestination.WATCH_LATER -> "Later"
                    StreamDestination.LIKED -> "Liked"
                    else -> destination.label
                },
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun StreamFreeBottomBar(
    activeDestination: StreamDestination,
    onSelectDestination: (StreamDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val destinations = listOf(
        StreamDestination.HOME,
        StreamDestination.SHORTS,
        StreamDestination.SUBSCRIPTIONS,
        StreamDestination.LIBRARY,
    )
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets.navigationBars,
    ) {
        destinations.forEach { dest ->
            val selected = activeDestination == dest ||
                (dest == StreamDestination.LIBRARY && activeDestination in listOf(
                    StreamDestination.HISTORY,
                    StreamDestination.WATCH_LATER,
                    StreamDestination.LIKED,
                ))
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectDestination(dest) },
                icon = {
                    Icon(
                        imageVector = destinationIcon(dest, selected),
                        contentDescription = dest.label,
                    )
                },
                label = {
                    Text(
                        text = if (dest == StreamDestination.SUBSCRIPTIONS) "Subs" else dest.label,
                        maxLines = 1,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onBackground,
                    selectedTextColor = MaterialTheme.colorScheme.onBackground,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier.testTag("bottom_nav_${dest.name.lowercase()}"),
            )
        }
    }
}

fun destinationIcon(destination: StreamDestination, selected: Boolean): ImageVector = when (destination) {
    StreamDestination.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    StreamDestination.SHORTS -> if (selected) Icons.Rounded.PlayCircle else Icons.Outlined.PlayCircle
    StreamDestination.SUBSCRIPTIONS -> if (selected) Icons.Rounded.Subscriptions else Icons.Outlined.Subscriptions
    StreamDestination.LIBRARY -> if (selected) Icons.Rounded.VideoLibrary else Icons.Outlined.VideoLibrary
    StreamDestination.HISTORY -> if (selected) Icons.Rounded.History else Icons.Outlined.History
    StreamDestination.WATCH_LATER -> if (selected) Icons.Rounded.WatchLater else Icons.Outlined.WatchLater
    StreamDestination.LIKED -> if (selected) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp
}
