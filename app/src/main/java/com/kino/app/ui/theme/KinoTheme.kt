@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.kino.app.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val KinoBackground = Color(0xFF0A0A0C)
val KinoSurface = Color(0xFF141418)
val KinoSurfaceElevated = Color(0xFF1C1C22)
val KinoAccent = Color(0xFF0A84FF)
val KinoTextPrimary = Color(0xFFF5F5F7)
val KinoTextSecondary = Color(0xFF98989D)
val KinoGlass = Color(0x66141418)
val KinoScrim = Color(0xCC000000)

object KinoDimens {
    val posterWidthPhone = 120.dp
    val posterHeightPhone = 180.dp
    val posterWidthTv = 160.dp
    val posterHeightTv = 240.dp
    val shelfSpacing = 28.dp
    val cardCorner = 12.dp
    val cardCornerExpressive = 20.dp
    val heroHeightPhone = 320.dp
    val heroHeightTv = 480.dp
    val topBarHeight = 56.dp
}

object KinoMotion {
    val focusSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
}

val KinoTypography = androidx.compose.material3.Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        letterSpacing = (-0.5).sp,
        color = KinoTextPrimary
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        letterSpacing = (-0.25).sp,
        color = KinoTextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        color = KinoTextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        color = KinoTextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = KinoTextPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = KinoTextSecondary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = KinoTextSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 0.5.sp,
        color = KinoTextPrimary
    )
)

private val KinoColorScheme = darkColorScheme(
    background = KinoBackground,
    surface = KinoSurface,
    surfaceContainer = KinoSurfaceElevated,
    primary = KinoAccent,
    onPrimary = KinoBackground,
    onBackground = KinoTextPrimary,
    onSurface = KinoTextPrimary,
    onSurfaceVariant = KinoTextSecondary
)

private val KinoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(KinoDimens.cardCorner),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val KinoExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(KinoDimens.cardCornerExpressive),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
    largeIncreased = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp)
)

@Composable
fun KinoAppTheme(
    isTv: Boolean,
    content: @Composable () -> Unit
) {
    if (isTv) {
        MaterialTheme(
            colorScheme = KinoColorScheme,
            typography = KinoTypography,
            shapes = KinoShapes,
            content = content
        )
    } else {
        MaterialExpressiveTheme(
            colorScheme = KinoColorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = KinoTypography,
            shapes = KinoExpressiveShapes,
            content = content
        )
    }
}
