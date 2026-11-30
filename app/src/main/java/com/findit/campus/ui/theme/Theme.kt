package com.findit.campus.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * Stone paper, ink text, one pine accent.
 * Pairs below are checked for WCAG AA (4.5:1 body, 3:1 large text and UI).
 */
private val Pine = Color(0xFF0E6848)
private val PineInk = Color(0xFF063526)
private val Mist = Color(0xFF8ED4B3)

private val LightColors = lightColorScheme(
    primary = Pine,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7F3E6),
    onPrimaryContainer = Color(0xFF073D2A),
    secondary = Color(0xFF3E4A43),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6EEE9),
    onSecondaryContainer = Color(0xFF1B2621),
    tertiary = Color(0xFF3A4664),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE3E7F2),
    onTertiaryContainer = Color(0xFF1B2438),
    background = Color(0xFFF5F4F1),
    onBackground = Color(0xFF1C1E1B),
    surface = Color(0xFFF5F4F1),
    onSurface = Color(0xFF1C1E1B),
    surfaceVariant = Color(0xFFE7E5DF),
    onSurfaceVariant = Color(0xFF5C584F),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFEEEDE8),
    surfaceContainerHigh = Color(0xFFE6E4DE),
    surfaceContainerHighest = Color(0xFFDDDBD4),
    outline = Color(0xFF6E6A62),
    outlineVariant = Color(0xFFE3E0D8),
    inverseSurface = Color(0xFF1C1E1B),
    inverseOnSurface = Color(0xFFF4F3EF),
    inversePrimary = Mist,
    error = Color(0xFFB42318),
    onError = Color.White,
    errorContainer = Color(0xFFFDECEA),
    onErrorContainer = Color(0xFF7A150F),
)

private val DarkColors = darkColorScheme(
    primary = Mist,
    onPrimary = PineInk,
    primaryContainer = Color(0xFF0F4A36),
    onPrimaryContainer = Color(0xFFC8F3E0),
    secondary = Color(0xFFB7C4BB),
    onSecondary = Color(0xFF22302A),
    secondaryContainer = Color(0xFF2A3832),
    onSecondaryContainer = Color(0xFFD5E6DC),
    tertiary = Color(0xFFC5D0EA),
    onTertiary = Color(0xFF243044),
    tertiaryContainer = Color(0xFF33415C),
    onTertiaryContainer = Color(0xFFE4EAF8),
    background = Color(0xFF101210),
    onBackground = Color(0xFFF3F2EC),
    surface = Color(0xFF101210),
    onSurface = Color(0xFFF3F2EC),
    surfaceVariant = Color(0xFF2A2D29),
    onSurfaceVariant = Color(0xFFC9C5BB),
    surfaceContainerLowest = Color(0xFF141614),
    surfaceContainerLow = Color(0xFF1C1E1B),
    surfaceContainer = Color(0xFF242623),
    surfaceContainerHigh = Color(0xFF2C2F2B),
    surfaceContainerHighest = Color(0xFF363934),
    outline = Color(0xFF948F86),
    outlineVariant = Color(0xFF343833),
    inverseSurface = Color(0xFFEDECE6),
    inverseOnSurface = Color(0xFF1C1E1B),
    inversePrimary = Pine,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFFFDAD6),
)

@Immutable
data class FindItColors(
    val lost: Color,
    val onLost: Color,
    val lostContainer: Color,
    val found: Color,
    val onFound: Color,
    val foundContainer: Color,
    val reunion: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val onHero: Color,
)

private val LightExtra = FindItColors(
    lost = Color(0xFF8E3D2F),
    onLost = Color.White,
    lostContainer = Color(0xFFF8E7E3),
    found = Pine,
    onFound = Color.White,
    foundContainer = Color(0xFFD7F3E6),
    reunion = Pine,
    heroStart = Color(0xFF1C1E1B),
    heroEnd = Color(0xFF1C1E1B),
    onHero = Color(0xFFF4F3EF),
)

private val DarkExtra = FindItColors(
    lost = Color(0xFFFFB4A8),
    onLost = Color(0xFF5C1A10),
    lostContainer = Color(0xFF5E2A22),
    found = Mist,
    onFound = PineInk,
    foundContainer = Color(0xFF0F4A36),
    reunion = Mist,
    heroStart = Color(0xFF101210),
    heroEnd = Color(0xFF101210),
    onHero = Color(0xFFF3F2EC),
)

private val LocalFindItColors = staticCompositionLocalOf { LightExtra }

private val FindItType = Typography(
    displayLarge = TextStyle(fontSize = 40.sp, lineHeight = 46.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.8).sp),
    displayMedium = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.6).sp),
    displaySmall = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.4).sp),
    headlineLarge = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp),
)

private val FindItShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

object FindItPalette {
    val colors: FindItColors
        @Composable get() = LocalFindItColors.current
}

@Composable
fun FindItTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    CompositionLocalProvider(LocalFindItColors provides if (darkTheme) DarkExtra else LightExtra) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = FindItType,
            shapes = FindItShapes,
            content = content,
        )
    }
}
