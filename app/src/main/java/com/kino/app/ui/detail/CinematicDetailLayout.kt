package com.kino.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kino.app.R
import com.kino.app.core.MediaType
import com.kino.app.core.profileUrl
import com.kino.app.core.rememberLayoutMetrics
import com.kino.app.core.episodePanelWidth
import com.kino.app.core.stillUrl
import com.kino.app.domain.model.EpisodeDetail
import com.kino.app.domain.model.MediaDetail
import com.kino.app.ui.theme.KinoAccent
import com.kino.app.ui.theme.KinoBackground
import com.kino.app.ui.theme.KinoGlass
import com.kino.app.ui.theme.KinoTextPrimary
import com.kino.app.ui.theme.KinoTextSecondary

@Composable
fun CinematicDetailLayout(
    detail: MediaDetail,
    state: DetailUiState,
    isInWatchlist: Boolean,
    isWatched: Boolean,
    onBack: () -> Unit,
    onPlay: (season: Int, episode: Int) -> Unit,
    onToggleWatchlist: () -> Unit,
    onToggleWatched: () -> Unit,
    onSelectSeason: (Int) -> Unit,
    onPreviousSeason: () -> Unit,
    onNextSeason: () -> Unit,
    canGoToPreviousSeason: Boolean,
    canGoToNextSeason: Boolean,
    modifier: Modifier = Modifier
) {
    val layoutMetrics = rememberLayoutMetrics()
    var showMoreInfo by remember { mutableStateOf(false) }
    val isTvShow = detail.mediaType == MediaType.TV
    val trailerPlayback = rememberTrailerPlayback(detail.trailerYouTubeKey, detail.mediaType)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        CinematicBackdrop(
            backdropPath = detail.backdropPath,
            posterPath = detail.posterPath,
            title = detail.title,
            trailerKey = detail.trailerYouTubeKey,
            isTrailerPlaying = trailerPlayback.isPlaying,
            trailerMuted = trailerPlayback.muted,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0f to Color.Black.copy(alpha = 0.92f),
                            0.45f to Color.Black.copy(alpha = 0.55f),
                            0.72f to Color.Black.copy(alpha = 0.25f),
                            1f to Color.Black.copy(alpha = 0.65f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Black.copy(alpha = 0.15f),
                            0.55f to Color.Transparent,
                            0.82f to Color.Black.copy(alpha = 0.75f),
                            1f to Color.Black.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(start = 24.dp, top = 24.dp)
                .align(Alignment.TopStart)
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = Color.White
            )
        }

        if (!isTvShow) {
            CinematicMoreInfoButton(
                expanded = showMoreInfo,
                onClick = { showMoreInfo = !showMoreInfo },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 24.dp, end = 24.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 48.dp,
                    end = if (isTvShow) 32.dp else 48.dp,
                    bottom = 40.dp,
                    top = 88.dp
                ),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = detail.title,
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (detail.genres.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(detail.genres) { genre ->
                            GenrePill(text = genre)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                CinematicActionRow(
                    playLabel = if (isTvShow) {
                        val s = state.selectedSeason ?: 1
                        val e = state.selectedEpisode ?: 1
                        "${stringResource(R.string.play)} · S${s}E${e}"
                    } else {
                        stringResource(R.string.play)
                    },
                    hasTrailer = detail.trailerYouTubeKey != null,
                    isInWatchlist = isInWatchlist,
                    isWatched = isWatched,
                    onPlay = {
                        onPlay(
                            state.selectedSeason ?: 1,
                            state.selectedEpisode ?: 1
                        )
                    },
                    onToggleWatchlist = onToggleWatchlist,
                    onToggleWatched = onToggleWatched,
                    onTrailer = { trailerPlayback.startNow(true) }
                )
                Spacer(modifier = Modifier.height(14.dp))
                CinematicMetadataRow(detail = detail)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = detail.overview.ifBlank { stringResource(R.string.no_overview) },
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = if (isTvShow) 3 else 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isTvShow && detail.seasons.isNotEmpty()) {
                Spacer(modifier = Modifier.width(32.dp))
                TvEpisodePanel(
                    state = state,
                    seasons = detail.seasons,
                    canGoToPreviousSeason = canGoToPreviousSeason,
                    canGoToNextSeason = canGoToNextSeason,
                    onPreviousSeason = onPreviousSeason,
                    onNextSeason = onNextSeason,
                    onSelectSeason = onSelectSeason,
                    onEpisodePlay = { episode ->
                        onPlay(state.selectedSeason ?: 1, episode.episodeNumber)
                    },
                    onMoreInfoClick = { showMoreInfo = !showMoreInfo },
                    showMoreInfo = showMoreInfo,
                    modifier = Modifier
                        .width(layoutMetrics.episodePanelWidth())
                        .fillMaxHeight(0.92f)
                )
            }
        }

        if (showMoreInfo) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showMoreInfo = false }
                    )
            ) {
                CastOverlay(
                    cast = detail.cast,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
private fun GenrePill(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = Color.White,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

@Composable
private fun CinematicActionRow(
    playLabel: String,
    hasTrailer: Boolean,
    isInWatchlist: Boolean,
    isWatched: Boolean,
    onPlay: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onToggleWatched: () -> Unit,
    onTrailer: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CinematicPlayButton(text = playLabel, onClick = onPlay)
        CinematicIconButton(
            icon = if (isInWatchlist) Icons.Default.Check else Icons.Default.Add,
            contentDescription = if (isInWatchlist) {
                stringResource(R.string.remove_from_library)
            } else {
                stringResource(R.string.add_to_library)
            },
            onClick = onToggleWatchlist
        )
        CinematicIconButton(
            icon = Icons.Default.Visibility,
            contentDescription = if (isWatched) {
                stringResource(R.string.mark_unwatched)
            } else {
                stringResource(R.string.mark_watched)
            },
            onClick = onToggleWatched,
            selected = isWatched
        )
        if (hasTrailer) {
            CinematicTrailerButton(onClick = onTrailer)
        }
    }
}

@Composable
private fun CinematicTrailerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(
                if (isFocused) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.45f)
            )
            .focusable(interactionSource = interactionSource)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            Icons.Default.Movie,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = stringResource(R.string.trailer),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
        )
    }
}

