package dev.baseio.composeplayground.ui.animations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Slider
import androidx.compose.material.SliderDefaults
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.baseio.composeplayground.contributors.AnmolVerma
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.CssEaseIn
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.CssEaseInOut
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.NetflixWordmark
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.WORD_CENTER
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.WORD_WIDTH
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.drawWordCurve
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.EffectBrush
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.EffectLumieres
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.NetflixRed
import dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim.cssProgress

/** Size of the logo box: 300 CSS px in the original, so 300dp, shrunk to fit small screens. */
private val LOGO_SIZE = 300.dp

/** `zoom-in` scales the logo 15x. */
private const val ZOOM_END_SCALE = 15f

/** helper-3's shadow where it meets the diagonal's edge. */
private val Shadow = Color(0f, 0f, 0f, 0.1f)

/** Each letter of the wordmark starts writing this long after the previous one. */
private const val LETTER_STAGGER_MS = 140

/** Time to write one stroke of a letter. */
private const val STROKE_MS = 200

/** The letters slide into the N while the camera moves onto it. */
private const val MERGE_START_MS = 1700
private const val MERGE_MS = 1000

/** The CSS intro starts once the wordmark has merged into the N. */
private const val INTRO_START_MS = MERGE_START_MS + MERGE_MS

/** Length of the CSS intro: the last lamp twin ends at ~7.35s. */
private const val INTRO_MS = 7400

/** Wordmark, merge, then the CSS intro. */
private const val TIMELINE_END_MS = (INTRO_START_MS + INTRO_MS).toFloat()

/** The wordmark never gets bigger than half the N's final size. */
private const val MAX_WORD_SCALE = 0.5f

/** One step of the frame buttons: a 60fps frame. */
private const val FRAME_MS = 1000f / 60f

/** Playback speeds the speed button cycles through. */
private val SPEEDS = listOf(1f, 0.5f, 0.25f)

/**
 * Netflix intro: the "NETFLIX" wordmark is written stroke by stroke, then its letters slide
 * into the N and fade while the camera moves onto the N. After that, Claudio Bonfati's
 * pure-CSS N intro plays. Playback controls (play/pause, seek, frame step, speed) let you
 * inspect it frame by frame.
 *
 * The wordmark ([NetflixWordmark]) writes each letter's strokes in turn, as the Netflix
 * Splash demo does, and the N writes its own three pieces (left stem up, diagonal down,
 * right stem up). Black ellipses give the word Netflix's curved edges.
 *
 * The N intro follows the original stylesheet's selectors and keyframes:
 * - The N is three letter pieces ("helpers"): the stems are rotated 180° and the diagonal
 *   -19.5°. Each holds a brush that wipes the stroke away (`brush-moving`), and they are
 *   staggered by their `animation-delay`.
 * - The left stem's translucent red fill fades (`fading-lumieres-box`) to reveal coloured
 *   light strips (`effect-lumieres`) that streak sideways.
 * - The whole logo zooms 15x into the left stem (`zoom-in`, ease-in, origin 30% center).
 * - A black ellipse (`netflixintro::before`) gives the N its curved bottom edge.
 *
 * Techniques: the whole intro is a pure function of one timeline position, so it can be
 * played, paused or seeked. A `withFrameNanos` loop advances the position while playing.
 * It is read only in `graphicsLayer` and `drawWithCache` lambdas, so frames redraw without
 * recomposing. Drawing uses DrawScope transforms (translate/rotate/scale about a pivot),
 * clipping, gradients and an alpha layer.
 *
 * Inspiration
 * https://dev.to/claudiobonfati/netflix-intro-animation-pure-css-1m0c
 */
