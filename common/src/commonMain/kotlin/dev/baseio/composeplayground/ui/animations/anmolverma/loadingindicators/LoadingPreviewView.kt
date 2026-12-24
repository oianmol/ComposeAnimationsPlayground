package dev.baseio.composeplayground.ui.animations.anmolverma.loadingindicators

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.baseio.composeplayground.ui.theme.Typography

/**
 * Scrollable catalogue of the loading indicators: every implemented [LoadingAnimation] is shown
 * at each [Size] and each [Speed].
 *
 * A Compose Multiplatform port of SwiftUI loading indicators, built only from simple layout
 * primitives (Row/Box), `animateFloatAsState`, `rememberInfiniteTransition` and
 * `LaunchedEffect` tickers.
 *
 * Inspired by https://github.com/SwiftfulThinking/SwiftfulLoadingIndicators/blob/main/Sources/SwiftfulLoadingIndicators/LoadingPreviewView.swift
 */
@Composable
fun LoadingPreviewView(modifier: Modifier = Modifier) {
    val textColor = MaterialTheme.colors.onBackground
    Column(
        modifier.background(MaterialTheme.colors.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        implementedLoadingAnimations.forEach { loadingAnim ->
            Column(
                Modifier.padding(12.dp)
            ) {
                Text(
                    text = loadingAnim.toString(),
                    style = Typography.h6.copy(fontWeight = FontWeight.Bold, color = textColor)
                )
                Column {
                    Text(
                        text = "Sizes",
                        style = Typography.subtitle1.copy(fontWeight = FontWeight.Bold, color = textColor)
                    )
                    Size.values().forEach { size ->
                        Column(
                            Modifier
                                .border(1.dp, textColor)
                                .padding(8.dp)
                        ) {
                            LoadingIndicator(loadingAnim, size.factor, Speed.normal.factor)
                            Text(size.toString(), style = Typography.caption.copy(color = textColor))
                        }
                    }
                }
                Divider(Modifier.padding(vertical = 12.dp))
                Text(
                    text = "Speeds",
                    style = Typography.subtitle1.copy(fontWeight = FontWeight.Bold, color = textColor)
                )
                Speed.values().forEach { speed ->
                    Column(
                        Modifier
                            .border(1.dp, textColor)
                            .padding(8.dp)
                    ) {
                        LoadingIndicator(loadingAnim, Size.medium.factor, speed.factor)
                        Text(speed.toString(), style = Typography.caption.copy(color = textColor))
                    }
                }
            }
        }
    }
}
