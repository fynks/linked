package com.fynks.linked.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/** Shared spacing and shape tokens keep every screen on the same grid. */
object LinkedDesign {
    val space4: Dp = 4.dp
    val space8: Dp = 8.dp
    val space12: Dp = 12.dp
    val space16: Dp = 16.dp
    val space20: Dp = 20.dp
    val space24: Dp = 24.dp
    val screenPadding: Dp = 20.dp
    val cardPadding: Dp = 16.dp
    val topBarHeight: Dp = 64.dp
    val actionDividerInset: Dp = 56.dp
    val emptyStateTop: Dp = 48.dp
    val cardShape = RoundedCornerShape(12.dp)
    val controlShape = RoundedCornerShape(10.dp)
}

private val Paper = Color(0xFFFAFAF7)
private val Ink = Color(0xFF1D1D1B)
private val Surface = Color(0xFFFFFFFF)
private val SurfaceVariant = Color(0xFFF0F0EB)
private val Secondary = Color(0xFF686861)
private val Outline = Color(0xFFE1E1DA)
private val Error = Color(0xFFB3261E)

// Brand colors match the refined launcher, splash, and toolbar badge.
private val BrandNavy = Color(0xFF123B63)
private val BrandAmber = Color(0xFFF2B544)
private val BrandAmberDark = Color(0xFF9A5B00)
private val BrandNavyContainer = Color(0xFFE8EEF6)
private val BrandAmberContainer = Color(0xFFFFF0D2)

private val DarkPaper = Color(0xFF121212)
private val DarkInk = Color(0xFFF0F0EA)
private val DarkSurface = Color(0xFF1C1C1A)
private val DarkSurfaceVariant = Color(0xFF292926)
private val DarkSecondary = Color(0xFFA6A69E)
private val DarkOutline = Color(0xFF393934)
private val DarkError = Color(0xFFE57373)

private val LinkedTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)

private val LinkedShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

private val LightColors = lightColorScheme(
    primary = BrandNavy,
    onPrimary = Paper,
    primaryContainer = BrandNavyContainer,
    onPrimaryContainer = BrandNavy,
    secondary = BrandAmberDark,
    onSecondary = Color.White,
    secondaryContainer = BrandAmberContainer,
    onSecondaryContainer = Color(0xFF3D2A00),
    background = Paper,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = Secondary,
    surfaceTint = Color.Transparent,
    outline = Outline,
    outlineVariant = Outline,
    error = Error,
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColors = darkColorScheme(
    primary = BrandAmber,
    onPrimary = DarkPaper,
    primaryContainer = Color(0xFF3B2B0D),
    onPrimaryContainer = BrandAmber,
    secondary = BrandAmber,
    onSecondary = DarkPaper,
    secondaryContainer = Color(0xFF3B2B0D),
    onSecondaryContainer = BrandAmber,
    background = DarkPaper,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkSecondary,
    surfaceTint = Color.Transparent,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = DarkError,
    onError = DarkPaper,
    errorContainer = Color(0xFF5F1712),
    onErrorContainer = Color(0xFFF9DEDC)
)

@Composable
fun LinkedTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = LinkedTypography,
        shapes = LinkedShapes
    ) {
        val view = LocalView.current
        if (!view.isInEditMode) {
            SideEffect {
                val window = (view.context as? Activity)?.window ?: return@SideEffect
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
        }
        content()
    }
}
