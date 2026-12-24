package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.baseio.composeplayground.ui.theme.Typography
import kotlinx.coroutines.delay


val loaderYellow = Color(226, 179, 75)
val loaderPinkish = Color(206, 54, 92)
val loaderBluish = Color(100, 193, 234)
val loaderGreen = Color(91, 178, 128)
val slackWhite = Color(255, 255, 255)
private val slackAubergine = Color(0xff411540)

/** How long the expanded logo + wordmark stays on screen before collapsing. */
private const val SLACK_HOLD_EXPANDED_MS = 700L

/** How long the collapsed logo stays on screen before expanding again. */
private const val SLACK_HOLD_COLLAPSED_MS = 800L

/**
 * Slack loader: the four-colour hashtag logo spins a full turn while sliding left, each arm
 * stretches from a dot into a pill and "drops" a rounded petal, and the "slack" wordmark fades
 * in letter by letter. Then everything reverses, forever.
 *
 * Techniques:
 * - A single boolean state toggled from an infinite [LaunchedEffect] loop drives everything.
 * - [animateFloatAsState] / [animateDpAsState] for rotation, offset, pill width and alpha.
 * - [keyframes] with per-arm `delayMillis` for the overshooting (1.3x) petal scale.
 * - Staggered `tween(delayMillis = ...)` for the letter-by-letter text reveal.
 */
