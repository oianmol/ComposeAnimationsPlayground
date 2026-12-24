package dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform

/** `lumieres-moving-*` duration for a lamp, and for its twin (`::before`). */
private const val LAMP_DURATION_MS = 5000
private const val TWIN_DURATION_MS = 5500

/** Lamp glow, `box-shadow: 0 0 10px rgba(228, 9, 19, .75)`. */
private val Glow = NetflixRed.copy(alpha = 0.75f)
private const val GLOW_CSS_PX = 10f

/**
 * (distance out from the edge as a fraction of the glow size, strength) pairs. Strengths are
 * tuned so the glow is as bright as Chrome draws the original's.
 */
private val GLOW_FALLOFF = listOf(0f to 0.2f, 0.25f to 0.124f, 0.5f to 0.064f, 0.75f to 0.027f, 1f to 0f)

/**
 * The `.effect-lumieres` in the left stem: 28 vertical light strips ("lamps"). Each lamp
 * also has a twin (the CSS `::before`) placed beside it and nested inside its transform.
 *
 * Each lamp runs `lumieres-moving-left` (lamps 1, 3, 5, ...) or `lumieres-moving-right`
 * (2, 4, 6, ...). It drifts 10px, jumps to 60px, then glides to 120px while stretching to
 * 3x its width. Because each twin moves inside its lamp's transform, the movements add
 * up, and as the camera zooms in the strips spread across the screen.
 *
 * @param helperSize size of the left stem (helper-1); lamp positions are percentages of it.
 * @param unit size of one CSS pixel.
 */
internal class EffectLumieres(helperSize: Size, private val unit: Float) {
  private val width = helperSize.width
  private val height = helperSize.height
  private val glowPx = GLOW_CSS_PX * unit
  private val layerPaint = Paint()

  // Covers the lamps however far they travel (they can reach ~600 CSS px sideways).
  private val layerBounds = Rect(-1000f * unit, -height, width + 1000f * unit, height * 2f)

  private val strips = LAMPS.mapIndexed { index, lamp ->
    val x = lamp.left / 100f * width
    val stripWidth = lamp.width / 100f * width
    val twinX = x + lamp.twinLeft / 100f * stripWidth
    LampStrips(
      lamp = lamp,
      // CSS numbers lamps from 1: odd lamps move left, even lamps move right.
      direction = if (index % 2 == 0) 1f else -1f,
      x = x,
      twinX = twinX,
      width = stripWidth,
      glow = glowBrush(x, stripWidth),
      twinGlow = glowBrush(twinX, stripWidth),
    )
  }

  /**
   * Draws all lamps in helper-1's coordinates at [timeMs]. [opacity] is the group's
   * `showing-lumieres` fade-in.
   */
  fun draw(scope: DrawScope, timeMs: Long, opacity: Float) {
    if (opacity <= 0f) return
    with(scope) {
      // CSS opacity applies to the group as a whole, so fade it through one layer.
      val useLayer = opacity < 1f
      if (useLayer) {
        layerPaint.alpha = opacity
        drawIntoCanvas { it.saveLayer(layerBounds, layerPaint) }
      }
      strips.forEach { s ->
        withLumiereMove(s.x + s.width / 2f, timeMs, s.lamp.delayMs, LAMP_DURATION_MS, s.direction) {
          drawStrip(s.x, s.width, s.lamp.color, s.glow)
          withLumiereMove(
            s.twinX + s.width / 2f, timeMs, s.lamp.twinDelayMs, TWIN_DURATION_MS, s.direction
          ) {
            drawStrip(s.twinX, s.width, s.lamp.color, s.twinGlow)
          }
        }
      }
      if (useLayer) drawIntoCanvas { it.restore() }
    }
  }

  /**
   * Applies the `lumieres-moving-*` keyframes (0% → 40% → 50% → 100%, each step eased)
   * as a horizontal translation plus a horizontal stretch around [pivotX].
   */
  private inline fun DrawScope.withLumiereMove(
    pivotX: Float,
    timeMs: Long,
    delayMs: Int,
    durationMs: Int,
    direction: Float,
    block: DrawScope.() -> Unit,
  ) {
    val p = cssLinearProgress(timeMs, delayMs, durationMs)
    val translate: Float
    val stretch: Float
    when {
      p < 0.4f -> {
        translate = 10f * CssEase.transform(p / 0.4f)
        stretch = 1f
      }
      p < 0.5f -> {
        translate = 10f + 50f * CssEase.transform((p - 0.4f) / 0.1f)
        stretch = 1f
      }
      else -> {
        val e = CssEase.transform((p - 0.5f) / 0.5f)
        translate = 60f + 60f * e
        stretch = 1f + 2f * e
      }
    }
    withTransform({
      translate(left = translate * direction * unit)
      scale(stretch, 1f, pivot = Offset(pivotX, height / 2f))
    }, block)
  }

  private fun DrawScope.drawStrip(x: Float, stripWidth: Float, color: Color, glow: Brush) {
    drawRect(glow, Offset(x - glowPx, 0f), Size(stripWidth + 2f * glowPx, height))
    drawRect(color, Offset(x, 0f), Size(stripWidth, height))
  }

  /**
   * Gradient for the glow on both sides of a strip. It follows the falloff of a 10px CSS
   * blur (a Gaussian with sigma 5px), gone 10px out.
   */
  private fun glowBrush(x: Float, stripWidth: Float): Brush {
    val total = stripWidth + 2f * glowPx
    val stops = ArrayList<Pair<Float, Color>>(GLOW_FALLOFF.size * 2)
    // Left side, outside in; the inner half sits under the strip, so it is never seen.
    for (i in GLOW_FALLOFF.indices.reversed()) {
      val (distance, strength) = GLOW_FALLOFF[i]
      stops += (glowPx - distance * glowPx) / total to Glow.copy(alpha = Glow.alpha * strength)
    }
    for ((distance, strength) in GLOW_FALLOFF) {
      stops += (glowPx + stripWidth + distance * glowPx) / total to
        Glow.copy(alpha = Glow.alpha * strength)
    }
    return Brush.horizontalGradient(*stops.toTypedArray(), startX = x - glowPx, endX = x + total - glowPx)
  }

