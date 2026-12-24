package dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import dev.baseio.common.LocalWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import dev.baseio.composeplayground.ui.animations.baseColor

/** Width of one brush relative to the "N" box (the strokes use `fillMaxWidth(0.19f)`). */
private const val BRUSH_WIDTH_FRACTION = 0.19f

/**
 * One stroke of the Netflix "N", built from [brushFurList]: many thin vertical strips, each
 * with its own red-to-transparent gradient, so the stroke edge looks like brush bristles.
 *
 * [brushMoving] goes from 0 to -100 (percent). It slides the whole brush and, scaled to the
 * screen height, every strip, which makes the stroke "paint" itself in/out. Values are read
 * inside `graphicsLayer { }` so the animation only invalidates the layer, not composition.
 *
 * @param nWidth width of the whole "N" box; strip offsets are percentages of one brush width.
 */
@Composable
fun EffectBrush(
  brushMoving: Animatable<Float, AnimationVector1D>,
  nWidth: Dp,
  modifier: Modifier = Modifier,
) {

  val brushList = remember { brushFurList.reversed() }

  val density = LocalDensity.current
  val height = with(density) { LocalWindow.current.screenHeightDp.toPx() }
  val brushWidthPx = with(density) { nWidth.toPx() * BRUSH_WIDTH_FRACTION }

  Box(
    modifier = modifier
      // Note: the container is translated by the raw value (in px) in addition to each strip
      // being translated by a screen-height percentage below. Kept as in the original tuning.
      .graphicsLayer { translationY = brushMoving.value }
  ) {
    brushList.forEach { brushFur ->
      val xOffset = (brushFur.left / 100) * brushWidthPx
      Box(
        modifier = Modifier
          // Fur widths come from CSS percentages but are interpreted as px here.
          .width(with(density) { brushFur.width.toDp() })
          .offset { IntOffset(xOffset.toInt(), 0) }
          .fillMaxHeight()
          .graphicsLayer { translationY = brushMoving.value * (height / 100) }
          .background(brushFur.background)
      )
    }

  }
}

/**
 * Bristles of a brush stroke, ported from the CSS original. Each entry's gradient stops are
 * (fraction, color) pairs going from solid [baseColor] to transparent.
 */
val brushFurList: List<BrushFurModel> = mutableListOf<BrushFurModel>().apply {

  add(
    BrushFurModel(
      left = 0f, width = 3.8f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(15f / 100, baseColor),
        Pair(81f / 100, Color(0, 0, 0, 0)),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 3.8f, width = 2.8f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(10f / 100, baseColor),
        Pair(62f / 100, Color(0, 0, 0, 0)),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 6.6f, width = 4.8f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(37f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 11.4f, width = 4f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(23f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 15.4f, width = 4f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(15f / 100, baseColor),
        Pair(86f / 100, Color(0, 0, 0, 0)),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 19.4f, width = 2.5f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(27f / 100, baseColor),
        Pair(89f / 100, Color(0, 0, 0, 0)),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 21.9f, width = 4f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(20f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 25.9f, width = 2f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(30f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 27.9f, width = 4f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(35f / 100, baseColor),
        Pair(95f / 100, Color(0, 0, 0, 0)),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 31.9f, width = 3.5f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(39f / 100, baseColor),
        Pair(95f / 100, Color(0, 0, 0, 0)),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 35.4f, width = 2f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(34f / 100, baseColor),
        Pair(95f / 100, Color(0, 0, 0, 0)),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 37.4f, width = 2.6f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(22f / 100, baseColor),
        Pair(95f / 100, Color(0, 0, 0, 0)),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 40f, width = 6f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(47f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 46f, width = 2f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(36f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 48f, width = 5.5f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(29f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 53.5f, width = 3f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(39f / 100, baseColor),
        Pair(95f / 100, Color(0, 0, 0, 0)),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 56.5f, width = 4.1f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(45f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 60.6f, width = 2.4f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(34f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 63f, width = 4f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(47f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )

  add(
    BrushFurModel(
      left = 67f, width = 1.5f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(27f / 100, baseColor),
        Pair(95f / 100, Color(0, 0, 0, 0)),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 68.5f, width = 2.8f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(37f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 71.3f, width = 2.3f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(9f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 73.6f, width = 2.2f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(28f / 100, baseColor),
        Pair(92f / 100, Color(0, 0, 0, 0)),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 75.8f, width = 1f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(37f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 76.8f, width = 2.1f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(28f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 78.9f, width = 4.1f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(21f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 83f, width = 2.5f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(21f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 85.5f, width = 4.5f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(39f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 90f, width = 2.8f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(30f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 92.8f, width = 3.5f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(19f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
  add(
    BrushFurModel(
      left = 96.3f, width = 3.7f,
      background = Brush.linearGradient(
        Pair(0f / 100, baseColor),
        Pair(37f / 100, baseColor),
        Pair(100f / 100, Color(0, 0, 0, 0))
      )
    )
  )
}