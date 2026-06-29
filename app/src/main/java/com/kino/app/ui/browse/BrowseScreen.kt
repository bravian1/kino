package com.kino.app.ui.browse

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems
import com.kino.app.R
import com.kino.app.core.MediaType
import com.kino.app.domain.model.MediaItem
import com.kino.app.ui.components.FocusableMediaCard
import com.kino.app.ui.components.LoadingState
import com.kino.app.ui.theme.KinoAccent
import com.kino.app.ui.theme.KinoDimens
import com.kino.app.ui.theme.KinoGlass
import com.kino.app.ui.theme.KinoTextPrimary
import com.kino.app.ui.theme.KinoTextSecondary

@Composable
fun BrowseScreen(
    mediaType: MediaType,
    onMediaClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BrowseViewModel = hiltViewModel()
) {
    LaunchedEffect(mediaType) {
        viewModel.initialize(mediaType)
    }

    val uiState by viewModel.uiState.collectAsState()
    val pagingItems = viewModel.pagingFlow.collectAsLazyPagingItems()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        Text(
            text = if (mediaType == MediaType.MOVIE) {
                stringResource(R.string.movies)
            } else {
                stringResource(R.string.tv_shows)
            },
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        Crossfade(
            targetState = uiState,
            animationSpec = tween(500),
            label = "browseContentTransition",
            modifier = Modifier.weight(1f)
        ) { state ->
            if (state.isLoadingGenres) {
                LoadingState(modifier = Modifier.fillMaxSize())
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            GenreChip(
                                label = stringResource(R.string.all),
                                selected = state.selectedGenreId == null,
                                onClick = { viewModel.selectGenre(null) }
                            )
                        }
                        items(state.genres, key = { it.id }) { genre ->
                            GenreChip(
                                label = genre.name,
                                selected = state.selectedGenreId == genre.id,
                                onClick = { viewModel.selectGenre(genre.id) }
                            )
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = KinoDimens.posterWidthPhone),
                        contentPadding = PaddingValues(24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            count = pagingItems.itemCount,
                            key = { index ->
                                val item = pagingItems[index]
                                if (item != null) "${item.mediaType}-${item.id}" else index
                            }
                        ) { index ->
                            val item = pagingItems[index]
                            if (item != null) {
                                FocusableMediaCard(
                                    item = item,
                                    onClick = { onMediaClick(item) },
                                    fillWidth = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GenreChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) KinoAccent.copy(alpha = 0.25f) else KinoGlass,
        animationSpec = tween(250),
        label = "genreChipBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) KinoTextPrimary else KinoTextSecondary,
        animationSpec = tween(250),
        label = "genreChipText"
    )

    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = textColor,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}
