package dev.baseio.composeplayground.ui.animations

import androidx.compose.animation.Animatable
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import dev.baseio.composeplayground.contributors.AnmolVerma
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.EffectBrush
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.EffectLumieres
import kotlinx.coroutines.launch

/** Netflix red, shared with the brush effect in `netflixanim`. */
val baseColor = Color(0xffe40913)

/**
 * Size of the "N" box before zooming. Note: this is 300 *pixels* converted to dp (as in the
 * original port), so the logo is physically smaller on high-density screens.
 */
private const val N_BOX_SIZE_PX = 300f

/** Final scale of the zoom-in; the N grows until the screen is filled with the light strips. */
private const val ZOOM_END_SCALE = 16f

/**
 * Netflix "N" intro: the three strokes of the N are painted by brushes made of many thin
 * gradient strips, then the camera zooms deep into the left stroke where coloured lights
 * ("lumieres") streak outwards.
 *
 * Techniques:
 * - Several remembered [Animatable]s launched in parallel from one [LaunchedEffect], each
 *   timed with a [keyframes] spec (with `delayMillis`) to sequence the intro.
 * - Animated `Color` via `androidx.compose.animation.Animatable(Color)`.
 * - `graphicsLayer { }` scale/translation, read in the layer block so per-frame values do not
 *   trigger recomposition.
 * - Layering rotated/offset boxes and `Brush.linearGradient` strips to mimic the CSS original.
 *
 * Inspiration
 * https://dev.to/claudiobonfati/netflix-intro-animation-pure-css-1m0c
 */
@Composable
fun NetflixIntroAnimation() {

  // body
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black)
  ) {
    //container
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally
    )
    {
      //netflix intro
      NetflixIntro()
    }

    Box(
      modifier = Modifier
        .align(Alignment.BottomEnd)
    ) {
      AnmolVerma(
        Modifier
          .padding(24.dp)
          .align(Alignment.Center)
      )
    }

  }
}

/**
 * The zooming "N" made of three brush strokes. See [NetflixIntroAnimation].
 */
@Composable
fun NetflixIntro(modifier: Modifier = Modifier) {
  val zoomInNetflixBox = remember {
    Animatable(1f)
  }

  val fadingLumieresBox = remember {
    Animatable(baseColor.copy(alpha = 0.5f))
  }

  val showingLumieres = remember {
    Animatable(0f)
  }

  // Vertical progress (0 to -100, i.e. percent) of each brush sliding out of its stroke.
  val brush1Moving = remember {
    Animatable(0f)
  }

  val brush2Moving = remember {
    Animatable(0f)
  }

  val brush3Moving = remember {
    Animatable(0f)
  }

  // All animations start together; their keyframes' delayMillis do the sequencing:
  // brush2 (500ms) -> zoom (500ms) -> fade (600ms) -> brush3 (800ms) -> brush1 (1200ms) -> lights (1600ms).
  LaunchedEffect(Unit) {
    launch {
      zoomInNetflixBox.animateTo(ZOOM_END_SCALE, animationSpec = keyframes {
        durationMillis = 3500
        delayMillis = 500
        1f at 0 with LinearEasing
        5f at 750 with LinearEasing
        10f at 1750 with LinearEasing
        ZOOM_END_SCALE at 3500 with LinearEasing
      })
    }
    launch {
      fadingLumieresBox.animateTo(
        targetValue = baseColor.copy(alpha = 0f),
        animationSpec = keyframes {
          durationMillis = 2000
          delayMillis = 600
          baseColor.copy(alpha = 0.5f) at 0 with LinearEasing
          // Note: this keyframe lies past durationMillis, so the fade only reaches ~0.1 alpha
          // before Animatable snaps to the target. Kept as-is to preserve the tuned timing.
          baseColor.copy(alpha = 0f) at 2500 with LinearEasing
        })
    }
    launch {
      brush1Moving.animateTo(targetValue = -100f, animationSpec = keyframes {
        durationMillis = 3500
        delayMillis = 1200
        0f at 0 with LinearEasing
        -100f at 3500 with LinearEasing
      })
    }

    launch {
      brush3Moving.animateTo(targetValue = -100f, animationSpec = keyframes {
        durationMillis = 2500
        delayMillis = 800
        0f at 0 with LinearEasing
        -100f at 2500 with LinearEasing
      })
    }

    launch {
      brush2Moving.animateTo(targetValue = -100f, animationSpec = keyframes {
        durationMillis = 2500
        delayMillis = 500
        0f at 0 with LinearEasing
        -100f at 2500 with LinearEasing
      })
    }

    launch {
      showingLumieres.animateTo(1f, keyframes {
        durationMillis = 2500
        delayMillis = 1600
        0f at 0 with LinearEasing
        1f at 2500 with LinearEasing
      })
    }
  }

  val nWidth = with(LocalDensity.current) {
    N_BOX_SIZE_PX.toDp()
  }

  val nHeight = with(LocalDensity.current) {
    N_BOX_SIZE_PX.toDp()
  }

  // letter N. Offsets/widths below are the percentages from the CSS original.
  Box(
    modifier = modifier
      .width(nWidth)
      .height(nHeight)
      .graphicsLayer {
        scaleX = zoomInNetflixBox.value
        scaleY = zoomInNetflixBox.value
      }
  ) {
    // Left stem (with the lights hidden behind it).
    EffectBrushWithLumieres(
      modifier = Modifier
        .fillMaxWidth(0.195f)
        .fillMaxHeight()
        .offset(x = (22.4 / 100).times(nWidth), y = 0.dp)
        .rotate(180f)
        .background(fadingLumieresBox.value),
      brushMoving = brush1Moving,
      showingLumieres = showingLumieres,
      nWidth = nWidth
    )

    // Right stem.
    EffectBrush(
      brushMoving = brush2Moving,
      nWidth = nWidth,
      modifier = Modifier
        .fillMaxWidth(0.19f)
        .fillMaxHeight()
        .offset(x = (57.8 / 100).times(nWidth), y = 0.dp)
        .rotate(180f)
    )

    // Diagonal.
    EffectBrush(
      brushMoving = brush3Moving,
      nWidth = nWidth,
      modifier = Modifier
        .fillMaxWidth(0.19f)
        // fillMaxHeight fractions above 1 are clamped to the parent's max height.
        .fillMaxHeight(1.5f)
        // The CSS original also shifts this stroke up by 25%; the port computed that with
        // integer division (-25 / 100 == 0), so no vertical offset was ever applied. Kept at 0
        // to preserve the current look.
        .offset(x = (40.5 / 100).times(nWidth), y = 0.dp)
        .rotate(-19.5f)
    )
  }
}

@Composable
private fun EffectBrushWithLumieres(
  modifier: Modifier = Modifier,
  brushMoving: Animatable<Float, AnimationVector1D>,
  showingLumieres: Animatable<Float, AnimationVector1D>,
  nWidth: Dp
) {
  EffectBrush(brushMoving = brushMoving, nWidth = nWidth, modifier = modifier)

  EffectLumieres(
    showingLumieres, Modifier
      .fillMaxWidth(0.195f)
      .fillMaxHeight()
      .offset(x = (22.4 / 100).times(nWidth), y = 0.dp)
  )
}
