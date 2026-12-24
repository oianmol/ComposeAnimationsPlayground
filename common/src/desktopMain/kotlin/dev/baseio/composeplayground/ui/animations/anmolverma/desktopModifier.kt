package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent

/** Adds mouse hover enter/exit callbacks (Compose for Desktop pointer events). */
@OptIn(ExperimentalComposeUiApi::class)
actual fun Modifier.Companion.desktopModifier(enter: () -> Unit, exit: () -> Unit): Modifier {
    return this.then(onPointerEvent(PointerEventType.Enter) {
        enter()
    }.then(onPointerEvent(PointerEventType.Exit) {
        exit()
    }))
}
