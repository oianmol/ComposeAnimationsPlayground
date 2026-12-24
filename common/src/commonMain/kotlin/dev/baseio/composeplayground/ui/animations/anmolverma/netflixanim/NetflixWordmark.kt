package dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate

/** Stroke thickness of the wordmark letters, as thick as the N's stems (in CSS px). */
private const val STROKE = 58f

/** Letter height: the N box is 300 CSS px tall. */
private const val HEIGHT = 300f

/** Horizontal gap between letters. */
private const val GAP = 24f

/** Where the N's left stem starts and its right stem ends inside the 300px box. */
internal const val N_LEFT = 0.224f * 300f
internal const val N_RIGHT = 0.773f * 300f

/** Which way a stroke is "written". */
internal enum class Grow { Down, Up, Right }

/** One pen stroke of a letter: a polygon (letter-local CSS px) written in [grow] direction. */
internal class StrokeSpec(val grow: Grow, vararg val points: Float)

/** A letter of the wordmark: its width and strokes, all in CSS px. */
internal class LetterSpec(val width: Float, vararg val strokes: StrokeSpec)

private fun rect(grow: Grow, l: Float, t: Float, r: Float, b: Float) =
  StrokeSpec(grow, l, t, r, t, r, b, l, b)

/**
 * "ETFLIX", the letters after the N. Bars start at the stem's edge so strokes never overlap,
 * which keeps the fade-out free of darker seams.
 */
internal val WORDMARK_LETTERS: List<LetterSpec> = listOf(
  // E
  LetterSpec(
    150f,
    rect(Grow.Down, 0f, 0f, STROKE, HEIGHT),
    rect(Grow.Right, STROKE, 0f, 150f, STROKE),
    rect(Grow.Right, STROKE, 121f, 135f, 179f),
    rect(Grow.Right, STROKE, HEIGHT - STROKE, 150f, HEIGHT),
  ),
  // T
  LetterSpec(
    170f,
    rect(Grow.Right, 0f, 0f, 170f, STROKE),
    rect(Grow.Down, 56f, STROKE, 56f + STROKE, HEIGHT),
  ),
  // F
  LetterSpec(
    140f,
    rect(Grow.Down, 0f, 0f, STROKE, HEIGHT),
    rect(Grow.Right, STROKE, 0f, 140f, STROKE),
    rect(Grow.Right, STROKE, 121f, 125f, 179f),
  ),
  // L
  LetterSpec(
    140f,
    rect(Grow.Down, 0f, 0f, STROKE, HEIGHT),
    rect(Grow.Right, STROKE, HEIGHT - STROKE, 140f, HEIGHT),
  ),
  // I
  LetterSpec(STROKE, rect(Grow.Down, 0f, 0f, STROKE, HEIGHT)),
  // X: two crossing diagonals.
  LetterSpec(
    190f,
    StrokeSpec(Grow.Down, 0f, 0f, 62f, 0f, 190f, HEIGHT, 128f, HEIGHT),
    StrokeSpec(Grow.Down, 128f, 0f, 190f, 0f, 62f, HEIGHT, 0f, HEIGHT),
  ),
)

/** Left edge of each letter after the N, in the N box's CSS px. */
private val LETTER_LEFTS: List<Float> = run {
  var x = N_RIGHT
  WORDMARK_LETTERS.map { letter -> (x + GAP).also { x = it + letter.width } }
}

/** Right edge of the X, in the N box's CSS px. */
internal val WORD_RIGHT: Float = LETTER_LEFTS.last() + WORDMARK_LETTERS.last().width

/** Width of the whole word, N included, in CSS px. */
internal val WORD_WIDTH: Float = WORD_RIGHT - N_LEFT

/** Horizontal centre of the whole word, in the N box's CSS px. */
internal val WORD_CENTER: Float = (N_LEFT + WORD_RIGHT) / 2f

