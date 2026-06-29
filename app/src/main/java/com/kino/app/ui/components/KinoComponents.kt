package com.kino.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kino.app.R
import com.kino.app.core.backdropUrl
import com.kino.app.core.posterUrl
import com.kino.app.domain.model.MediaItem
import com.kino.app.ui.theme.KinoAccent
import com.kino.app.ui.theme.KinoBackground
import com.kino.app.ui.theme.KinoDimens
import com.kino.app.ui.theme.KinoGlass
import com.kino.app.ui.theme.KinoMotion
import com.kino.app.ui.theme.KinoScrim
import com.kino.app.ui.theme.KinoSurface
import com.kino.app.ui.theme.KinoSurfaceElevated
import com.kino.app.ui.theme.KinoTextPrimary
import com.kino.app.ui.theme.KinoTextSecondary
import kotlinx.coroutines.delay

private const val POSTER_ASPECT_RATIO = 2f / 3f

@Composable
fun FocusableMediaCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = KinoDimens.posterWidthTv,
    height: Dp = KinoDimens.posterHeightTv,
    fillWidth: Boolean = false,
    onFocusChanged: ((Boolean) -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val targetScale = when {
        isFocused -> 1.1f
        isPressed -> 1.04f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetScale,
        animationSpec = KinoMotion.focusSpring,
        label = "cardScale"
    )
    val alpha by animateFloatAsState(
        if (isFocused) 1f else 0.88f,
        animationSpec = tween(300),
        label = "cardAlpha"
    )

    androidx.compose.runtime.LaunchedEffect(isFocused) {
        onFocusChanged?.invoke(isFocused)
    }

    val cardCorner = KinoDimens.cardCorner // 12.dp
    val innerCorner = 8.dp

    val sizeModifier = if (fillWidth) {
        Modifier.fillMaxWidth().aspectRatio(POSTER_ASPECT_RATIO)
    } else {
        Modifier.width(width).height(height)
    }

    Box(
        modifier = modifier
            .then(sizeModifier)
            .scale(scale)
            .graphicsLayer { this.alpha = alpha }
            .shadow(
                elevation = if (isFocused) 20.dp else 4.dp,
                shape = RoundedCornerShape(cardCorner),
                ambientColor = if (isFocused) KinoAccent.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.2f),
                spotColor = if (isFocused) KinoAccent.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(cardCorner))
            .background(if (isFocused) KinoSurfaceElevated else KinoSurface)
            .border(
                width = 1.dp,
                color = if (isFocused) KinoAccent else Color.White.copy(alpha = 0.05f),
                shape = RoundedCornerShape(cardCorner)
            )
            .focusable(interactionSource = interactionSource)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(4.dp) // Double-bezel outer shell layout
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(innerCorner))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(innerCorner)
                )
        ) {
            AsyncImage(
                model = posterUrl(item.posterPath),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (isFocused) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.12f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.4f)
                                )
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun HeroCarousel(
    items: List<MediaItem>,
    onItemClick: (MediaItem) -> Unit,
    onPlay: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp? = null
) {
    if (items.isEmpty()) return
    val slides = remember(items) { items.take(7) }
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val carouselModifier = if (height != null) {
        modifier.fillMaxWidth().height(height)
    } else {
        modifier.fillMaxWidth()
    }

    // Auto-advance unless the user is actively swiping.
    LaunchedEffect(pagerState, slides.size) {
        while (slides.size > 1) {
            delay(6000)
            if (!pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % slides.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Box(modifier = carouselModifier) {
        HorizontalPager(
            state = pagerState,
            modifier = if (height != null) Modifier.fillMaxSize() else Modifier.fillMaxWidth()
        ) { page ->
            HeroSlide(
                item = slides[page],
                onClick = { onItemClick(slides[page]) },
                onPlay = { onPlay(slides[page]) },
                fillParent = height != null
            )
        }

        if (slides.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(slides.size) { index ->
                    val selected = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .size(if (selected) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) KinoAccent else KinoTextSecondary.copy(alpha = 0.5f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroSlide(
    item: MediaItem,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    fillParent: Boolean = false
) {
    val slideModifier = if (fillParent) {
        Modifier.fillMaxSize()
    } else {
        Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
    }

    Box(
        modifier = slideModifier
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = backdropUrl(item.backdropPath ?: item.posterPath),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            KinoBackground.copy(alpha = 0.5f),
                            KinoBackground
                        ),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = buildString {
                    item.releaseDate?.take(4)?.let { append(it) }
                    if (item.voteAverage > 0) {
                        if (isNotEmpty()) append(" · ")
                        append(String.format("%.1f", item.voteAverage))
                    }
                },
                style = MaterialTheme.typography.labelLarge,
                color = KinoTextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            HeroPlayButton(onClick = onPlay)
        }
    }
}

@Composable
private fun HeroPlayButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(KinoAccent)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = KinoBackground,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = stringResource(R.string.play),
            style = MaterialTheme.typography.labelLarge,
            color = KinoBackground
        )
    }
}

@Composable
fun ContentShelf(
    title: String,
    items: List<MediaItem>,
    onItemClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
    onItemFocus: ((MediaItem) -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(items, key = { _, item -> "${item.mediaType}-${item.id}" }) { _, item ->
                FocusableMediaCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    onFocusChanged = { focused ->
                        if (focused) onItemFocus?.invoke(item)
                    }
                )
            }
        }
    }
}

data class TopBarTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun GlassTopBar(
    tabs: List<TopBarTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(KinoGlass)
            .horizontalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Kino",
            style = MaterialTheme.typography.titleLarge,
            color = KinoAccent,
            modifier = Modifier.padding(end = 16.dp)
        )
        tabs.forEachIndexed { index, tab ->
            val selected = index == selectedIndex
            val backgroundColor by animateColorAsState(
                targetValue = if (selected) KinoAccent.copy(alpha = 0.2f) else Color.Transparent,
                animationSpec = tween(300),
                label = "topBarTabBg"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) KinoAccent else KinoTextSecondary,
                animationSpec = tween(300),
                label = "topBarTabContent"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) KinoTextPrimary else KinoTextSecondary,
                animationSpec = tween(300),
                label = "topBarTabText"
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(backgroundColor)
                    .clickable { onTabSelected(index) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                androidx.compose.material3.Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor
                )
            }
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = KinoAccent)
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(16.dp))
        ActionChip(text = "Retry", onClick = onRetry)
    }
}

@Composable
fun ActionChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(150),
        label = "chipScale"
    )

    val backgroundColor by animateColorAsState(
        targetValue = if (primary) KinoAccent else KinoGlass,
        animationSpec = tween(250),
        label = "chipBg"
    )

    val textColor by animateColorAsState(
        targetValue = if (primary) KinoBackground else KinoTextPrimary,
        animationSpec = tween(250),
        label = "chipText"
    )

    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = textColor,
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 10.dp)
    )
}

@Composable
fun RatingBadge(label: String, value: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(KinoScrim)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = KinoTextSecondary)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = KinoTextPrimary)
    }
}
