package com.findit.campus.ui.theme

import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset

/** Short springs. Everything here settles, and snaps off when motion is reduced. */
object FindItMotion {
    const val Fast = 150
    const val Medium = 220
    const val Slow = 280
    const val Damping = Spring.DampingRatioNoBouncy
    const val Stiffness = Spring.StiffnessMedium
}

@Composable
fun reducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val resolver = context.contentResolver
        fun scale(key: String) = runCatching { Settings.Global.getFloat(resolver, key, 1f) }.getOrDefault(1f)
        scale(Settings.Global.ANIMATOR_DURATION_SCALE) == 0f ||
            scale(Settings.Global.TRANSITION_ANIMATION_SCALE) == 0f
    }
}

private fun stiffnessFor(duration: Int): Float = when {
    duration <= FindItMotion.Fast -> Spring.StiffnessMedium
    duration >= FindItMotion.Slow -> Spring.StiffnessMediumLow
    else -> FindItMotion.Stiffness
}

@Composable
fun findItTween(duration: Int = FindItMotion.Medium): FiniteAnimationSpec<Float> =
    if (reducedMotion()) snap() else spring(dampingRatio = FindItMotion.Damping, stiffness = stiffnessFor(duration))

@Composable
fun <T> findItSpec(duration: Int = FindItMotion.Medium): FiniteAnimationSpec<T> =
    if (reducedMotion()) snap() else spring(dampingRatio = FindItMotion.Damping, stiffness = stiffnessFor(duration))

@Composable
fun findItOffsetTween(duration: Int = FindItMotion.Medium): FiniteAnimationSpec<IntOffset> =
    if (reducedMotion()) snap() else spring(dampingRatio = FindItMotion.Damping, stiffness = stiffnessFor(duration))

@Composable
fun findItEnter(): EnterTransition {
    val fade = findItTween(FindItMotion.Medium)
    val slide = findItOffsetTween(FindItMotion.Slow)
    return if (reducedMotion()) fadeIn(fade) else fadeIn(fade) + slideInHorizontally(slide) { it / 16 }
}

@Composable
fun findItExit(): ExitTransition = fadeOut(findItTween(FindItMotion.Fast))

@Composable
fun findItPopEnter(): EnterTransition = fadeIn(findItTween(FindItMotion.Medium))

@Composable
fun findItPopExit(): ExitTransition {
    val fade = findItTween(FindItMotion.Fast)
    val slide = findItOffsetTween(FindItMotion.Medium)
    return if (reducedMotion()) fadeOut(fade) else fadeOut(fade) + slideOutHorizontally(slide) { it / 16 }
}
