package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.baseio.common.PainterRes
import dev.baseio.composeplayground.contributors.AnmolVerma

/**
 * A ringing notification bell: the bell sways from its top hinge while the clapper swings
 * with a smaller, out-of-phase motion, giving a "ding-ding" feel.
 *
 * Techniques:
 * - [animateFloatAsState] driven by [keyframes] specs (one per moving part) so a single state
 *   flip plays a full hand-tuned sway sequence.
 * - [graphicsLayer] rotation with a custom [TransformOrigin] (top-center) so the bell pivots
 *   from its hanger instead of its center.
 *
 * Plays once on first composition; tap the bell or "Repeat Animation!" to ring it again.
 *
 * Inspired by https://twitter.com/ritikaagrawal08/status/1500391227946336260?s=21
 */
@Composable
fun BellAnimation(modifier: Modifier = Modifier) {
  Surface(modifier.background(MaterialTheme.colors.background)) {

    var bellState by remember {
      mutableStateOf(NotificationBellDefinition.NotificationBellState.BellIdle)
    }

    // Each toggle changes the target value, which replays the keyframes towards the new target.
    fun toggleBell() {
      bellState = if (isBellMoveMode(bellState)) {
        NotificationBellDefinition.NotificationBellState.BellIdle
      } else {
        NotificationBellDefinition.NotificationBellState.BellMove
      }
    }

    val swayAnim by animateFloatAsState(
      targetValue = if (isBellMoveMode(bellState)) 1f else 0f,
      animationSpec = NotificationBellDefinition.swayAnimation
    )

    val swayAnimReverse by animateFloatAsState(
      targetValue = if (isBellMoveMode(bellState)) 1f else 0f,
      animationSpec = NotificationBellDefinition.swayReverse
    )

    // Ring once when the screen first appears.
    LaunchedEffect(Unit) {
      toggleBell()
    }

    val containerHeight = 120.dp
    val bellIconSize = 100.dp

    // The clapper column is a transparent spacer (90%) followed by the red clapper (10%), so the
    // whole column rotates around the container center while the clapper sits at the bell's rim.
    val clapperHeight = containerHeight.times(0.9f)
    val bellHeight = containerHeight.times(0.1f)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Button(onClick = { toggleBell() }) {
        Text(text = "Repeat Animation!")
      }

      Box(
        Modifier
          .size(containerHeight)
          .align(Alignment.CenterHorizontally)
          .clickable { toggleBell() }
      ) {
        BellIcon(swayAnim, bellIconSize, Modifier.align(Alignment.Center))
        Clapper(swayAnimReverse, clapperHeight, bellHeight, swayAnim, Modifier.align(Alignment.Center))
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

@Composable
private fun BellIcon(swayAnim: Float, size: Dp, modifier: Modifier) {
  Icon(
    painter = PainterRes.ic_notification_bell(),
    contentDescription = null,
    tint = if (isSystemInDarkTheme()) Color.White else Color(0xff0b0b31),
    modifier = modifier
      .size(size)
      .graphicsLayer(
        // Pivot from the top-center, where a real bell hangs.
        transformOrigin = TransformOrigin(0.5f, 0f),
        rotationZ = swayAnim
      )
  )
}

@Composable
private fun Clapper(
  swayAnimReverse: Float,
  clapperHeight: Dp,
  bellHeight: Dp,
  swayAnim: Float,
  modifier: Modifier
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier.graphicsLayer(rotationZ = swayAnimReverse)
  ) {
    Box(
      Modifier
        .width(16.dp)
        .height(clapperHeight)
        .background(Color.Transparent)
    )
    Box(
      Modifier
        .width(24.dp)
        .height(bellHeight)
        .graphicsLayer(rotationZ = swayAnim)
        .background(
          Color.Red, RoundedCornerShape(
            topStart = 0.dp,
            topEnd = 0.dp,
            bottomStart = 15.dp,
            bottomEnd = 15.dp
          )
        )
    )
  }
}

private fun isBellMoveMode(state: NotificationBellDefinition.NotificationBellState) =
  state == NotificationBellDefinition.NotificationBellState.BellMove

private object NotificationBellDefinition {

  enum class NotificationBellState {
    BellMove, BellIdle
  }

  /** Bell body: large damped swing (degrees) that settles at rest. */
  val swayAnimation = keyframes<Float> {
    durationMillis = 1000
    -10f at 0 with LinearEasing
    10f at 250 with LinearEasing
    -10f at 500 with LinearEasing
    5f at 750 with LinearEasing
    0f at 1000 with LinearEasing
  }

  /** Clapper: smaller swing, opposite in phase to the bell body. */
  val swayReverse = keyframes<Float> {
    durationMillis = 1000
    5f at 0 with LinearEasing
    -5f at 250 with LinearEasing
    5f at 500 with LinearEasing
    -5f at 750 with LinearEasing
    0f at 1000 with LinearEasing
  }
}
