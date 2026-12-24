package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private const val FLICKER_DURATION_MS = 300
private const val FLICKER_DELAY_MS = 100

/**
 * A flickering diya (oil lamp) flame for Diwali, ported from a CSS animation.
 *
 * The flame is built from a stack of blurred teardrop shapes (red-orange, orange, gold and white
 * layers, a small blue core and a black "mask" on top that carves the tip). The whole stack
 * flickers via a [rememberInfiniteTransition] driving [keyframes] for rotation and scale.
 *
 * Techniques: `rememberInfiniteTransition` + `keyframes`, `graphicsLayer` with a custom
 * `transformOrigin` (pivot at the bottom of the flame), and `BlurEffect` as a `renderEffect`.
 *
 * Inspired by https://codepen.io/oianmol/pen/oNyvZPx
 */
@Composable
fun DiwaliFlame() {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        FlickeringContainer(Modifier.align(Alignment.Center).offset(x = 30.dp)) {
            flames.forEach { flameInfo ->
                FlameLayer(
                    Modifier.offset(x = flameInfo.left, y = flameInfo.bottom ?: 0.dp),
                    flameInfo
                )
            }
        }
    }
}

/**
 * One blurred teardrop layer of the flame. The shape is a square with three rounded corners
 * (top-end left sharp) rotated by -45 degrees so the sharp corner points up, like a flame tip.
 */
@Composable
private fun FlameLayer(modifier: Modifier, flameInfo: FlameInfo) {
    Box(
        modifier
            .size(flameInfo.size)
            .graphicsLayer {
                rotationZ = -45f
                scaleX = 1.5f
                scaleY = 1.5f
                transformOrigin = TransformOrigin(0.5f, 1f)
                renderEffect = BlurEffect(flameInfo.blur, flameInfo.blur, TileMode.Decal)
            }
            .background(
                flameInfo.bg, RoundedCornerShape(
                    bottomEndPercent = 50,
                    bottomStartPercent = 50,
                    topStartPercent = 50
                )
            )
    )
}

@Composable
private fun FlickeringContainer(modifier: Modifier, child: @Composable BoxScope.() -> Unit) {
    val infinite = rememberInfiniteTransition()
    // Keyframe timestamps mirror the percentage stops (0%, 20%, ... 100%) of the original CSS animation.
    val flickerRotate by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = InfiniteRepeatableSpec(animation = keyframes {
            durationMillis = FLICKER_DURATION_MS
            delayMillis = FLICKER_DELAY_MS
            -1f at (durationMillis * 0f).roundToInt()
            1f at (durationMillis * 0.2f).roundToInt()
            -1f at (durationMillis * 0.4f).roundToInt()
            1f at (durationMillis * 0.6f).roundToInt()
            -2f at (durationMillis * 0.8f).roundToInt()
            1f at (durationMillis * 1f).roundToInt()
        }, repeatMode = RepeatMode.Reverse)
    )
    val flickerScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = InfiniteRepeatableSpec(animation = keyframes {
            durationMillis = FLICKER_DURATION_MS
            delayMillis = FLICKER_DELAY_MS
            1f at (durationMillis * 0f).roundToInt()
            1f at (durationMillis * 0.2f).roundToInt()
            1f at (durationMillis * 0.4f).roundToInt()
            1.04f at (durationMillis * 0.6f).roundToInt()
            0.92f at (durationMillis * 0.8f).roundToInt()
            1f at (durationMillis * 1f).roundToInt()
        }, repeatMode = RepeatMode.Reverse)
    )
    Box(
        modifier
            .size(60.dp)
            // Lambda form of graphicsLayer: the animated values are read in the draw phase,
            // so the flicker does not trigger a recomposition on every frame.
            .graphicsLayer {
                rotationZ = flickerRotate
                scaleX = flickerScale
                scaleY = flickerScale
                transformOrigin = TransformOrigin(0.5f, 1f)
            }
    ) {
        child()
    }
}

/**
 * Describes one layer of the flame.
 *
 * @param left horizontal offset of the layer.
 * @param bottom vertical offset of the layer, applied as a y offset (positive moves it down).
 * @param blur blur radius in pixels, mirroring the CSS `blur()` value of the original pen.
 */
data class FlameInfo(
    val left: Dp,
    val bottom: Dp? = null,
    val size: Dp,
    val bg: Color,
    val blur: Float,
)

/** Layers drawn bottom-to-top; later layers are drawn over earlier ones. */
private val flames = listOf(
    FlameInfo(left = 5.dp, size = 50.dp, bg = Color(0xffFF4500), blur = 5f), // red orange
    FlameInfo(left = 5.dp, bottom = 12.dp, size = 40.dp, bg = Color(0xffFFA500), blur = 9f), // orange
    FlameInfo(left = 5.dp, bottom = 24.dp, size = 30.dp, bg = Color(0xffFFD700), blur = 9f), // gold
    FlameInfo(left = 5.dp, bottom = 24.dp, size = 30.dp, bg = Color(0xffFFFFFF), blur = 9f), // white
    FlameInfo(left = 5.dp, bottom = 55.dp, size = 10.dp, bg = Color(0xff6A5ACD), blur = 15f), // blue core
    // Black layer (same color as the background) drawn over the others to mask part of the glow.
    FlameInfo(left = 5.dp, bottom = 70.dp, size = 40.dp, bg = Color(0xff000000), blur = 15f),
)
