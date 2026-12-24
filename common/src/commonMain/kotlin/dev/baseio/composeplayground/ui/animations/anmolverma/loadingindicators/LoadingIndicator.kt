package dev.baseio.composeplayground.ui.animations.anmolverma.loadingindicators

import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Single entry point that renders one of the loading indicators by [LoadingAnimation] type,
 * mirroring the API of SwiftfulLoadingIndicators' `LoadingIndicator`.
 *
 * Only the animations in [implementedLoadingAnimations] draw anything; the remaining enum values
 * are ports that have not been written yet and render nothing.
 *
 * @param size base size in dp (see [Size]).
 * @param speed base timing in seconds (see [Speed]); each indicator scales it differently.
 */
@Composable
fun LoadingIndicator(
    animation: LoadingAnimation,
    size: Int,
    speed: Double,
    color: Color = MaterialTheme.colors.onBackground
) {
    when (animation) {
        LoadingAnimation.threeBalls -> LoadingThreeBalls(color = color, size = size, speed = speed)
        LoadingAnimation.threeBallsRotation -> LoadingThreeBallsRotation(
            color = color,
            size = size,
            speed = speed
        )
        LoadingAnimation.threeBallsBouncing -> LoadingThreeBallsBouncing(
            color = color,
            size = size,
            speed = speed
        )
        LoadingAnimation.pulse -> LoadingPulse(color = color, size = size, speed = speed)
        LoadingAnimation.fiveLines -> LoadingFiveLines(color = color, size = size, speed = speed)
        LoadingAnimation.fiveLinesCenter -> LoadingFiveLinesCenter(
            color = color,
            size = size,
            speed = speed
        )
        // Not ported yet: threeBallsTriangle, fiveLinesWave, fiveLinesPulse, pulseOutline,
        // pulseOutlineRepeater, circleTrim, circleRunner, circleBlinks, circleBars, doubleHelix,
        // bar, barStripes, text, heart.
        else -> {}
    }
}

/** The [LoadingAnimation] values that [LoadingIndicator] can actually render. */
val implementedLoadingAnimations: List<LoadingAnimation> = listOf(
    LoadingAnimation.threeBalls,
    LoadingAnimation.threeBallsRotation,
    LoadingAnimation.threeBallsBouncing,
    LoadingAnimation.fiveLines,
    LoadingAnimation.fiveLinesCenter,
    LoadingAnimation.pulse,
)

enum class LoadingAnimation {
    threeBalls,
    threeBallsRotation,
    threeBallsBouncing,
    threeBallsTriangle,
    fiveLines,
    fiveLinesWave,
    fiveLinesCenter,
    fiveLinesPulse,
    pulse,
    pulseOutline,
    pulseOutlineRepeater,
    circleTrim,
    circleRunner,
    circleBlinks,
    circleBars,
    doubleHelix,
    bar,
    barStripes,
    text,
    heart
}

/** Preset timings, in seconds, passed as `speed` to the indicators. */
enum class Speed(val factor: Double) {
    slow(1.0),
    normal(0.5),
    fast(0.25)
}

/** Preset sizes, in dp, passed as `size` to the indicators. */
enum class Size(val factor: Int) {
    small(25),
    medium(50),
    large(100),
}
