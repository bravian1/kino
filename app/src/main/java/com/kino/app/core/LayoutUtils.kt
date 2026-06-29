package com.kino.app.core

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class LayoutProfile {
    Phone,
    Wide,
    Tv
}

fun Context.resolveLayoutProfile(screenWidthDp: Int, screenHeightDp: Int): LayoutProfile {
    if (isTvDevice()) return LayoutProfile.Tv
    val isLandscape = screenWidthDp > screenHeightDp
    return when {
        screenWidthDp >= 840 -> LayoutProfile.Wide
        isLandscape && screenWidthDp >= 600 -> LayoutProfile.Wide
        else -> LayoutProfile.Phone
    }
}

@Composable
fun rememberLayoutProfile(): LayoutProfile {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(configuration.screenWidthDp, configuration.screenHeightDp) {
        context.resolveLayoutProfile(
            screenWidthDp = configuration.screenWidthDp,
            screenHeightDp = configuration.screenHeightDp
        )
    }
}

@Composable
fun rememberUseCinematicDetail(): Boolean {
    val profile = rememberLayoutProfile()
    return profile == LayoutProfile.Tv || profile == LayoutProfile.Wide
}

@Immutable
data class LayoutMetrics(
    val profile: LayoutProfile,
    val screenWidthDp: Int,
    val screenHeightDp: Int
)

@Composable
fun rememberLayoutMetrics(): LayoutMetrics {
    val configuration = LocalConfiguration.current
    val profile = rememberLayoutProfile()
    return remember(profile, configuration.screenWidthDp, configuration.screenHeightDp) {
        LayoutMetrics(
            profile = profile,
            screenWidthDp = configuration.screenWidthDp,
            screenHeightDp = configuration.screenHeightDp
        )
    }
}

fun LayoutMetrics.episodePanelWidth(): Dp = when (profile) {
    LayoutProfile.Tv -> 400.dp
    LayoutProfile.Wide -> 360.dp
    LayoutProfile.Phone -> 0.dp
}
