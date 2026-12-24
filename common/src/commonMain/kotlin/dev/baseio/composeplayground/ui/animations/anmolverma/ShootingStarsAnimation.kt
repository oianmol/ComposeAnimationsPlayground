package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import dev.baseio.common.LocalWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/** Duration (ms) of one shooting-star pass, excluding the star's random start delay. */
private const val ShootingDurationMillis = 3000

/** Number of shooting stars on screen. */
private const val StarCount = 5

/** Max random start delay (ms) per star, so the stars don't all fire together. */
private const val MaxStarDelayMillis = 9999

/** Seeded so the star field is laid out the same way on every run. */
private val random = Random(500)

/**
 * Shooting stars streaking diagonally across a radial-gradient night sky.
 *
 * Each star is a small composable tree (a gradient tail plus a 4-point sparkle made of two
 * crossed bars) rotated 45 degrees. Its own [rememberInfiniteTransition] runs three
 * `keyframes` animations in lockstep: travel distance, tail length (grows then shrinks)
 * and sparkle size (peaks halfway). A random per-star `delayMillis` staggers them.
 *
 * Techniques: rememberInfiniteTransition + keyframes with easing per keyframe,
 * `Modifier.blur` for glow, `graphicsLayer` translation/rotation, `Brush.radialGradient`.
 */
@Composable
fun ShootingStarsAnimation() {

  val widthPixels = LocalDensity.current.run {
    LocalWindow.current.screenWidthDp.toPx()
  }
  val heightPixels = LocalDensity.current.run {
    LocalWindow.current.screenHeightDp.toPx()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
  ) {
    Night(widthPixels.div(1.5f), heightPixels)
    ShootingStarsBox(widthPixels, heightPixels)
  }
}

@Composable
private fun ShootingStarsBox(widthPixels: Float, heightPixels: Float) {
  // Regenerated only when the window size changes.
  val stars = remember(widthPixels, heightPixels) {
    generateStars(
      count = StarCount,
      width = widthPixels / 2,
      height = heightPixels / 2
    )
  }

  stars.forEach { star ->
    StarTailComposable(star)
  }
}

@Composable
private fun StarTailComposable(star: Star) {
  // initialValue/targetValue are ignored by keyframes specs; the keyframes define the curve.
  val infinite = rememberInfiniteTransition()
  val shooting by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 300f,
    animationSpec = InfiniteRepeatableSpec(animation = keyframes {
      durationMillis = ShootingDurationMillis
      delayMillis = star.animDelay
      0f at 0 with FastOutLinearInEasing
      300f at ShootingDurationMillis with FastOutLinearInEasing
    }, repeatMode = RepeatMode.Restart)
  )

  // Tail grows quickly to 100dp in the first 900ms, then shrinks back as the star fades.
  val tailWidth by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 0f,
    animationSpec = InfiniteRepeatableSpec(animation = keyframes {
      durationMillis = ShootingDurationMillis
      delayMillis = star.animDelay
      0f at 0 with FastOutLinearInEasing
      100f at 900 with FastOutLinearInEasing
      0f at ShootingDurationMillis with FastOutLinearInEasing
    }, repeatMode = RepeatMode.Restart)
  )
  // Sparkle at the head peaks halfway through the pass.
  val shining by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 0f,
    animationSpec = InfiniteRepeatableSpec(animation = keyframes {
      durationMillis = ShootingDurationMillis
      delayMillis = star.animDelay
      0f at 0 with FastOutLinearInEasing
      30f at ShootingDurationMillis.div(2) with FastOutLinearInEasing
      0f at ShootingDurationMillis with FastOutLinearInEasing
    }, repeatMode = RepeatMode.Restart)
  )

  StarTrail(tailWidth, shining, shooting, star)
}

@Composable
private fun StarTrail(
  tailWidth: Float,
  shining: Float,
  shooting: Float,
  star: Star,
) {
  // Rotate the whole star 45deg, then translate along its own (rotated) x-axis so it
  // travels diagonally.
  Row(
    Modifier
      .offset { IntOffset(star.left.toInt(), star.top.toInt()) }
      .rotate(45f).graphicsLayer(translationX = shooting),
  ) {
    // the trail
    Box(
      modifier = Modifier
        .height(2.dp)
        .width(tailWidth.dp)
        .background(
          Brush.linearGradient(
            colors = listOf(
              Color(0xff0000FF),
              Color(0xff5F91FF),
            )
          )
        ).blur(12.dp)
    )

    // the sparkle at the head: two bars crossed at +/-45deg
    Box {
      Box(
        Modifier
          .height(2.dp)
          .width(shining.dp)
          .graphicsLayer(
            rotationZ = 45f
          )
          .background(
            Brush.linearGradient(
              colors = listOf(
                Color(0xff0000FF),
                Color(0xff5F91FF),
                Color(0xff0000FF),
              )
            )
          ).blur(12.dp)
      )

      Box(
        Modifier
          .height(2.dp)
          .width(shining.dp)
          .graphicsLayer(
            rotationZ = -45f
          )
          .background(
            Brush.linearGradient(
              colors = listOf(
                Color(0xff0000FF),
                Color(0xff5F91FF),
                Color(0xff0000FF),
              )
            )
          ).blur(12.dp)
      )
    }
  }
}

/**
 * Scatters [count] stars around ([width], [height]) px: x within 400px to the left of
 * [width], y within +/-200px of [height], each with a random start delay.
 */
private fun generateStars(width: Float, height: Float, count: Int): List<Star> {
  val stars = mutableListOf<Star>().apply {
    repeat(count) {
      val animDelay = random.nextInt(0, MaxStarDelayMillis)
      val top = height - (random.nextDouble(0.0, 400.0).toFloat() - 200f)
      val left = width - (random.nextDouble(0.0, 400.0).toFloat())
      add(Star(top = top, left = left, animDelay = animDelay))
    }
  }
  return stars
}

private data class Star(val top: Float, val left: Float, val animDelay: Int)

/** Dark night-sky background: a radial gradient centred at ([xPixels], [yPixels]). */
@Composable
private fun Night(xPixels: Float, yPixels: Float) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.radialGradient(
          colorStops = arrayOf(
            Pair(0f, Color(0xff1b2735)),
            Pair(1f, Color(0xff090a0f))
          ), center = Offset(xPixels, yPixels), radius = xPixels.times(0.8f)
        )
      )
  )
}