/**
 * The letters "ETFLIX" that follow the N, drawn in the N box's coordinates at 1x. Each
 * letter is written stroke by stroke. During the merge the letters slide left into the N
 * and fade out.
 *
 * Paths are built once per size, so drawing a frame allocates nothing.
 *
 * @param unit size of one CSS pixel.
 */
internal class NetflixWordmark(private val unit: Float) {
  private class BuiltStroke(val path: Path, val bounds: Rect, val grow: Grow)
  private class BuiltLetter(val left: Float, val strokes: List<BuiltStroke>)

  private val letters = WORDMARK_LETTERS.mapIndexed { index, spec ->
    val left = LETTER_LEFTS[index] * unit
    BuiltLetter(left, spec.strokes.map { stroke ->
      val path = Path()
      val p = stroke.points
      path.moveTo(left + p[0] * unit, p[1] * unit)
      var i = 2
      while (i < p.size) {
        path.lineTo(left + p[i] * unit, p[i + 1] * unit)
        i += 2
      }
      path.close()
      BuiltStroke(path, path.getBounds(), stroke.grow)
    })
  }

  private val layerPaint = Paint()
  private val nLeftPx = N_LEFT * unit

  /** Stroke count of each letter, so callers can time the writing. */
  val strokeCounts: List<Int> = WORDMARK_LETTERS.map { it.strokes.size }

  /**
   * @param strokeProgress written fraction (0..1) of stroke `j` of letter `i`.
   * @param slide 0..1 of the way each letter has slid into the N.
   * @param alpha opacity of all the letters.
   */
  fun draw(
    scope: DrawScope,
    strokeProgress: (letter: Int, stroke: Int) -> Float,
    slide: Float,
    alpha: Float,
  ) {
    if (alpha <= 0f) return
    with(scope) {
      // Fade all letters as one, so the crossing strokes of the X don't show a darker seam.
      val useLayer = alpha < 1f
      if (useLayer) {
        layerPaint.alpha = alpha
        drawIntoCanvas {
          it.saveLayer(Rect(-size.width, -size.height, WORD_RIGHT * unit + size.width, size.height * 2f), layerPaint)
        }
      }
      letters.forEachIndexed { i, letter ->
        translate(left = (nLeftPx - letter.left) * slide) {
          letter.strokes.forEachIndexed { j, stroke ->
            drawStroke(stroke, strokeProgress(i, j))
          }
        }
      }
      if (useLayer) drawIntoCanvas { it.restore() }
    }
  }

  private fun DrawScope.drawStroke(stroke: BuiltStroke, progress: Float) {
    if (progress <= 0f) return
    val b = stroke.bounds
    if (progress >= 1f) {
      drawPath(stroke.path, NetflixRed)
      return
    }
    when (stroke.grow) {
      Grow.Down -> clipRect(b.left, b.top, b.right, b.top + b.height * progress) {
        drawPath(stroke.path, NetflixRed)
      }
      Grow.Up -> clipRect(b.left, b.bottom - b.height * progress, b.right, b.bottom) {
        drawPath(stroke.path, NetflixRed)
      }
      Grow.Right -> clipRect(b.left, b.top, b.left + b.width * progress, b.bottom) {
        drawPath(stroke.path, NetflixRed)
      }
    }
  }
}

/**
 * Black ellipses above and below the word that give it the curved, banner-like Netflix
 * edges: the letters in the middle are slightly shorter than the N and X at the ends.
 */
internal fun DrawScope.drawWordCurve(unit: Float, alpha: Float) {
  if (alpha <= 0f) return
  val width = WORD_WIDTH * 1.3f * unit
  val height = 100f * unit
  val left = WORD_CENTER * unit - width / 2f
  val dip = 18f * unit
  val color = Color.Black.copy(alpha = alpha)
  drawOval(color, Offset(left, HEIGHT * unit - dip), Size(width, height))
  drawOval(color, Offset(left, dip - height), Size(width, height))
}