  private class LampStrips(
    val lamp: Lamp,
    val direction: Float,
    val x: Float,
    val twinX: Float,
    val width: Float,
    val glow: Brush,
    val twinGlow: Brush,
  )
}

/**
 * One `.lamp-N`. [left] and [width] are percentages of the stem's width, and [delayMs]
 * is when its animation starts. [twinLeft] places the `::before` twin as a percentage of
 * the lamp's own width, and [twinDelayMs] is when the twin starts.
 */
internal class Lamp(
  val color: Color,
  val left: Float,
  val width: Float,
  val delayMs: Int,
  val twinLeft: Float,
  val twinDelayMs: Int,
)

/** The 28 lamps from the CSS original, in order. */
internal val LAMPS: List<Lamp> = listOf(
  Lamp(color = Color(0xffff0100), left = 0.7f, width = 1f, delayMs = 1650, twinLeft = 169f, twinDelayMs = 1820),
  Lamp(color = Color(0xffffde01), left = 2.2f, width = 1.4f, delayMs = 280, twinLeft = 133f, twinDelayMs = 210),
  Lamp(color = Color(0xffff00cc), left = 5.8f, width = 2.1f, delayMs = 1670, twinLeft = 28f, twinDelayMs = 180),
  Lamp(color = Color(0xff04fd8f), left = 10.1f, width = 2f, delayMs = 1990, twinLeft = 25f, twinDelayMs = 1680),
  Lamp(color = Color(0xffff0100), left = 12.9f, width = 1.4f, delayMs = 1800, twinLeft = 189f, twinDelayMs = 1770),
  Lamp(color = Color(0xffff9600), left = 15.3f, width = 2.8f, delayMs = 10, twinLeft = 33f, twinDelayMs = 410),
  Lamp(color = Color(0xff0084ff), left = 21.2f, width = 2.5f, delayMs = 360, twinLeft = 22f, twinDelayMs = 1100),
  Lamp(color = Color(0xfff84006), left = 25f, width = 2.5f, delayMs = 230, twinLeft = 139f, twinDelayMs = 1010),
  Lamp(color = Color(0xffffc601), left = 30.5f, width = 3f, delayMs = 60, twinLeft = 154f, twinDelayMs = 490),
  Lamp(color = Color(0xffff4800), left = 36.3f, width = 3f, delayMs = 680, twinLeft = 48f, twinDelayMs = 810),
  Lamp(color = Color(0xfffd0100), left = 41f, width = 2.2f, delayMs = 1080, twinLeft = 14f, twinDelayMs = 440),
  Lamp(color = Color(0xff01ffff), left = 44.2f, width = 2.6f, delayMs = 1560, twinLeft = 85f, twinDelayMs = 1720),
  Lamp(color = Color(0xffffc601), left = 51.7f, width = 0.5f, delayMs = 1390, twinLeft = 114f, twinDelayMs = 250),
  Lamp(color = Color(0xffffc601), left = 52.1f, width = 1.8f, delayMs = 540, twinLeft = 36f, twinDelayMs = 1200),
  Lamp(color = Color(0xff0078fe), left = 53.8f, width = 2.3f, delayMs = 460, twinLeft = 174f, twinDelayMs = 540),
  Lamp(color = Color(0xff0080ff), left = 57.2f, width = 2f, delayMs = 530, twinLeft = 84f, twinDelayMs = 1540),
  Lamp(color = Color(0xffffae01), left = 62.3f, width = 2.9f, delayMs = 1300, twinLeft = 107f, twinDelayMs = 1000),
  Lamp(color = Color(0xffff00bf), left = 65.8f, width = 1.7f, delayMs = 1820, twinLeft = 172f, twinDelayMs = 1520),
  Lamp(color = Color(0xffa601f4), left = 72.8f, width = 0.8f, delayMs = 1970, twinLeft = 31f, twinDelayMs = 1120),
  Lamp(color = Color(0xfff30b34), left = 74.3f, width = 2f, delayMs = 1990, twinLeft = 143f, twinDelayMs = 1540),
  Lamp(color = Color(0xffff00bf), left = 79.8f, width = 2f, delayMs = 780, twinLeft = 125f, twinDelayMs = 1380),
  Lamp(color = Color(0xff04fd8f), left = 78.2f, width = 2f, delayMs = 1230, twinLeft = 76f, twinDelayMs = 790),
  Lamp(color = Color(0xff01ffff), left = 78.5f, width = 2f, delayMs = 1610, twinLeft = 125f, twinDelayMs = 900),
  Lamp(color = Color(0xffa201ff), left = 85.3f, width = 1.1f, delayMs = 490, twinLeft = 138f, twinDelayMs = 1340),
  Lamp(color = Color(0xffec0014), left = 86.9f, width = 1.1f, delayMs = 220, twinLeft = 36f, twinDelayMs = 1150),
  Lamp(color = Color(0xff0078fe), left = 88.8f, width = 2f, delayMs = 1850, twinLeft = 14f, twinDelayMs = 1360),
  Lamp(color = Color(0xffff0036), left = 92.4f, width = 2.4f, delayMs = 1660, twinLeft = 71f, twinDelayMs = 1850),
  Lamp(color = Color(0xff06f98c), left = 96.2f, width = 2.1f, delayMs = 1030, twinLeft = 101f, twinDelayMs = 1760),
)
