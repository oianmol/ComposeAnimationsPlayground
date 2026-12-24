package dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate

/** Netflix red, `#e40913`. */
internal val NetflixRed = Color(0xffe40913)

private val Red = NetflixRed
private val Clear = Color(0f, 0f, 0f, 0f)

/**
 * One stroke's `.effect-brush`, sized for a letter piece ("helper") of [helperSize].
 *
 * Matches the CSS: the brush is 3x as tall as its helper and clipped to its own bounds.
 * The top 70% is solid red with a soft red glow below it (`box-shadow: 0 0 29px 24px`).
 * Under that hang the [FURS]: thin bristles fading from red to transparent, laid out
 * between [furTop] and [furBottom] (fractions of the brush height). Sliding the brush up
 * by its full height (`brush-moving`) leaves only the bristle tails over the helper, so
 * the stroke looks like it is being wiped away with a brush.
 *
 * Geometry and gradients are built once per size, so drawing a frame allocates nothing.
 *
 * @param unit size of one CSS pixel (the CSS logo is 300px wide).
 */
internal class EffectBrush(
  helperSize: Size,
  unit: Float,
  furTop: Float = 0.6f,
  furBottom: Float = 0.9f,
) {
  private val width = helperSize.width
  private val height = helperSize.height * 3f
  private val blockHeight = height * 0.7f

  // Rough match for the blurred box-shadow: solid just inside the block's edge, fading out
  // 24px (spread) + 29px (blur) below it.
  private val glowTop = blockHeight - 5f * unit
  private val glowBottom = blockHeight + 53f * unit
  private val glow = Brush.verticalGradient(
    0f to Red, 1f to Clear, startY = glowTop, endY = glowBottom
  )

  private val furTopY = height * furTop
  private val furHeight = height * (furBottom - furTop)
  private val furStrips = FURS.map { fur ->
    FurStrip(
      x = fur.left / 100f * width,
      width = fur.width / 100f * width,
      brush = Brush.verticalGradient(*fur.stops, startY = furTopY, endY = furTopY + furHeight),
    )
  }

  /** Draws the brush in its helper's coordinates, [progress] (0..1) of the way out. */
  fun draw(scope: DrawScope, progress: Float) = with(scope) {
    translate(top = -height * progress) {
      clipRect(0f, 0f, width, height) {
        drawRect(Red, size = Size(width, blockHeight))
        drawRect(glow, topLeft = Offset(0f, glowTop), size = Size(width, glowBottom - glowTop))
        furStrips.forEach { strip ->
          drawRect(strip.brush, Offset(strip.x, furTopY), Size(strip.width, furHeight))
        }
      }
    }
  }

  private class FurStrip(val x: Float, val width: Float, val brush: Brush)
}

/**
 * One bristle (`.fur-N`): horizontal position and width as a percentage of the brush
 * width, plus its top-to-bottom gradient stops.
 */
internal class Fur(val left: Float, val width: Float, val stops: Array<Pair<Float, Color>>)

/** The 31 bristles from the CSS original, in order. */
internal val FURS: List<Fur> = listOf(
  Fur(left = 0f, width = 3.8f, stops = arrayOf(0f to Red, 0.15f to Red, 0.81f to Clear, 1f to Clear)),
  Fur(left = 3.8f, width = 2.8f, stops = arrayOf(0f to Red, 0.1f to Red, 0.62f to Clear, 1f to Clear)),
  Fur(left = 6.6f, width = 4.8f, stops = arrayOf(0f to Red, 0.37f to Red, 1f to Clear)),
  Fur(left = 11.4f, width = 4f, stops = arrayOf(0f to Red, 0.23f to Red, 1f to Clear)),
  Fur(left = 15.4f, width = 4f, stops = arrayOf(0f to Red, 0.15f to Red, 0.86f to Clear, 1f to Clear)),
  Fur(left = 19.4f, width = 2.5f, stops = arrayOf(0f to Red, 0.27f to Red, 0.89f to Clear, 1f to Clear)),
  Fur(left = 21.9f, width = 4f, stops = arrayOf(0f to Red, 0.2f to Red, 1f to Clear)),
  Fur(left = 25.9f, width = 2f, stops = arrayOf(0f to Red, 0.3f to Red, 1f to Clear)),
  Fur(left = 27.9f, width = 4f, stops = arrayOf(0f to Red, 0.35f to Red, 0.95f to Clear, 1f to Clear)),
  Fur(left = 31.9f, width = 3.5f, stops = arrayOf(0f to Red, 0.39f to Red, 0.95f to Clear, 1f to Clear)),
  Fur(left = 35.4f, width = 2f, stops = arrayOf(0f to Red, 0.34f to Red, 0.95f to Clear, 1f to Clear)),
  Fur(left = 37.4f, width = 2.6f, stops = arrayOf(0f to Red, 0.22f to Red, 0.95f to Clear, 1f to Clear)),
  Fur(left = 40f, width = 6f, stops = arrayOf(0f to Red, 0.47f to Red, 1f to Clear)),
  Fur(left = 46f, width = 2f, stops = arrayOf(0f to Red, 0.36f to Red, 1f to Clear)),
  Fur(left = 48f, width = 5.5f, stops = arrayOf(0f to Red, 0.29f to Red, 1f to Clear)),
  Fur(left = 53.5f, width = 3f, stops = arrayOf(0f to Red, 0.39f to Red, 0.95f to Clear, 1f to Clear)),
  Fur(left = 56.5f, width = 4.1f, stops = arrayOf(0f to Red, 0.45f to Red, 1f to Clear)),
  Fur(left = 60.6f, width = 2.4f, stops = arrayOf(0f to Red, 0.34f to Red, 1f to Clear)),
  Fur(left = 63f, width = 4f, stops = arrayOf(0f to Red, 0.47f to Red, 1f to Clear)),
  Fur(left = 67f, width = 1.5f, stops = arrayOf(0f to Red, 0.27f to Red, 0.95f to Clear, 1f to Clear)),
  Fur(left = 68.5f, width = 2.8f, stops = arrayOf(0f to Red, 0.37f to Red, 1f to Clear)),
  Fur(left = 71.3f, width = 2.3f, stops = arrayOf(0f to Red, 0.09f to Red, 1f to Clear)),
  Fur(left = 73.6f, width = 2.2f, stops = arrayOf(0f to Red, 0.28f to Red, 0.92f to Clear, 1f to Clear)),
  Fur(left = 75.8f, width = 1f, stops = arrayOf(0f to Red, 0.37f to Red, 1f to Clear)),
  Fur(left = 76.8f, width = 2.1f, stops = arrayOf(0f to Red, 0.28f to Red, 1f to Clear)),
  Fur(left = 78.9f, width = 4.1f, stops = arrayOf(0f to Red, 0.34f to Red, 1f to Clear)),
  Fur(left = 83f, width = 2.5f, stops = arrayOf(0f to Red, 0.21f to Red, 1f to Clear)),
  Fur(left = 85.5f, width = 4.5f, stops = arrayOf(0f to Red, 0.39f to Red, 1f to Clear)),
  Fur(left = 90f, width = 2.8f, stops = arrayOf(0f to Red, 0.3f to Red, 1f to Clear)),
  Fur(left = 92.8f, width = 3.5f, stops = arrayOf(0f to Red, 0.19f to Red, 1f to Clear)),
  Fur(left = 96.3f, width = 3.7f, stops = arrayOf(0f to Red, 0.37f to Red, 1f to Clear)),
)
