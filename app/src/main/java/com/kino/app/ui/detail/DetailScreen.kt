package com.kino.app.ui.detail

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.kino.app.R
import com.kino.app.core.MediaType
import com.kino.app.core.backdropUrl
import com.kino.app.core.profileUrl
import com.kino.app.core.stillUrl
import com.kino.app.domain.model.EpisodeDetail
import com.kino.app.ui.components.ActionChip
import com.kino.app.ui.components.ErrorState
import com.kino.app.ui.components.LoadingState
import com.kino.app.ui.components.RatingBadge
import com.kino.app.ui.theme.KinoAccent
import com.kino.app.ui.theme.KinoBackground
import com.kino.app.ui.theme.KinoGlass
import com.kino.app.ui.theme.KinoTextSecondary
import com.kino.app.core.rememberUseCinematicDetail
import com.kino.app.core.openYouTubeTrailer

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    onPlay: (MediaType, Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isInWatchlist by viewModel.isInWatchlist.collectAsState()
    val isWatched by viewModel.isWatched.collectAsState()
    val useCinematicLayout = rememberUseCinematicDetail()
    val context = LocalContext.current

    Crossfade(
        targetState = uiState,
        animationSpec = tween(500),
        label = "detailScreenStateTransition",
        modifier = modifier
    ) { state ->
        when {
            state.isLoading -> LoadingState(Modifier.fillMaxSize())
            state.error != null -> ErrorState(
                message = state.error ?: stringResource(R.string.error_generic),
                onRetry = viewModel::loadDetail,
                modifier = Modifier.fillMaxSize()
            )
            state.detail != null -> {
                val detail = state.detail!!
                if (useCinematicLayout) {
                    CinematicDetailLayout(
                        detail = detail,
                        state = state,
                        isInWatchlist = isInWatchlist,
                        isWatched = isWatched,
                        onBack = onBack,
                        onPlay = { season, episode ->
                            if (detail.mediaType == MediaType.TV) {
                                onPlay(detail.mediaType, detail.id, season, episode)
                            } else {
                                onPlay(detail.mediaType, detail.id, 1, 1)
                            }
                        },
                        onToggleWatchlist = viewModel::toggleWatchlist,
                        onToggleWatched = viewModel::toggleWatched,
                        onSelectSeason = viewModel::selectSeason,
                        onPreviousSeason = viewModel::previousSeason,
                        onNextSeason = viewModel::nextSeason,
                        canGoToPreviousSeason = viewModel.canGoToPreviousSeason(),
                        canGoToNextSeason = viewModel.canGoToNextSeason(),
                        modifier = modifier
                    )
                } else {
                Box(modifier = Modifier.fillMaxSize().background(KinoBackground)) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 48.dp)
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                            ) {
                                AsyncImage(
                                    model = backdropUrl(detail.backdropPath ?: detail.posterPath),
                                    contentDescription = detail.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    KinoBackground.copy(0.5f),
                                                    KinoBackground
                                                )
                                            )
                                        )
                                )
                            }
                        }
                        item {
                          Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                                Text(text = detail.title, style = MaterialTheme.typography.displayLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    detail.ratings.tmdb?.let {
                                        RatingBadge("TMDB", String.format("%.1f", it))
                                    }
                                    detail.ratings.imdb?.let { RatingBadge("IMDb", it) }
                                    detail.ratings.rottenTomatoes?.let { RatingBadge("RT", it) }
                                    detail.ratings.metacritic?.let { RatingBadge("MC", it) }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = buildString {
                                        detail.releaseDate?.take(4)?.let { append(it) }
                                        if (detail.genres.isNotEmpty()) {
                                            if (isNotEmpty()) append(" · ")
                                            append(detail.genres.joinToString(", "))
                                        }
                                        detail.runtime?.let {
                                            if (isNotEmpty()) append(" · ")
                                            append("$it min")
                                        }
                                        detail.numberOfSeasons?.let {
                                            if (isNotEmpty()) append(" · ")
                                            append("$it seasons")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = KinoTextSecondary
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(text = detail.overview, style = MaterialTheme.typography.bodyLarge)
                                Spacer(modifier = Modifier.height(20.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    ActionChip(
                                        text = if (detail.mediaType == MediaType.TV) {
                                            val s = state.selectedSeason ?: 1
                                            val e = state.selectedEpisode ?: 1
                                            "${stringResource(R.string.play)} · S${s}E${e}"
                                        } else {
                                            stringResource(R.string.play)
                                        },
                                        onClick = {
                                            if (detail.mediaType == MediaType.TV) {
                                                onPlay(
                                                    detail.mediaType,
                                                    detail.id,
                                                    state.selectedSeason ?: 1,
                                                    state.selectedEpisode ?: 1
                                                )
                                            } else {
                                                onPlay(detail.mediaType, detail.id, 1, 1)
                                            }
                                        }
                                    )
                                    ActionChip(
                                        text = if (isInWatchlist) {
                                            stringResource(R.string.remove_from_library)
                                        } else {
                                            stringResource(R.string.add_to_library)
                                        },
                                        onClick = viewModel::toggleWatchlist,
                                        primary = false
                                    )
                                    ActionChip(
                                        text = if (isWatched) {
                                            stringResource(R.string.mark_unwatched)
                                        } else {
                                            stringResource(R.string.mark_watched)
                                        },
                                        onClick = viewModel::toggleWatched,
                                        primary = false
                                    )
                                    detail.trailerYouTubeKey?.let { key ->
                                        ActionChip(
                                            text = stringResource(R.string.trailer),
                                            onClick = { openYouTubeTrailer(context, key) },
                                            primary = false
                                        )
                                    }
                                }
                          }
                            }

                            if (detail.mediaType == MediaType.TV && detail.seasons.isNotEmpty()) {
                                item {
                                  Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                                    Spacer(modifier = Modifier.height(28.dp))
                                    Text(
                                        text = stringResource(R.string.episodes),
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(detail.seasons, key = { it.seasonNumber }) { s ->
                                            ActionChip(
                                                text = s.name,
                                                onClick = { viewModel.selectSeason(s.seasonNumber) },
                                                primary = s.seasonNumber == state.selectedSeason
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                  }
                                }

                                when {
                                    state.episodesLoading -> item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(color = KinoAccent)
                                        }
                                    }
                                    state.episodesError -> item {
                                        Text(
                                            text = stringResource(R.string.error_generic),
                                            color = KinoTextSecondary,
                                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                                        )
                                    }
                                    else -> items(state.episodes, key = { it.episodeNumber }) { ep ->
                                        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                                            EpisodeRow(
                                                episode = ep,
                                                onClick = {
                                                    onPlay(
                                                        detail.mediaType,
                                                        detail.id,
                                                        state.selectedSeason ?: 1,
                                                        ep.episodeNumber
                                                    )
                                                }
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                        }
                                    }
                                }
                            }

                            item {
                                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                                    Spacer(modifier = Modifier.height(28.dp))
                                    Text(
                                        text = stringResource(R.string.cast),
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }
                            item {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 24.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(detail.cast, key = { it.id }) { member ->
                                        Column(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(KinoGlass)
                                                .padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            AsyncImage(
                                                model = profileUrl(member.profilePath),
                                                contentDescription = member.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .height(120.dp)
                                                    .fillMaxWidth(0.9f)
                                                    .clip(RoundedCornerShape(8.dp))
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = member.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = member.character,
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                    }

                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = Color.White
                        )
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun EpisodeRow(
    episode: EpisodeDetail,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(KinoGlass)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
            Box(
                modifier = Modifier
                    .width(132.dp)
                    .height(74.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(KinoBackground),
                contentAlignment = Alignment.Center
            ) {
                if (episode.stillPath != null) {
                    AsyncImage(
                        model = stillUrl(episode.stillPath),
                        contentDescription = episode.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = episode.episodeNumber.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = KinoTextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${episode.episodeNumber}. ${episode.name}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = buildString {
                        episode.airDate?.takeIf { it.isNotBlank() }?.let { append(it) }
                        episode.runtime?.let {
                            if (isNotEmpty()) append(" · ")
                            append("$it min")
                        }
                        if (episode.voteAverage > 0) {
                            if (isNotEmpty()) append(" · ")
                            append(String.format("%.1f", episode.voteAverage))
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = KinoTextSecondary
                )
            }
    }
}
