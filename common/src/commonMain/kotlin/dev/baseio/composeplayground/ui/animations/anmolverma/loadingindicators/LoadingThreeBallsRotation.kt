package dev.baseio.composeplayground.ui.animations.anmolverma.loadingindicators

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * A row of three dots that spins continuously around its centre.
 *
 * Techniques: [rememberInfiniteTransition] with a linear tween. Only a half turn (0..180 degrees)
 * is animated and then restarted: because the row is symmetric, 180 degrees looks identical to
 * 0, so the loop is seamless.
 *
 * @param size dot diameter in dp.
 * @param speed base timing in seconds; one half turn takes `speed * 1.5` seconds.
 */
@Composable
fun LoadingThreeBallsRotation(color: Color = Color.Black, size: Int = 50, speed: Double = 0.5) {
    val timing = speed * 1.5

    val maxCounter = 3
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 180f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = timing.times(1000).toInt(), delayMillis = 0, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Row(
        Modifier.rotate(rotation),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        repeat(maxCounter) {
            Box(
                modifier = Modifier
                    .size(size.dp)
                    .background(color, shape = CircleShape)
            )
        }
    }
}