@Composable
fun SlackAnimation() {
  var isStartAnimation by remember {
    mutableStateOf(false)
  }

  // Rotates from 360 to 0 degrees (one full turn) while moving left, and back.
  val animatedRotateLogo by animateFloatAsState(
    targetValue = if (isStartAnimation) 0f else 360f,
    tween(durationMillis = SlackAnimSpec.ANIM_DURATION)
  )

  val animatedMoveLogo by animateDpAsState(
    targetValue = if (isStartAnimation) (-120).dp else 0.dp,
    tween(SlackAnimSpec.ANIM_DURATION)
  )

  // Loops forever; cancelled automatically when SlackAnimation leaves the composition.
  LaunchedEffect(Unit) {
    while (true) {
      isStartAnimation = true
      delay(SlackAnimSpec.ANIM_DURATION + SLACK_HOLD_EXPANDED_MS)
      isStartAnimation = false
      delay(SlackAnimSpec.ANIM_DURATION + SLACK_HOLD_COLLAPSED_MS)
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize().background(slackAubergine)
  ) {

    SKTextLoader(Modifier.align(Alignment.Center), isStartAnimation)

    SKFourColorLoader(
      Modifier.align(Alignment.Center),
      animatedRotateLogo,
      animatedMoveLogo,
      isStartAnimation
    )

  }

}

@Composable
private fun SKFourColorLoader(
  modifier: Modifier,
  animatedRotateLogo: Float,
  animatedMoveLogo: Dp,
  isStartAnimation: Boolean
) {

  Box(
    modifier = modifier
      .offset(x = animatedMoveLogo)
      .rotate(animatedRotateLogo)
      .scale(1.3f)
  ) {

    SlackAnimSpec.blocks.forEach { block ->
      CircularRectBlock(
        block, isStartAnimation
      )
    }
  }
}


/**
 * One arm of the Slack logo: a rounded pill ([rectBlockWidth] x [rectBlockHeight] when
 * expanded, a circle when collapsed) plus a "droplet" petal of [dropSize].
 */
data class CircularRectBlockData(
  val rectBlockWidth: Dp = 32.dp,
  val rectBlockHeight: Dp = 8.dp,
  val roundedCornerPercentage: Int = 30,
  val color: Color,
  /** Rotation of the pill in degrees. */
  val rotation: Int,
  val offsetX: Dp = 0.dp,
  val offsetY: Dp = 0.dp,
  val dropX: Dp = 0.dp,
  val dropY: Dp = 0.dp,
  /** Rotation of the droplet in degrees (an extra 180 is added when drawing). */
  val dropRotation: Int,
  val dropSize: Dp = 16.dp,
  /** Start delay of this arm's droplet scale animation, staggering the four arms. */
  val dropScaleDelay: Int
)


@Composable
private fun CircularRectBlock(block: CircularRectBlockData, isExpanded: Boolean) {
  val dropScale by animateFloatAsState(
    targetValue = if (isExpanded) 1f else 0f,
    SlackAnimSpec.dropSizeKeyFrames(block.dropScaleDelay, isExpanded)
  )

  // Collapsed width == height, so the pill becomes a circle.
  val animatedWidth by animateDpAsState(
    targetValue = if (isExpanded) block.rectBlockWidth else block.rectBlockHeight,
    tween(durationMillis = SlackAnimSpec.ANIM_DURATION.times(2))
  )


  Droplet(block, dropScale)

  Block(block, animatedWidth)
}

@Composable
private fun Block(
  block: CircularRectBlockData,
  animatedWidth: Dp
) {
  Box(
    modifier = Modifier
      .offset(block.offsetX, block.offsetY)
      .rotate(block.rotation.toFloat())
      .width(animatedWidth)
      .height(block.rectBlockHeight)
      .background(block.color, RoundedCornerShape(block.roundedCornerPercentage))
  )
}

@Composable
private fun Droplet(block: CircularRectBlockData, scale: Float) {
  // A square with three rounded corners and one sharp corner looks like a petal/droplet.
  Box(
    Modifier
      .offset(block.dropX, block.dropY)
      .rotate(block.dropRotation.plus(180f))
      .size(block.dropSize)
      .scale(scale)
      .background(
        block.color,
        RoundedCornerShape(
          topStartPercent = block.roundedCornerPercentage,
          topEndPercent = block.roundedCornerPercentage,
          bottomStartPercent = block.roundedCornerPercentage, bottomEndPercent = 0
        )
      )
  )
}

@Composable
private fun SKTextLoader(modifier: Modifier, isStartAnimation: Boolean) {
  Box(
    modifier = modifier.offset(x = 40.dp)
  ) {
    // Delays decrease left to right, so on a fade-in the letters appear from "k" back to "s".
    Row {
      AnimatedLetter("s", isStartAnimation, delay = SlackAnimSpec.ANIM_DURATION.times(0.6).toInt())
      AnimatedLetter("l", isStartAnimation, delay = SlackAnimSpec.ANIM_DURATION.times(0.3).toInt())
      AnimatedLetter("a", isStartAnimation, delay = SlackAnimSpec.ANIM_DURATION.times(0.2).toInt())
      AnimatedLetter("c", isStartAnimation, delay = SlackAnimSpec.ANIM_DURATION.times(0.1).toInt())
      AnimatedLetter("k", isStartAnimation, delay = 0)
    }
  }
}

@Composable
private fun AnimatedLetter(letter: String, isVisible: Boolean, delay: Int) {
  val animatedAlpha by animateFloatAsState(
    targetValue = if (isVisible) 1f else 0f,
    tween(durationMillis = SlackAnimSpec.ANIM_DURATION.div(2), delayMillis = delay)
  )
  Text(
    text = letter,
    fontWeight = FontWeight.Bold,
    style = slackTextStyle(),
    modifier = Modifier.alpha(animatedAlpha)
  )
}

@Composable
private fun slackTextStyle() = Typography.h2.copy(
  color = slackWhite, letterSpacing = 4.sp
)

object SlackAnimSpec {
  const val ANIM_DURATION = 1500

  /** Droplet scale with a 1.3x overshoot at the midpoint; grows when expanding, shrinks otherwise. */
  fun dropSizeKeyFrames(scaleDelay: Int, isExpanding: Boolean): AnimationSpec<Float> {
    if (isExpanding) {
      return keyframes {
        durationMillis = ANIM_DURATION
        delayMillis = scaleDelay
        0f at 0 with LinearEasing
        1.3f at ANIM_DURATION.div(2) with LinearEasing
        1f at ANIM_DURATION with LinearEasing
      }
    } else {
      return keyframes {
        durationMillis = ANIM_DURATION
        delayMillis = scaleDelay
        1f at 0 with LinearEasing
        1.3f at ANIM_DURATION.div(2) with LinearEasing
        0f at ANIM_DURATION with LinearEasing
      }
    }
  }

  /** The four arms of the logo, one per brand colour. */
  val blocks: List<CircularRectBlockData> = mutableListOf<CircularRectBlockData>().apply {

    add(
      CircularRectBlockData(
        rectBlockWidth = 34.dp,
        rectBlockHeight = 16.dp,
        roundedCornerPercentage = 50,
        color = loaderYellow,
        rotation = 0,
        offsetY = 10.dp,
        offsetX = 16.dp,
        dropY = 32.dp,
        dropX = 16.dp,
        dropRotation = 0, dropScaleDelay = 300
      )
    )

    add(
      CircularRectBlockData(
        rectBlockWidth = 34.dp,
        rectBlockHeight = 16.dp,
        roundedCornerPercentage = 50,
        color = loaderPinkish,
        rotation = 90,
        offsetX = (-14).dp,
        offsetY = 20.dp,
        dropX = (-24).dp,
        dropY = (10).dp,
        dropRotation = 90, dropScaleDelay = 200
      )
    )
    add(
      CircularRectBlockData(
        rectBlockWidth = 34.dp,
        rectBlockHeight = 16.dp,
        roundedCornerPercentage = 50,
        color = loaderBluish,
        rotation = 180,
        offsetX = (-24).dp,
        offsetY = (-12).dp,
        dropX = (-10).dp,
        dropY = (-36).dp,
        dropRotation = 180, dropScaleDelay = 0
      )
    )

    add(
      CircularRectBlockData(
        rectBlockWidth = 34.dp,
        rectBlockHeight = 16.dp,
        roundedCornerPercentage = 50,
        color = loaderGreen,
        rotation = 270,
        offsetX = 6.dp,
        offsetY = (-24).dp,
        dropX = (36).dp,
        dropY = (-16).dp,
        dropRotation = 270, dropScaleDelay = 100
      )
    )
  }
}