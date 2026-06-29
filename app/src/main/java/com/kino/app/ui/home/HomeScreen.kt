package com.kino.app.ui.home

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kino.app.R
import com.kino.app.core.LayoutProfile
import com.kino.app.core.rememberLayoutProfile
import com.kino.app.domain.model.MediaItem
import com.kino.app.ui.components.ContentShelf
import com.kino.app.ui.components.ErrorState
import com.kino.app.ui.components.HeroCarousel
import com.kino.app.ui.components.LoadingState
import com.kino.app.ui.theme.KinoDimens

@Composable
fun HomeScreen(
    onMediaClick: (MediaItem) -> Unit,
    onPlay: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val layoutProfile = rememberLayoutProfile()
    val configuration = LocalConfiguration.current
    val tvHeroHeight = if (layoutProfile == LayoutProfile.Tv) {
        (configuration.screenHeightDp * 0.62f).dp
    } else {
        null
    }

    androidx.compose.animation.Crossfade(
        targetState = uiState,
        animationSpec = androidx.compose.animation.core.tween(500),
        label = "homeScreenStateTransition",
        modifier = modifier
    ) { state ->
        when {
            state.isLoading -> LoadingState(Modifier.fillMaxSize())
            state.error != null -> ErrorState(
                message = state.error ?: stringResource(R.string.error_generic),
                onRetry = viewModel::load,
                modifier = Modifier.fillMaxSize()
            )
            else -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        HeroCarousel(
                            items = state.trending,
                            onItemClick = onMediaClick,
                            onPlay = onPlay,
                            height = tvHeroHeight
                        )
                    }
                    item { Spacer(modifier = Modifier.height(KinoDimens.shelfSpacing)) }
                    item {
                        ContentShelf(
                            title = stringResource(R.string.trending),
                            items = state.trending,
                            onItemClick = onMediaClick
                        )
                    }
                    item { Spacer(modifier = Modifier.height(KinoDimens.shelfSpacing)) }
                    item {
                        ContentShelf(
                            title = stringResource(R.string.popular),
                            items = state.popularMovies,
                            onItemClick = onMediaClick
                        )
                    }
                    item { Spacer(modifier = Modifier.height(KinoDimens.shelfSpacing)) }
                    item {
                        ContentShelf(
                            title = stringResource(R.string.top_rated),
                            items = state.topRatedMovies,
                            onItemClick = onMediaClick
                        )
                    }
                    item { Spacer(modifier = Modifier.height(KinoDimens.shelfSpacing)) }
                    item {
                        ContentShelf(
                            title = stringResource(R.string.now_playing),
                            items = state.nowPlaying,
                            onItemClick = onMediaClick
                        )
                    }
                    item { Spacer(modifier = Modifier.height(KinoDimens.shelfSpacing)) }
                    item {
                        ContentShelf(
                            title = stringResource(R.string.tv_shows),
                            items = state.popularTv,
                            onItemClick = onMediaClick
                        )
                    }
                    item { Spacer(modifier = Modifier.height(48.dp)) }
                }
            }
        }
    }
}
