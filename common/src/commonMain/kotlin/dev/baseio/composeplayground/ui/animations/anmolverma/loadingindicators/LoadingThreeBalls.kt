package dev.baseio.composeplayground.ui.animations.anmolverma.loadingindicators

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Three dots where one at a time grows to full size while the others sit at half scale,
 * cycling left to right.
 *
 * Techniques: a [LaunchedEffect] ticker advances an index, and each dot animates its scale with
 * [animateFloatAsState] when it becomes (or stops being) the active one.
 *
 * @param size dot diameter in dp.
 * @param speed seconds each dot stays active.
 */
@Composable
fun LoadingThreeBalls(color: Color = Color.Black, size: Int = 50, speed: Double = 0.5) {
    val maxCounter = 3
    var counter by remember {
        mutableStateOf(0)
    }

    // Runs in the effect's scope so it is cancelled/restarted when `speed` changes.
    LaunchedEffect(key1 = speed) {
        while (true) {
            delay(speed.times(1000).toLong())
            counter = (counter + 1) % maxCounter
        }
    }

    Row(Modifier, verticalAlignment = Alignment.CenterVertically) {
        repeat(maxCounter) { index ->
            EachCircle(size, counter, index, color)
        }
    }
}

@Composable
private fun EachCircle(
    size: Int,
    counter: Int,
    index: Int,
    color: Color
) {
    val scale by animateFloatAsState(targetValue = if (counter == index) 1f else 0.5f)

    Box(
        modifier = Modifier
            .size(size.dp)
            .scale(scale)
            .background(color, shape = CircleShape)
    )
}
