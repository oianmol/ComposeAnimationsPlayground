package dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/** CSS `ease`, the default `animation-timing-function`. */
internal val CssEase: Easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

/** CSS `ease-in-out`. */
internal val CssEaseInOut: Easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

/** CSS `ease-in`. */
internal val CssEaseIn: Easing = CubicBezierEasing(0.42f, 0f, 1f, 1f)

/**
 * Linear progress of a CSS animation with `animation-fill-mode: forwards`: 0 before
 * [delayMs], 0..1 while it runs, then held at 1.
 */
internal fun cssLinearProgress(timeMs: Long, delayMs: Int, durationMs: Int): Float =
  ((timeMs - delayMs).toFloat() / durationMs).coerceIn(0f, 1f)

/** [cssLinearProgress] passed through [easing]. */
internal fun cssProgress(
  timeMs: Long,
  delayMs: Int,
  durationMs: Int,
  easing: Easing = CssEase,
): Float = easing.transform(cssLinearProgress(timeMs, delayMs, durationMs))