@Composable
fun NetflixIntroAnimation() {
  var timeMs by remember { mutableStateOf(0f) }
  var playing by remember { mutableStateOf(true) }
  var speed by remember { mutableStateOf(SPEEDS.first()) }

  LaunchedEffect(playing, speed) {
    if (!playing) return@LaunchedEffect
    if (timeMs >= TIMELINE_END_MS) timeMs = 0f
    var last = withFrameNanos { it }
    while (timeMs < TIMELINE_END_MS) {
      withFrameNanos { now ->
        timeMs = (timeMs + (now - last) / 1_000_000f * speed).coerceAtMost(TIMELINE_END_MS)
        last = now
      }
    }
    playing = false
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black)
      // The zoom draws far outside the logo box; keep it on this page.
      .clipToBounds()
  ) {
    Column(Modifier.fillMaxSize()) {
      // The logo gets the space above the controls; its zoom still fills the whole page.
      BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        val side = minOf(LOGO_SIZE, maxWidth, maxHeight)
        // Fit the whole word on screen while it is being written.
        val wordScale = minOf(MAX_WORD_SCALE, (maxWidth * 0.88f) / (side * (WORD_WIDTH / 300f)))
        NetflixIntro(
          timeMs = { timeMs.toLong() },
          wordScale = wordScale,
          modifier = Modifier.size(side),
        )
      }

      PlaybackControls(
        timeMs = { timeMs },
        playing = playing,
        speed = speed,
        onPlayPause = { playing = !playing },
        onSeek = { position ->
          playing = false
          timeMs = position.coerceIn(0f, TIMELINE_END_MS)
        },
        onSpeed = { speed = SPEEDS[(SPEEDS.indexOf(speed) + 1) % SPEEDS.size] },
        modifier = Modifier
          .align(Alignment.CenterHorizontally)
          .padding(horizontal = 16.dp)
          .widthIn(max = 520.dp),
      )
      AnmolVerma(
        Modifier
          .align(Alignment.End)
          .padding(24.dp)
      )
    }
  }
}

/**
 * The animated logo box (`netflixintro[letter=N]`) at timeline position [timeMs]. The
 * wordmark draws outside the box, at [wordScale] of the N's final size.
 * See [NetflixIntroAnimation].
 */
@Composable
fun NetflixIntro(timeMs: () -> Long, wordScale: Float, modifier: Modifier = Modifier) {
  Spacer(
    modifier
      .graphicsLayer {
        val introTime = timeMs() - INTRO_START_MS
        val zoom = 1f + (ZOOM_END_SCALE - 1f) * cssProgress(introTime, 500, 3500, CssEaseIn)
        scaleX = zoom
        scaleY = zoom
        transformOrigin = TransformOrigin(0.3f, 0.5f)
      }
      .drawWithCache {
        val intro = IntroScene(size)
        onDrawBehind { intro.draw(this, timeMs(), wordScale) }
      }
  )
}

/** Everything in the logo box: the wordmark, the merge into the N, then the N intro. */
private class IntroScene(size: Size) {
  private val unit = size.width / 300f
  private val letterN = LetterN(size)
  private val wordmark = NetflixWordmark(unit)
  private val nWritten = FloatArray(3)

  /** Start of stroke [stroke] of letter [letter] (0 is the N). */
  private fun strokeStart(letter: Int, stroke: Int) = letter * LETTER_STAGGER_MS + stroke * STROKE_MS

  private val etflixProgress: (Int, Int) -> Float = { letter, stroke -> written(letter + 1, stroke) }
  private var time = 0L

  private fun written(letter: Int, stroke: Int) =
    cssProgress(time, strokeStart(letter, stroke), STROKE_MS)

