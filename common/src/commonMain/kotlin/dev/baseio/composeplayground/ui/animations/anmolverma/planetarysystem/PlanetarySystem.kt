package dev.baseio.composeplayground.ui.animations.anmolverma.planetarysystem

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.baseio.common.LocalWindow
import dev.baseio.composeplayground.contributors.AnmolVerma
import dev.baseio.composeplayground.ui.animations.anmolverma.pulltorefresh.NightSky

/**
 * A stylised solar system: a sun with nine planets on circular orbits (some clockwise, some
 * counter-clockwise), each with a tiny moon circling it, over a rotating, twinkling star field.
 *
 * Techniques:
 * - A plain-Kotlin simulation ([SolarSystem] / [Planet] / [Moon]) advanced once per frame and
 *   rendered with a single [Canvas] using `drawCircle` (orbits as strokes, bodies as fills).
 * - [rememberInfiniteTransition] used purely as a frame clock: its value is read inside the
 *   draw lambda, which invalidates the draw phase every frame without recomposing.
 * - [NightSky] particle background (see the pull-to-refresh package).
 */
@Composable
fun PlanetarySystem(modifier: Modifier = Modifier) {

  val height = with(LocalDensity.current) {
    LocalWindow.current.screenHeightDp.toPx()
  }

  val centerOffset = with(LocalDensity.current) {
    Offset(
      LocalWindow.current.screenWidthDp.div(2).toPx(),
      LocalWindow.current.screenHeightDp.div(2).toPx()
    )
  }

  // The animated value itself is irrelevant; it only exists to tick once per frame.
  val infiniteTransition = rememberInfiniteTransition()
  val frameTick by infiniteTransition.animateFloat(
    initialValue = 20f,
    targetValue = 45f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1000, easing = FastOutLinearInEasing),
    )
  )

  // Keyed on the centre so planets and orbit rings stay aligned if the window is resized.
  val solarSystem = remember(centerOffset) {
    SolarSystem(centerOffset)
  }

  Surface(
    modifier
      .background(Color.Black)
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {

      Box {
        NightSky(height, particleCount = 2500)
        Canvas(modifier = Modifier
          .fillMaxSize(), onDraw = {
          // Reading the frame clock here makes the canvas redraw on every animation frame.
          frameTick
          solarSystem.planets.forEach {
            // Positions advance per drawn frame (not per elapsed time).
            it.update()
            // axis
            drawCircle(
              color = Color.Gray,
              center = centerOffset,
              radius = it.orbitRadius,
              style = Stroke(width = 2f)
            )

            //planet
            drawCircle(
              color = it.planetColor,
              center = Offset(it.x, it.y),
              radius = it.radius,
            )

            //moon
            drawCircle(
              color = Color.Gray,
              center = Offset(it.moon.x, it.moon.y),
              radius = 2f
            )
          }
        })
        CreatorBlock()
      }
    }
  }
}

@Composable
private fun BoxScope.CreatorBlock() {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .align(Alignment.BottomCenter)
      .height(200.dp)
      .background(Color.Transparent)
  ) {
    AnmolVerma(Modifier.align(Alignment.Center))
  }
}
