package dev.baseio.composeplayground.ui.animations.anmolverma.googleio2022

/**
 * Platform-agnostic paint style for the multiplatform `Canvas.drawText` expect/actual.
 *
 * Entry names must match the platform enums (e.g. `org.jetbrains.skia.PaintMode`),
 * because the actual implementations map them with `valueOf(name)`.
 */
enum class PaintMode {
    STROKE, FILL
}

/**
 * Platform-agnostic stroke join for the multiplatform `Canvas.drawText` expect/actual.
 * Entry names must match the platform enums (mapped with `valueOf(name)`).
 */
enum class PaintStrokeJoin {
    ROUND
}