  fun draw(scope: DrawScope, t: Long, wordScale: Float) = with(scope) {
    time = t
    if (t >= INTRO_START_MS) {
      letterN.draw(this, t - INTRO_START_MS)
      return@with
    }

    // Camera: from the whole word at wordScale to the N at 1x, centred in the box.
    val merge = cssProgress(t, MERGE_START_MS, MERGE_MS, CssEaseInOut)
    val scale = wordScale + (1f - wordScale) * merge
    val centerX = (WORD_CENTER + (150f - WORD_CENTER) * merge) * unit
    val half = 150f * unit
    withTransform({
      translate(half, half)
      scale(scale, scale, pivot = Offset.Zero)
      translate(-centerX, -half)
    }) {
      // Letters slide behind the N and are gone a little before the camera settles.
      wordmark.draw(
        this,
        strokeProgress = etflixProgress,
        slide = merge,
        alpha = 1f - cssProgress(t, MERGE_START_MS, MERGE_MS * 7 / 10),
      )
      for (i in 0 until 3) nWritten[i] = written(0, i)
      letterN.draw(this, 0L, nWritten)
      drawWordCurve(unit, alpha = 1f - merge)
    }
  }
}

/**
 * Play/pause, frame step, speed and a seek bar for the intro's timeline. [timeMs] is read
 * here, so only this bar recomposes while the animation plays.
 */
@Composable
private fun PlaybackControls(
  timeMs: () -> Float,
  playing: Boolean,
  speed: Float,
  onPlayPause: () -> Unit,
  onSeek: (Float) -> Unit,
  onSpeed: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val time = timeMs()
  val buttonColors = ButtonDefaults.textButtonColors(contentColor = Color.White)

  Column(
    modifier
      .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
      .padding(horizontal = 12.dp, vertical = 4.dp)
  ) {
    Slider(
      value = time,
      onValueChange = onSeek,
      valueRange = 0f..TIMELINE_END_MS,
      colors = SliderDefaults.colors(
        thumbColor = NetflixRed,
        activeTrackColor = NetflixRed,
        inactiveTrackColor = Color.White.copy(alpha = 0.3f),
      ),
    )
    Row(
      Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      TextButton(onClick = { onSeek(time - FRAME_MS) }, colors = buttonColors) { Text("◀") }
      TextButton(onClick = onPlayPause, colors = buttonColors) {
        Text(
          when {
            playing -> "Pause"
            time >= TIMELINE_END_MS -> "Replay"
            else -> "Play"
          }
        )
      }
      TextButton(onClick = { onSeek(time + FRAME_MS) }, colors = buttonColors) { Text("▶") }
      TextButton(onClick = onSpeed, colors = buttonColors) { Text("${formatSpeed(speed)}×") }
      Text(
        "${formatSeconds(time)} / ${formatSeconds(TIMELINE_END_MS)}",
        color = Color.White.copy(alpha = 0.8f),
        fontSize = 12.sp,
        maxLines = 1,
        softWrap = false,
      )
    }
  }
}

/** 1234.5 ms -> "1.23s" (no String.format in common code). */
private fun formatSeconds(ms: Float): String {
  val hundredths = (ms / 10f).toInt()
  return "${hundredths / 100}.${(hundredths % 100).toString().padStart(2, '0')}s"
}

private fun formatSpeed(speed: Float): String =
  if (speed == speed.toInt().toFloat()) speed.toInt().toString() else speed.toString()


/** A positioned, rotated letter piece (`.helper-N`). Rotation is about its centre. */
private class Helper(
  val left: Float,
  val top: Float,
  val size: Size,
  val rotation: Float,
  val clip: Boolean,
  /** Fractions of its height, from its local top, that writing it goes between. */
  val writeFrom: Float = 0f,
  val writeTo: Float = 1f,
)

/** Geometry of `netflixintro[letter=N]` for a logo box of [size]. */
private class LetterN(size: Size) {
  private val w = size.width
  private val h = size.height
  private val unit = w / 300f

  // Left stem; not clipped, so its lights can spread across the logo.
  private val helper1 = Helper(0.224f * w, 0f, Size(0.195f * w, h), 180f, clip = false)

  // Right stem.
  private val helper2 = Helper(0.578f * w, 0f, Size(0.195f * w, h), 180f, clip = true)