@Composable
private fun CinematicPlayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(if (isFocused) Color.White else Color.White.copy(alpha = 0.95f))
            .focusable(interactionSource = interactionSource)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            Icons.Default.PlayArrow,
            contentDescription = null,
            tint = KinoBackground,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = KinoBackground
        )
    }
}

@Composable
private fun CinematicIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val background = when {
        isFocused -> Color.White.copy(alpha = 0.35f)
        selected -> KinoAccent.copy(alpha = 0.55f)
        else -> Color.Black.copy(alpha = 0.45f)
    }

    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(background)
            .focusable(interactionSource = interactionSource)
    ) {
        Icon(icon, contentDescription = contentDescription, tint = Color.White)
    }
}

@Composable
private fun CinematicMetadataRow(detail: MediaDetail) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        detail.releaseDate?.take(4)?.let { year ->
            Text(text = year, style = MaterialTheme.typography.bodyMedium, color = KinoTextSecondary)
        }
        detail.ratings.tmdb?.takeIf { it > 0 }?.let { rating ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = String.format("%.1f", rating),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }
        detail.runtime?.let { runtime ->
            Text(
                text = stringResource(R.string.runtime_minutes, runtime),
                style = MaterialTheme.typography.bodyMedium,
                color = KinoTextSecondary
            )
        }
        detail.numberOfSeasons?.let { seasons ->
            Text(
                text = stringResource(R.string.season_count, seasons),
                style = MaterialTheme.typography.bodyMedium,
                color = KinoTextSecondary
            )
        }
    }
}

@Composable
private fun CinematicMoreInfoButton(
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (isFocused || expanded) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.45f)
            )
            .focusable(interactionSource = interactionSource)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = stringResource(R.string.more_information),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
        )
        Icon(
            Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = Color.White
        )
    }
}

@Composable
private fun TvEpisodePanel(
    state: DetailUiState,
    seasons: List<com.kino.app.domain.model.SeasonInfo>,
    canGoToPreviousSeason: Boolean,
    canGoToNextSeason: Boolean,
    onPreviousSeason: () -> Unit,
    onNextSeason: () -> Unit,
    onSelectSeason: (Int) -> Unit,
    onEpisodePlay: (EpisodeDetail) -> Unit,
    onMoreInfoClick: () -> Unit,
    showMoreInfo: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SeasonNavChip(
                text = stringResource(R.string.previous),
                enabled = canGoToPreviousSeason,
                onClick = onPreviousSeason
            )
            val seasonNumber = state.selectedSeason ?: seasons.first().seasonNumber
            SeasonSelector(
                seasonNumber = seasonNumber,
                seasons = seasons,
                onSelectSeason = onSelectSeason,
                modifier = Modifier.weight(1f, fill = false)
            )
            SeasonNavChip(
                text = stringResource(R.string.next),
                enabled = canGoToNextSeason,
                onClick = onNextSeason
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            state.episodesLoading -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = KinoAccent)
                }
            }
            state.episodesError -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.error_generic),
                        color = KinoTextSecondary
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.episodes, key = { it.episodeNumber }) { episode ->
                        TvEpisodeRow(
                            episode = episode,
                            selected = episode.episodeNumber == state.selectedEpisode,
                            onClick = {
                                onEpisodePlay(episode)
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        CinematicMoreInfoButton(
            expanded = showMoreInfo,
            onClick = onMoreInfoClick,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun SeasonNavChip(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = if (enabled) Color.White else KinoTextSecondary.copy(alpha = 0.5f),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(KinoGlass)
            .focusable(enabled = enabled, interactionSource = interactionSource)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}

@Composable
private fun SeasonSelector(
    seasonNumber: Int,
    seasons: List<com.kino.app.domain.model.SeasonInfo>,
    onSelectSeason: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(KinoGlass)
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.season_label, seasonNumber),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        if (expanded) {
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(seasons, key = { it.seasonNumber }) { season ->
                    Text(
                        text = season.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (season.seasonNumber == seasonNumber) KinoAccent else Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(KinoGlass)
                            .clickable {
                                onSelectSeason(season.seasonNumber)
                                expanded = false
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TvEpisodeRow(
    episode: EpisodeDetail,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    isFocused -> Color.White.copy(alpha = 0.18f)
                    selected -> Color.White.copy(alpha = 0.10f)
                    else -> Color.Transparent
                }
            )
            .focusable(interactionSource = interactionSource)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = episode.episodeNumber.toString().padStart(2, '0'),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            episode.runtime?.let { runtime ->
                Text(
                    text = stringResource(R.string.runtime_minutes, runtime),
                    style = MaterialTheme.typography.bodyMedium,
                    color = KinoTextSecondary
                )
            }
            Text(
                text = episode.name,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .width(96.dp)
                .height(54.dp)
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
            }
        }
    }
}

@Composable
private fun CastOverlay(
    cast: List<com.kino.app.domain.model.CastMember>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp, vertical = 24.dp)
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color.Black.copy(alpha = 0.92f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(24.dp)
    ) {
        Text(
            text = stringResource(R.string.cast),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(cast, key = { it.id }) { member ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(100.dp)
                ) {
                    AsyncImage(
                        model = profileUrl(member.profilePath),
                        contentDescription = member.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = member.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = member.character,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KinoTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
