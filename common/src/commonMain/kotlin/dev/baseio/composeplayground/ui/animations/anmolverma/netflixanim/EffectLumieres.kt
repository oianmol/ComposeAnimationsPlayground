package dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.baseio.common.LocalWindow
import kotlinx.coroutines.launch
import kotlin.random.Random

/** Duration of a single light streak. */
private const val LUMIERE_DURATION_MS = 5000

/**
 * The "lumieres": coloured, blurred vertical light strips that appear inside the left stroke
 * of the Netflix "N" once the camera has zoomed in. Every lamp streaks diagonally outwards
 * (alternating left/right) while growing.
 *
 * Techniques: per-item [Animatable]s driven by [keyframes] from a [LaunchedEffect],
 * `graphicsLayer { }` alpha/translation/scale, `Modifier.blur` and `zIndex` layering.
 *
 * @param showingLumieres 0..1 alpha of the whole light group.
 */
@Composable
fun EffectLumieres(
  showingLumieres: Animatable<Float, AnimationVector1D>,
  modifier: Modifier = Modifier,
) {

  val width = LocalWindow.current.screenWidthDp
  val density = LocalDensity.current
  Box(
    modifier = modifier
      .graphicsLayer { alpha = showingLumieres.value }
  ) {

    lamps.forEachIndexed { index, lamp ->
      val movesLeft = index % 2 != 0
      // Note: this is a Dp value that is used as raw px in the offset below (kept as-is to
      // preserve the current look).
      val offsetX = width * (lamp.left / 150)
      LampComposable(
        Modifier
          .offset {
            IntOffset(x = offsetX.value.toInt(), y = 0)
          }
          .width(with(density) { lamp.width.toDp() })
          .fillMaxHeight()
          .background(lamp.color)
          .zIndex(lamp.z), movesLeft, lamp
      )
    }

  }
}

@Composable
private fun LampComposable(
  modifier: Modifier,
  movesLeft: Boolean,
  lamp: Lamp
) {
  val lumiereMovingTranslate = remember {
    Animatable(0f)
  }

  val lumiereMovingScale = remember {
    Animatable(1f)
  }
  LaunchedEffect(lamp, movesLeft) {
    // Same keyframes for both directions, mirrored by the sign. Slow drift for 1s, a quick
    // jump, then a long glide while scaling up 3x.
    val direction = if (movesLeft) 1f else -1f
    launch {
      lumiereMovingTranslate.animateTo(120f * direction, keyframes {
        durationMillis = LUMIERE_DURATION_MS
        delayMillis = lamp.animDelay.toInt()
        0f at 0 with LinearEasing
        10f * direction at 1000 with LinearEasing
        60f * direction at 1250 with LinearEasing
        120f * direction at LUMIERE_DURATION_MS with LinearEasing
      })
    }
    launch {
      lumiereMovingScale.animateTo(3f, keyframes {
        durationMillis = LUMIERE_DURATION_MS
        delayMillis = lamp.animDelay.toInt()
        1f at 1000 with LinearEasing
        3f at LUMIERE_DURATION_MS with LinearEasing
      })
    }
  }
  Box(
    modifier = modifier
      .graphicsLayer {
        translationX = lumiereMovingTranslate.value
        translationY = lumiereMovingTranslate.value
        scaleY = lumiereMovingScale.value
        scaleX = lumiereMovingScale.value
      }
      .blur(4.dp)
  )
}

/**
 * Seeded random shared with other animations (e.g. ShootingStarsAnimation). Do not remove the
 * calls in [lamps]: they advance this sequence, so removing them would change those animations.
 */
val random = Random(500)

// Note: nextFloat() / 100 is always < 1ms, so every lamp effectively starts without delay.
private val lamps = mutableListOf<Lamp>().apply {
  add(
    Lamp(
      Color(0xffff0100),
      z = 6f,
      left = 0.7f,
      width = 1f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffffde01),
      left = 2.2f,
      width = 1.4f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffff00cc),
      left = 5.8f,
      width = 2.1f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xff04fd8f),
      left = 10.1f,
      width = 2f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffff0100),
      left = 12.9f,
      width = 1.4f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffff9600),
      left = 15.3f,
      width = 2.8f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xff0084ff),
      left = 21.2f,
      width = 2.5f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xfff84006),
      left = 25f,
      width = 2.5f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffffc601),
      left = 30.5f,
      width = 3f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffff4800),
      left = 36.3f,
      width = 3f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xfffd0100),
      left = 41f,
      width = 2.2f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xff01ffff),
      left = 44.2f,
      width = 2.6f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffffc601),
      left = 51.7f,
      width = 0.5f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffffc601),
      z = 1f,
      left = 52.1f,
      width = 1.8f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xff0078fe),
      z = 1f,
      left = 53.5f,
      width = 2.3f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xff0080ff),
      z = 1f,
      left = 57.2f,
      width = 2f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffffae01),
      z = 1f,
      left = 62.3f,
      width = 2.9f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffff00bf),
      z = 1f,
      left = 65.8f,
      width = 1.7f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffa601f4),
      z = 1f,
      left = 72.8f,
      width = 0.8f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xfff30b34),
      z = 1f,
      left = 74.3f,
      width = 2f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffff00bf),
      z = 1f,
      left = 79.8f,
      width = 2f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xff04fd8f),
      z = 1f,
      left = 78.2f,
      width = 2f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xff01ffff),
      z = 1f,
      left = 78.5f,
      width = 2f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffa201ff),
      z = 1f,
      left = 85.3f,
      width = 1.1f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffec0014),
      z = 1f,
      left = 86.9f,
      width = 1.1f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xff0078fe),
      z = 1f,
      left = 88.8f,
      width = 2f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xffff0036),
      z = 1f,
      left = 92.4f,
      width = 2.4f,
      animDelay = random.nextFloat().div(100)
    )
  )
  add(
    Lamp(
      Color(0xff06f98c),
      z = 1f,
      left = 96.2f,
      width = 2.1f,
      animDelay = random.nextFloat().div(100)
    )
  )

}

/**
 * One light strip. [left] and [width] come from the CSS original; [z] orders overlapping
 * strips and [animDelay] is the start delay in ms.
 */
data class Lamp(
  val color: Color,
  val z: Float = 1f,
  val left: Float,
  val width: Float,
  val animDelay: Float
)
