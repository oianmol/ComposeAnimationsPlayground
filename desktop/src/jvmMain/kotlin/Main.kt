// Copyright 2000-2021 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.baseio.common.App
import dev.baseio.common.WindowInfo


fun main() = application {
    val windowState = rememberWindowState(size = DpSize(1024.dp,768.dp))

    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "Compose Animations Playground"
    ) {
        // windowState.size is snapshot state, so App recomposes with the new size on resize.
        App(WindowInfo(windowState.size.width, windowState.size.height))
    }
}