  // Diagonal. Only its middle two thirds are inside the box, so that is the part written.
  private val helper3 = Helper(
    0.405f * w, -0.25f * h, Size(0.19f * w, 1.5f * h), -19.5f, clip = true,
    writeFrom = 1f / 6f, writeTo = 5f / 6f,
  )

  // helper-1's bristles hang lower and longer (bottom: 0; height: 40%).
  private val brush1 = EffectBrush(helper1.size, unit, furTop = 0.6f, furBottom = 1f)
  private val brush2 = EffectBrush(helper2.size, unit)
  private val brush3 = EffectBrush(helper3.size, unit)
  private val lumieres = EffectLumieres(helper1.size, unit)

  // netflixintro::before: width 150%, height 30%, left -25%, bottom -27%.
  private val curveTopLeft = Offset(-0.25f * w, 0.97f * h)
  private val curveSize = Size(1.5f * w, 0.3f * h)

  /**
   * Draws the N at intro time [t], clipped to its box (`overflow: hidden`). [written], if
   * given, is how much of the left stem, diagonal and right stem has been written (0..1).
   */
  fun draw(scope: DrawScope, t: Long, written: FloatArray? = null) = with(scope) {
    clipRect(0f, 0f, w, h) {
      inHelper(helper1, written?.get(0) ?: 1f) {
        val fill = 0.5f * (1f - cssProgress(t, 600, 2000))
        drawRect(NetflixRed.copy(alpha = fill), size = helper1.size)
        brush1.draw(this, cssProgress(t, 1200, 2500))
        lumieres.draw(this, t, opacity = cssProgress(t, 1600, 2000))
      }
      inHelper(helper2, written?.get(2) ?: 1f) { brush2.draw(this, cssProgress(t, 500, 2000)) }
      inHelper(helper3, written?.get(1) ?: 1f, beforeClip = { drawDiagonalShadow() }) {
        brush3.draw(this, cssProgress(t, 800, 2000))
      }
      drawOval(Color.Black, topLeft = curveTopLeft, size = curveSize)
    }
  }

  // helper-3's box-shadow (0 0 35px -12px rgba(0, 0, 0, .4)) darkens the stems along the
  // diagonal's edges. Only its sides show inside the logo.
  private val shadowWidth = 23f * unit
  private val leftShadow = Brush.horizontalGradient(
    0f to Color.Transparent, 1f to Shadow, startX = -shadowWidth, endX = 0f
  )
  private val rightShadow = Brush.horizontalGradient(
    0f to Shadow, 1f to Color.Transparent,
    startX = helper3.size.width, endX = helper3.size.width + shadowWidth,
  )

  private fun DrawScope.drawDiagonalShadow() {
    val shadowSize = Size(shadowWidth, helper3.size.height)
    drawRect(leftShadow, Offset(-shadowWidth, 0f), shadowSize)
    drawRect(rightShadow, Offset(helper3.size.width, 0f), shadowSize)
  }

  /**
   * Draws [block] in [helper]'s coordinates, clipped to it if `overflow: hidden`.
   * [beforeClip] draws there first, unclipped. While [written] < 1 only that much of the
   * piece is shown, measured along its length from its local top.
   */
  private inline fun DrawScope.inHelper(
    helper: Helper,
    written: Float,
    beforeClip: DrawScope.() -> Unit = {},
    crossinline block: DrawScope.() -> Unit,
  ) {
    if (written <= 0f) return
    withTransform({
      translate(helper.left, helper.top)
      rotate(helper.rotation, pivot = Offset(helper.size.width / 2f, helper.size.height / 2f))
      if (written < 1f) {
        val reach = helper.writeFrom + (helper.writeTo - helper.writeFrom) * written
        val width = helper.size.width
        clipRect(-width * 2f, 0f, width * 3f, helper.size.height * reach)
      }
    }) {
      beforeClip()
      if (helper.clip) clipRect(0f, 0f, helper.size.width, helper.size.height) { block() }
      else block()
    }
  }
}
