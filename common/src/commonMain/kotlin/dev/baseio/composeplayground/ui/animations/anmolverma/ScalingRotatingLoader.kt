package dev.baseio.composeplayground.ui.animations

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.baseio.common.LocalWindow
import dev.baseio.composeplayground.contributors.AnmolVerma
import kotlinx.coroutines.delay

/** How long the loader waits before flipping the spring target, in ms. */
private const val SPRING_FLIP_INTERVAL_MS = 2000L

/**
 * A white dot inside two counter-placed 288 degree arcs (white and blue). The whole group
 * breathes in and out while the arcs whip round three full turns with a very bouncy spring,
 * on a radial blue-to-black background.
 *
 * Techniques:
 * - [rememberInfiniteTransition] with [RepeatMode.Reverse] for the continuous scale "breathing".
 * - [animateFloatAsState] with a low-stiffness, low-damping [spring] for the overshooting spin.
 *   `infiniteRepeatable` does not accept spring specs, so a [LaunchedEffect] loop flips the
 *   target between 0 and 1080 degrees every 2 seconds to keep it going.
 * - [Canvas] + [drawArc] for the arcs and [Brush.radialGradient] for the background.
 */
@Composable
fun ScalingRotatingLoader(modifier: Modifier = Modifier) {
  var rotateOuter by remember {
    mutableStateOf(false)
  }

  val angle by animateFloatAsState(
    targetValue = if (rotateOuter) 360 * 3f else 0f,
    animationSpec = spring(
      visibilityThreshold = 0.3f,
      dampingRatio = 0.1f,
      stiffness = 0.87f
    )
  )
  val infiniteTransition = rememberInfiniteTransition()
  val scaleBox by infiniteTransition.animateFloat(
    initialValue = 0.3f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(2000),
      repeatMode = RepeatMode.Reverse
    )
  )

  val centerOffset = with(LocalDensity.current) {
    Offset(
      LocalWindow.current.screenWidthDp.div(2).toPx(),
      LocalWindow.current.screenHeightDp.div(2).toPx()
    )
  }

  LaunchedEffect(Unit) {
    // Compose has no repeating spring spec yet (upstream TODO: "Consider supporting repeating
    // spring specs"), so re-trigger the spring by toggling its target on a timer.
    rotateOuter = !rotateOuter
    while (true) {
      delay(SPRING_FLIP_INTERVAL_MS)
      rotateOuter = !rotateOuter
    }
  }

  Box(modifier) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .scale(1.2f)
        .background(
          brush = Brush.radialGradient(
            listOf(Color.Black, Color.Blue),
            center = centerOffset, radius = 500f, tileMode = TileMode.Clamp
          )
        )
    ) {
      Box(
        Modifier
          .scale(scaleBox)
          .align(Alignment.Center)
      ) {
        // center circle
        Box(
          Modifier
            .align(Alignment.Center)
            .size(50.dp)
            .background(Color.White, shape = CircleShape)
        )
        // Two identical arcs, the blue one pre-rotated by 180 degrees so their gaps sit opposite.
        SpinningArc(color = Color.White, rotation = angle, initialRotation = 0f)
        SpinningArc(color = Color.Blue, rotation = angle, initialRotation = 180f)
      }
    }
    Box(modifier = Modifier.align(Alignment.BottomCenter)) {
      AnmolVerma()
    }
  }
}

@Composable
private fun SpinningArc(color: Color, rotation: Float, initialRotation: Float) {
  Box(Modifier.rotate(rotation)) {
    Canvas(modifier = Modifier
      .rotate(initialRotation)
      .align(Alignment.Center)
      .size(100.dp), onDraw = {
      drawArc(
        color = color,
        style = Stroke(
          width = 3f,
          cap = StrokeCap.Round,
          join = StrokeJoin.Round,
        ),
        startAngle = 180f,
        sweepAngle = 288f,
        useCenter = false
      )
    })
  }
}
