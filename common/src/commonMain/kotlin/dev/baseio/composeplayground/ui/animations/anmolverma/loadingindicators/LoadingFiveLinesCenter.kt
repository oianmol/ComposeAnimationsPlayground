package dev.baseio.composeplayground.ui.animations.anmolverma.loadingindicators

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Five vertical bars that grow and shrink from the centre outwards, like an equalizer.
 *
 * Techniques: each bar owns a [rememberInfiniteTransition] with a reversing linear tween; the
 * outward ripple comes from giving each bar a different `StartOffset` based on its distance from
 * the middle bar.
 *
 * @param size maximum bar height in dp (bars oscillate between `size / 3` and `size`).
 * @param speed duration of one grow (or shrink) in seconds.
 */
@Composable
fun LoadingFiveLinesCenter(color: Color = Color.Black, size: Int = 50, speed: Double = 0.5) {
    val maxCounter = 5

    Row(Modifier.height(size.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(maxCounter) { index ->
            EachRect(size, index, color, speed)
            Spacer(modifier = Modifier.width(size.div(10).dp))
        }
    }
}

@Composable
private fun EachRect(
    size: Int,
    index: Int,
    color: Color,
    speed: Double
) {
    val timing = speed.times(1000)
    // Delay by distance from the centre bar (index 2): centre = 0, neighbours = 1/3, edges = 2/3
    // of the cycle, so the motion ripples outwards.
    val delay = when (index) {
        2 -> 0.0
        1, 3 -> timing / 3
        else -> (timing / 3) * 2
    }.toInt()
    val infiniteTransition = rememberInfiniteTransition()
    val height by infiniteTransition.animateFloat(
        initialValue = (size / 3).toFloat(),
        targetValue = size.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = timing.toInt(),
                easing = LinearEasing
            ), repeatMode = RepeatMode.Reverse,
            // A one-off start offset (rather than a per-cycle delay) keeps the bars in step.
            initialStartOffset = StartOffset(delay)
        )
    )

    Box(
        modifier = Modifier
            .height(height.dp)
            .width(6.dp)
            .background(color, shape = RoundedCornerShape(25))
    )
}
