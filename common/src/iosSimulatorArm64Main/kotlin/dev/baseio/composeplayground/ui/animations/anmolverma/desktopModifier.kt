package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.ui.Modifier

/** No-op: hover enter/exit is only wired up on desktop. */
actual fun Modifier.Companion.desktopModifier(
    enter: () -> Unit,
    exit: () -> Unit
): Modifier {
    return this
}
