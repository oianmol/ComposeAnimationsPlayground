package dev.baseio.composeplayground.ui.animations

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.baseio.common.PainterRes
import dev.baseio.composeplayground.contributors.AnmolVerma
import dev.baseio.composeplayground.ui.animations.anmolverma.pulltorefresh.green
import dev.baseio.composeplayground.ui.animations.anmolverma.pulltorefresh.yellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A "like" button micro-interaction: tapping the thumb squashes and tilts it, then it springs
 * back while turning green, a ring expands and fades, and eight orbs burst outward radially.
 *
 * Techniques:
 * - Several [Animatable]s choreographed from coroutines ([launch] + [delay]) to sequence and
 *   overlap the squash, ring, color change and burst phases.
 * - Radial particle layout by rotating each orb's [Canvas] (45 degrees apart) and offsetting it
 *   along its rotated Y axis.
 *
 * Tap the thumb to play; "Reset Animation!" snaps everything back to the initial state.
 */
@Composable
fun LikeAnimation(modifier: Modifier = Modifier) {

  val ringScale = remember {
    Animatable(0f)
  }
  val ringOpacity = remember {
    Animatable(1f)
  }
  val imageScale = remember {
    Animatable(1f)
  }

  val imageRotation = remember {
    Animatable(0f)
  }

  val orbOffset = remember {
    Animatable(0f)
  }

  val orbScale = remember {
    Animatable(0f)
  }

  var thumbColor by remember {
    mutableStateOf(Color.Gray)
  }

  val coroutineScope = rememberCoroutineScope()

  Surface(
    modifier
      .background(MaterialTheme.colors.onBackground)
  ) {

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Button(onClick = {
        coroutineScope.launch {
          ringScale.snapTo(0f)
          ringOpacity.snapTo(1f)
          imageScale.snapTo(1f)
          imageRotation.snapTo(0f)
          orbOffset.snapTo(0f)
          orbScale.snapTo(0f)
          thumbColor = Color.Gray
        }
      }) {
        Text(text = "Reset Animation!")
      }
      Spacer(modifier = Modifier.height(28.dp))
      Column(
        Modifier
          .clickable {
            // Phase 1 (0-300ms): reset ring/orbs and squash + tilt the thumb.
            coroutineScope.launch {
              orbOffset.animateTo(0f)
              ringOpacity.animateTo(1f)
              ringScale.animateTo(0f)
              imageScale.animateTo(0.6f, tween(300, easing = LinearEasing))
              imageRotation.animateTo(-30f, tween(300, easing = LinearEasing))
            }

            // Phase 2 (from 300ms): burst the orbs outwards, turn green and spring the thumb back
            // while the ring expands and fades out.
            coroutineScope.launch {
              delay(ORB_BURST_DELAY_MS)
              coroutineScope.launch {
                orbOffset.animateTo(orbOffset.value.minus(ORB_BURST_DISTANCE_PX), tween(600))
              }
              thumbColor = green
              coroutineScope.launch {
                orbScale.animateTo(1f)
                ringScale.animateTo(1f)
                imageScale.animateTo(1f)
                ringOpacity.animateTo(0f)
                imageRotation.animateTo(0f)
              }
            }

            // Phase 3 (from 600ms): shrink the orbs away.
            coroutineScope.launch {
              delay(ORB_HIDE_DELAY_MS)
              orbScale.animateTo(0f, tween(300))
            }
          }
          .padding(4.dp)
      ) {

        val offsetEven = with(LocalDensity.current) {
          orbOffset.value.toDp()
        }
        // Odd (small) orbs travel a bit less than the even (large) ones.
        val offsetOdd = offsetEven / 1.2f

        Box {
          for (item in 0 until 8) {
            Canvas(
              modifier = Modifier
                .align(Alignment.Center)
                .rotate(item.times(45f))
                .offset(x = 0.dp, y = (if (item % 2 == 0) offsetEven else offsetOdd))
                .scale(orbScale.value),
              onDraw = {
                drawCircle(
                  color = yellow,
                  alpha = if (item % 2 == 0) 1f else 0.5f,
                  radius = if (item % 2 == 0) 15f else 5f
                )
              })
          }

          Canvas(modifier = Modifier
            .size(100.dp)
            .align(Alignment.Center)
            .scale(ringScale.value), onDraw = {
            drawCircle(
              color = Color.Gray.copy(alpha = ringOpacity.value),
              style = Stroke(width = 8f)
            )
          })

          Icon(
            painter = PainterRes.ic_thumb(),
            contentDescription = null,
            tint = thumbColor, modifier = Modifier
              .align(Alignment.Center)
              .size(50.dp)
              .scale(imageScale.value)
              .rotate(imageRotation.value)
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(200.dp)
      ) {
        AnmolVerma(Modifier.align(Alignment.Center))
      }
    }
  }
}

private const val ORB_BURST_DELAY_MS = 300L
private const val ORB_HIDE_DELAY_MS = 600L

/** How far (in px) the orbs travel from the center during the burst. */
private const val ORB_BURST_DISTANCE_PX = 50f
