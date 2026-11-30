package com.findit.campus.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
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

private val Leaf = Color(0xFF8FD6B0)

private val LightColors = lightColorScheme(
    primary = Color(0xFF107957),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F4EA),
    onPrimaryContainer = Color(0xFF084F37),
    secondary = Color(0xFF148460),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAF6EF),
    onSecondaryContainer = Color(0xFF042E2C),
    tertiary = Color(0xFF5B6FD4),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDF0FF),
    onTertiaryContainer = Color(0xFF1C2348),
    background = Color(0xFFF8F7F2),
    onBackground = Color(0xFF172B43),
    surface = Color(0xFFF8F7F2),
    onSurface = Color(0xFF172B43),
    surfaceVariant = Color(0xFFECEEE8),
    onSurfaceVariant = Color(0xFF425266),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF1F2EC),
    surfaceContainerHigh = Color(0xFFE8EAE3),
    surfaceContainerHighest = Color(0xFFDFE2DA),
    outline = Color(0xFF6F7D8F),
    outlineVariant = Color(0xFFD7DCD6),
    inverseSurface = Color(0xFF153C3A),
    inverseOnSurface = Color(0xFFF4FAF7),
    inversePrimary = Color(0xFF94E0BB),
    error = Color(0xFFB42318),
    onError = Color.White,
    errorContainer = Color(0xFFFDECEA),
    onErrorContainer = Color(0xFF7A150F),
)

private val DarkColors = darkColorScheme(
    primary = Leaf,
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF0E4F36),
    onPrimaryContainer = Color(0xFFBFE8D2),
    secondary = Leaf,
    onSecondary = Color(0xFF003824),
    secondaryContainer = Color(0xFF163E36),
    onSecondaryContainer = Color(0xFFBFE8D2),
    tertiary = Color(0xFFB7C1FF),
    onTertiary = Color(0xFF242F69),
    tertiaryContainer = Color(0xFF313E7A),
    onTertiaryContainer = Color(0xFFE1E5FF),
    background = Color(0xFF121C29),
    onBackground = Color(0xFFEAF0F8),
    surface = Color(0xFF121C29),
    onSurface = Color(0xFFEAF0F8),
    surfaceVariant = Color(0xFF293545),
    onSurfaceVariant = Color(0xFFC5D0DE),
    surfaceContainerLowest = Color(0xFF0B1320),
    surfaceContainerLow = Color(0xFF1B2839),
    surfaceContainer = Color(0xFF223045),
    surfaceContainerHigh = Color(0xFF2A3950),
    surfaceContainerHighest = Color(0xFF31425A),
    outline = Color(0xFF9AABC0),
    outlineVariant = Color(0xFF3B4A5F),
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
    lost = Color(0xFF9B3D32),
    onLost = Color.White,
    lostContainer = Color(0xFFFDE8E4),
    found = Color(0xFF0F6F51),
    onFound = Color.White,
    foundContainer = Color(0xFFE7F5EE),
    reunion = Color(0xFF0F6F51),
    heroStart = Color(0xFF04382C),
    heroEnd = Color(0xFF0B1E3A),
    onHero = Color.White,
)

private val DarkExtra = FindItColors(
    lost = Color(0xFFFFB4A4),
    onLost = Color(0xFF5C1A0E),
    lostContainer = Color(0xFF6B2E22),
    found = Leaf,
    onFound = Color(0xFF003824),
    foundContainer = Color(0xFF163E36),
    reunion = Leaf,
    heroStart = Color(0xFF021C16),
    heroEnd = Color(0xFF071526),
    onHero = Color(0xFFF4FAF7),
)

private val LocalFindItColors = staticCompositionLocalOf { LightExtra }

private val FindItType = Typography(
    displayLarge = TextStyle(fontSize = 42.sp, lineHeight = 48.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp),
    displayMedium = TextStyle(fontSize = 36.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    displaySmall = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = .3.sp, fontWeight = FontWeight.SemiBold),
)

private val FindItShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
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
