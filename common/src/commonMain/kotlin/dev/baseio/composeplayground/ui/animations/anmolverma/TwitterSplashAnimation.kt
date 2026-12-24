package dev.baseio.composeplayground.ui.animations

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import dev.baseio.common.PainterRes
import dev.baseio.composeplayground.contributors.AnmolVerma
import kotlinx.coroutines.delay

private val twitterBlue = Color(0xff03A9F4)
private const val RESTING_SCALE = 1.5f
private const val SHRUNK_SCALE = 1f

/** Large enough for the 48dp logo to cover the whole screen, revealing the "app" behind it. */
private const val ZOOM_OUT_SCALE = 160f

/**
 * Recreation of the classic Twitter app splash screen: the bird logo "breathes" twice and then
 * zooms past the camera until it fills the screen, before the sequence loops.
 *
 * Techniques: a single [Animatable] driven by sequential `animateTo` calls inside a
 * [LaunchedEffect] (each call suspends until the previous step finishes), and `graphicsLayer`
 * scaling so the per-frame value is read in the draw phase instead of recomposing.
 */
@Composable
fun TwitterSplashAnimation(modifier: Modifier = Modifier) {
  val scaleFactor = remember {
    Animatable(RESTING_SCALE)
  }

  LaunchedEffect(Unit) {
    runAnimation(scaleFactor)
  }

  Box(
    modifier
      .fillMaxSize()
      .background(twitterBlue)
  ) {

    Image(
      painter = PainterRes.twitter_icon(),
      contentDescription = null,
      modifier = Modifier
        .align(Alignment.Center)
        .size(48.dp)
        .graphicsLayer {
          scaleX = scaleFactor.value
          scaleY = scaleFactor.value
        }
    )

    Box(
      modifier = Modifier.fillMaxWidth()
        .align(Alignment.BottomEnd)
    ) {
      AnmolVerma(Modifier.align(Alignment.Center))
    }
  }
}

private suspend fun runAnimation(scaleFactor: Animatable<Float, AnimationVector1D>) {
  while (true) {
    // Two "breaths"; the second one runs at double speed (duration / (it + 1)).
    repeat(2) {
      scaleFactor.animateTo(
        SHRUNK_SCALE,
        tween(easing = FastOutSlowInEasing, durationMillis = 1000.div(it.plus(1)))
      )
      scaleFactor.animateTo(
        RESTING_SCALE,
        tween(easing = FastOutSlowInEasing, durationMillis = 1500.div(it.plus(1)))
      )
    }
    scaleFactor.animateTo(ZOOM_OUT_SCALE, tween(easing = FastOutSlowInEasing))
    delay(1000)
    scaleFactor.animateTo(SHRUNK_SCALE)
  }
}
