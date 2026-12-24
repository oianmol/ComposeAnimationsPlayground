package dev.baseio.composeplayground.ui.animations

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dev.baseio.composeplayground.contributors.AnmolVerma
import dev.baseio.composeplayground.ui.theme.Typography

private val GlowYellow = Color(0xfff9d71c)

/** Ring stroke width, in px. */
private const val RING_STROKE_WIDTH = 5f

/**
 * A "Loading..." label with a soft text-shadow glow, surrounded by a grey track ring and a
 * quarter-circle yellow arc that spins around it.
 *
 * Techniques: [rememberInfiniteTransition] drives a linear 0..360 degree angle that is fed to
 * [drawArc]'s `startAngle` inside a [Canvas]. The angle is read only inside the draw lambda, so
 * each frame just redraws and never recomposes. The glow is a [Shadow] on the text style.
 */
@Composable
fun GlowingRingLoader(modifier: Modifier = Modifier) {
  Surface(
    modifier
      .background(MaterialTheme.colors.background)
  ) {

    val infiniteTransition = rememberInfiniteTransition()
    val angle by infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(
        animation = tween(2000, easing = LinearEasing),
        repeatMode = RepeatMode.Restart
      )
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

      Spacer(modifier = Modifier.height(28.dp))

      Box(
        Modifier
          .size(400.dp)
          .padding(24.dp)
      ) {
        Text(
          text = "Loading...",
          style = Typography.h6.copy(
            GlowYellow, shadow = Shadow(
              color = GlowYellow,
              offset = Offset(1f, 1f),
              blurRadius = 5f
            )
          ),
          modifier = Modifier
            .align(Alignment.Center)
        )

        // Static grey track.
        Canvas(modifier = Modifier
          .align(Alignment.Center)
          .size(150.dp), onDraw = {
          drawCircle(color = Color.DarkGray, style = Stroke(width = RING_STROKE_WIDTH))
        })

        // Spinning quarter-circle arc on top of the track.
        Canvas(modifier = Modifier
          .align(Alignment.Center)
          .size(150.dp), onDraw = {
          drawArc(
            color = GlowYellow,
            style = Stroke(
              width = RING_STROKE_WIDTH,
              cap = StrokeCap.Round,
              join = StrokeJoin.Round,
            ),
            startAngle = angle,
            sweepAngle = 90f,
            useCenter = false
          )
        })
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(200.dp)
          .background(MaterialTheme.colors.background)
      ) {
        AnmolVerma(Modifier.align(Alignment.Center))
      }
    }
  }
}
