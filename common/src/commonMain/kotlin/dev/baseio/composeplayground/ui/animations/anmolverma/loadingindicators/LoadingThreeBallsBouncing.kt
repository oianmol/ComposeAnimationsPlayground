package dev.baseio.composeplayground.ui.animations.anmolverma.loadingindicators

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Three dots that hop up one after another, like a wave passing through them.
 *
 * Techniques: a [LaunchedEffect] ticker selects the active dot; each dot animates a vertical
 * [offset] with [animateFloatAsState]. The tween lasts two ticks, so a dot is still settling
 * while the next one starts rising, which smooths the wave.
 *
 * @param size dot diameter in dp; the hop distance is `size / 10` dp each way.
 * @param speed base timing in seconds; the active dot advances every `speed / 2` seconds.
 */
@Composable
fun LoadingThreeBallsBouncing(color: Color = Color.Black, size: Int = 50, speed: Double = 0.5) {
    val maxCounter = 3
    var counter by remember {
        mutableStateOf(0)
    }
    val timing = speed / 2

    // Runs in the effect's scope so it is cancelled/restarted when `speed` changes.
    LaunchedEffect(key1 = speed) {
        while (true) {
            delay(timing.times(1000).toLong())
            counter = (counter + 1) % maxCounter
        }
    }

    Row(Modifier, verticalAlignment = Alignment.CenterVertically) {
        repeat(maxCounter) { index ->
            EachCircle(size, counter, index, color, timing)
        }
    }
}

@Composable
private fun EachCircle(
    size: Int,
    counter: Int,
    index: Int,
    color: Color,
    timing: Double
) {
    val offsetY by animateFloatAsState(
        targetValue = ((if (counter == index) (-size / 10) else size / 10).toFloat()),
        animationSpec = tween(durationMillis = (timing.times(1000) * 2).toInt())
    )
    Box(
        modifier = Modifier
            .size(size.dp)
            .offset(y = offsetY.dp)
            .background(color, shape = CircleShape)
    )
}
