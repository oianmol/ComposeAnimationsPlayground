package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.NativePaint
import dev.baseio.composeplayground.ui.animations.anmolverma.googleio2022.PaintMode
import dev.baseio.composeplayground.ui.animations.anmolverma.googleio2022.PaintStrokeJoin

/**
 * Draws [it] at ([x], [y]) on the platform's native canvas, since Compose 1.2 commonMain has no
 * multiplatform text-on-Canvas API. [y] is the text baseline. [paint] is configured in place
 * with [style] (fill/stroke) and, if given, [strokeJoin]; [textSize] is in pixels.
 */
expect fun Canvas.drawText(
    it: String,
    x: Float,
    y: Float,
    paint: NativePaint,
    textSize: Float,
    style: PaintMode,
    strokeJoin: PaintStrokeJoin? = null
)
