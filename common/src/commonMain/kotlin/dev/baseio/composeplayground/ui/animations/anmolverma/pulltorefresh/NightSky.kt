package dev.baseio.composeplayground.ui.animations.anmolverma.pulltorefresh

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.baseio.common.LocalWindow
import dev.baseio.composeplayground.ui.animations.anmolverma.pulltorefresh.particlesystem.StarParticleSystem
import kotlinx.coroutines.delay

/** How often every star's size and brightness is re-randomised, in ms. */
private const val TWINKLE_INTERVAL_MS = 50L

/**
 * 200dp tall sky header used by the pull-to-refresh demo: a twinkling [NightSky] in dark theme
 * or a flat blue [DaySky] in light theme, with [content] drawn on top.
 */
@Composable
fun Sky(content: @Composable (BoxScope) -> Unit) {
  val height = with(LocalDensity.current) {
    200.dp.toPx()
  }
  Box(
    Modifier
      .fillMaxWidth()
      .height(200.dp)
  ) {
    Box {
      if (isSystemInDarkTheme()) {
        NightSky(height)
      } else {
        DaySky()
      }
      content(this)
    }
  }
}

/** Plain light-blue sky background. */
@Composable
fun DaySky() {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xff1fb4ff))
  )
}

/**
 * A black sky full of randomly placed stars that twinkle (random size and alpha) while the whole
 * field slowly rotates, one turn every 80 seconds.
 *
 * Techniques: a tiny particle system ([StarParticleSystem]) drawn with `drawCircle` in a
 * [Canvas]; a [LaunchedEffect] loop re-randomises the stars and bumps a state counter that is
 * read in the draw lambda to trigger a redraw; [rememberInfiniteTransition] drives the slow
 * rotation, and the layer is scaled 2x so the rotating square never shows its corners.
 *
 * @param heightPx height of the area to scatter stars over, in px.
 * @param particleCount number of stars.
 */
@Composable
fun NightSky(heightPx: Float, particleCount: Int = 1000) {
  val width = with(LocalDensity.current) {
    LocalWindow.current.screenWidthDp.toPx()
  }

  val nightParticles = remember {
    StarParticleSystem(width, heightPx, particleCount)
  }

  val infiniteTransition = rememberInfiniteTransition()
  val angle by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(80000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    )
  )

  // Particles are plain mutable objects, so this counter is what tells the Canvas to redraw.
  var twinkleTick by remember { mutableStateOf(0) }
  // A single, lifecycle-bound loop (previously a new coroutine was launched from every draw call,
  // which piled up thousands of concurrent updaters).
  LaunchedEffect(nightParticles) {
    while (true) {
      nightParticles.update()
      twinkleTick++
      delay(TWINKLE_INTERVAL_MS)
    }
  }

  Box(
    modifier = Modifier
      .scale(2f)
      .rotate(angle)
      .fillMaxSize()
      .background(Color.Black)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      twinkleTick
      nightParticles.particles.forEach {
        drawCircle(Color.White, it.scale, it.pos, it.alpha)
      }
    }
  }
}
