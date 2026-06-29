package com.kino.app.ui.watchlist

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kino.app.R
import com.kino.app.core.MediaType
import com.kino.app.data.repository.WatchlistFilter
import com.kino.app.domain.model.WatchlistItem
import com.kino.app.ui.components.ActionChip
import com.kino.app.ui.components.FocusableMediaCard
import com.kino.app.ui.theme.KinoAccent
import com.kino.app.ui.theme.KinoDimens
import com.kino.app.ui.theme.KinoGlass
import com.kino.app.ui.theme.KinoTextSecondary

@Composable
fun WatchlistScreen(
    onMediaClick: (MediaType, Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WatchlistViewModel = hiltViewModel()
) {
    val items by viewModel.items.collectAsState()
    val currentFilter by viewModel.currentFilter.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = stringResource(R.string.library),
            style = MaterialTheme.typography.headlineMedium
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            FilterChip(
                label = stringResource(R.string.all),
                selected = currentFilter == WatchlistFilter.ALL,
                onClick = { viewModel.setFilter(WatchlistFilter.ALL) }
            )
            FilterChip(
                label = stringResource(R.string.watched),
                selected = currentFilter == WatchlistFilter.WATCHED,
                onClick = { viewModel.setFilter(WatchlistFilter.WATCHED) }
            )
            FilterChip(
                label = stringResource(R.string.unwatched),
                selected = currentFilter == WatchlistFilter.UNWATCHED,
                onClick = { viewModel.setFilter(WatchlistFilter.UNWATCHED) }
            )
        }

        Crossfade(
            targetState = items,
            animationSpec = tween(500),
            label = "watchlistTransition",
            modifier = Modifier.weight(1f)
        ) { currentItems ->
            if (currentItems.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_library),
                    color = KinoTextSecondary,
                    modifier = Modifier.padding(top = 24.dp)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = KinoDimens.posterWidthPhone),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(currentItems, key = { "${it.mediaType}-${it.id}" }) { item ->
                        WatchlistCard(
                            item = item,
                            onClick = { onMediaClick(item.mediaType, item.id) },
                            onToggleWatched = { viewModel.toggleWatched(item.id, !item.isWatched) },
                            onRemove = { viewModel.remove(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchlistCard(
    item: WatchlistItem,
    onClick: () -> Unit,
    onToggleWatched: () -> Unit,
    onRemove: () -> Unit
) {
    Column {
        FocusableMediaCard(
            item = com.kino.app.domain.model.MediaItem(
                id = item.id,
                mediaType = item.mediaType,
                title = item.title,
                overview = "",
                posterPath = item.posterPath,
                backdropPath = null,
                voteAverage = 0.0,
                releaseDate = null
            ),
            onClick = onClick,
            fillWidth = true
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            CardIconButton(
                icon = Icons.Filled.Check,
                contentDescription = stringResource(
                    if (item.isWatched) R.string.mark_unwatched else R.string.mark_watched
                ),
                onClick = onToggleWatched,
                tint = if (item.isWatched) KinoAccent else KinoTextSecondary
            )
            CardIconButton(
                icon = Icons.Filled.Delete,
                contentDescription = stringResource(R.string.remove_from_library),
                onClick = onRemove,
                tint = KinoTextSecondary
            )
        }
    }
}

@Composable
private fun CardIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: androidx.compose.ui.graphics.Color
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(KinoGlass)
            .clickable(onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    ActionChip(text = label, onClick = onClick, primary = selected)
}
