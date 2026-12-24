package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private val netflixColor = Color(0xffe40913)

/** Duration of a single stroke. The whole word is split into 7 steps (N + 6 letters) of ~2s total. */
private const val NF_STEP_MS = 2000 / 7

/** Thickness of every letter stroke. */
private val STROKE = 10.dp

/** Gap that opens up between consecutive letters once a letter starts drawing. */
private val LETTER_GAP = 15.dp

/** The X is drawn as two rotated bars that overflow their box, so it needs a wider gap. */
private val X_GAP = 25.dp

/**
 * Netflix splash: the word "NETFLIX" is "written" stroke by stroke out of plain red boxes.
 *
 * Techniques:
 * - A [LaunchedEffect] coroutine staggers the start of each letter by [NF_STEP_MS].
 * - Every stroke is a [Box] whose width/height is driven by [animateDpAsState] /
 *   [animateFloatAsState] (via `fillMaxHeight(fraction)`).
 * - Strokes inside a letter are chained with `finishedListener`: when one stroke finishes
 *   it flips the state that starts the next one.
 * - Diagonal strokes (N, X) are plain boxes rotated with `graphicsLayer { rotationZ }`.
 */
@Composable
fun NetflixSplashAnim() {
    var startE by remember { mutableStateOf(false) }
    var startT by remember { mutableStateOf(false) }
    var startF by remember { mutableStateOf(false) }
    var startL by remember { mutableStateOf(false) }
    var startI by remember { mutableStateOf(false) }
    var startX by remember { mutableStateOf(false) }

    // N starts immediately (inside DrawN); every following letter starts one step later.
    LaunchedEffect(Unit) {
        val step = NF_STEP_MS.toLong()
        delay(step); startE = true
        delay(step); startT = true
        delay(step); startF = true
        delay(step); startL = true
        delay(step); startI = true
        delay(step); startX = true
    }

    val space1 by animateDpAsState(if (startE) LETTER_GAP else 0.dp, animationSpec = tween(NF_STEP_MS))
    val space2 by animateDpAsState(if (startT) LETTER_GAP else 0.dp, animationSpec = tween(NF_STEP_MS))
    val space3 by animateDpAsState(if (startF) LETTER_GAP else 0.dp, animationSpec = tween(NF_STEP_MS))
    val space4 by animateDpAsState(if (startL) LETTER_GAP else 0.dp, animationSpec = tween(NF_STEP_MS))
    val space5 by animateDpAsState(if (startI) LETTER_GAP else 0.dp, animationSpec = tween(NF_STEP_MS))
    val space6 by animateDpAsState(if (startX) X_GAP else 0.dp, animationSpec = tween(NF_STEP_MS))

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // NETFLIX
        Box(Modifier.align(Alignment.Center).height(60.dp)) {
            Row {
                DrawN()
                Spacer(Modifier.width(space1))
                DrawF(isE = true, startAnim = startE)
                Spacer(Modifier.width(space2))
                DrawT(startT)
                Spacer(Modifier.width(space3))
                DrawF(startAnim = startF)
                Spacer(Modifier.width(space4))
                DrawL(startL)
                Spacer(Modifier.width(space5))
                DrawI(startI)
                Spacer(Modifier.width(space6))
                DrawX(startX)
            }
        }
    }
}

@Composable
private fun DrawX(start: Boolean, complete: () -> Unit = {}) {
    val size by animateFloatAsState(
        if (start) 1f else 0f,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            complete()
        })
    val width by animateDpAsState(
        if (start) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    Box {
        // X: two overlapping bars rotated in opposite directions.
        Block(
            Modifier.width(width)
                .fillMaxHeight(size)
                .graphicsLayer {
                    this.rotationZ = 150f
                }
        )
        Block(
            Modifier.width(width)
                .fillMaxHeight(size)
                .graphicsLayer {
                    this.rotationZ = 35f
                }
        )
    }
}

@Composable
private fun DrawI(start: Boolean, complete: () -> Unit = {}) {
    // I
    val size1 by animateFloatAsState(
        if (start) 0.95f else 0f,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            complete()
        })
    val width by animateDpAsState(
        if (start) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    Block(
        Modifier.width(width)
            .fillMaxHeight(size1)
    )
}

@Composable
private fun DrawL(start: Boolean, complete: () -> Unit = {}) {
    // Second stroke (the foot of the L) starts when the vertical stroke finishes.
    var start2 by remember { mutableStateOf(false) }

    val size1 by animateFloatAsState(
        if (start) 0.8f else 0f,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            start2 = true
        })
    val width1 by animateDpAsState(
        if (start) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    val size2 by animateDpAsState(
        if (start2) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            complete()
        })
    val width2 by animateDpAsState(
        if (start2) 30.dp else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    Column(horizontalAlignment = Alignment.Start) {
        // L
        Block(
            Modifier.width(width1)
                .fillMaxHeight(size1)
        )
        Block(
            Modifier.width(width2)
                .height(size2)
        )
    }
}

/**
 * Draws an "F", or an "E" when [isE] is true. Both letters share the same layout: a vertical
 * stroke plus three horizontal bars spread with [Arrangement.SpaceBetween]. For the F the
 * third bar is painted black so it stays invisible but still keeps the middle bar centered.
 */
@Composable
private fun DrawF(isE: Boolean = false, startAnim: Boolean = false, completed: () -> Unit = {}) {
    var start2 by remember { mutableStateOf(false) }
    var start3 by remember { mutableStateOf(false) }
    var start4 by remember { mutableStateOf(false) }

    val size1 by animateFloatAsState(
        if (startAnim) 1f else 0f,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            start2 = true
        })
    val width1 by animateDpAsState(
        if (startAnim) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    val size2 by animateDpAsState(
        if (start2) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            start3 = true
        })
    val width2 by animateDpAsState(
        if (start2) 20.dp else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    val size3 by animateDpAsState(
        if (start3) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            if (isE) {
                start4 = true
            } else {
                completed()
            }
        })
    val width3 by animateDpAsState(
        if (start3) 20.dp else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    val size4 by animateDpAsState(
        if (start4) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            completed()
        })
    val width4 by animateDpAsState(
        if (start4) 20.dp else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    Row {
        Block(
            Modifier.width(width1)
                .fillMaxHeight(size1)
        )
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxHeight()
        ) {
            Block(
                Modifier.width(width2)
                    .height(size2)
            )
            Block(
                Modifier.width(width3)
                    .height(size3)
            )
            Block(
                Modifier.width(width4)
                    .height(size4),
                color = if (isE) netflixColor else Color.Black
            )
        }
    }
}

@Composable
private fun DrawT(start: Boolean = false, complete: () -> Unit = {}) {
    // The stem starts when the top bar finishes.
    var start2 by remember { mutableStateOf(false) }

    val size1 by animateDpAsState(
        if (start) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            start2 = true
        })
    val width1 by animateDpAsState(
        if (start) 30.dp else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    val size2 by animateFloatAsState(
        if (start2) 1f else 0f,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            complete()
        })
    val width2 by animateDpAsState(
        if (start2) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // T
        Block(
            Modifier.width(width1)
                .height(size1)
        )
        Block(
            Modifier.width(width2)
                .fillMaxHeight(size2)
        )
    }
}

@Composable
private fun DrawN(completed: () -> Unit = {}) {
    // Left stem -> diagonal -> right stem, each one started by the previous finishedListener.
    var startOne by remember { mutableStateOf(false) }
    var startTwo by remember { mutableStateOf(false) }
    var startThree by remember { mutableStateOf(false) }

    val size1 by animateFloatAsState(
        if (startOne) 1f else 0f,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            startTwo = true
        })
    val width1 by animateDpAsState(
        if (startOne) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    val size2 by animateFloatAsState(
        if (startTwo) 1f else 0f,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            startThree = true
        })
    val width2 by animateDpAsState(
        if (startTwo) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    val size3 by animateFloatAsState(
        if (startThree) 1f else 0f,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
        finishedListener = {
            completed()
        })
    val width3 by animateDpAsState(
        if (startThree) STROKE else 0.dp,
        animationSpec = tween(NF_STEP_MS, easing = LinearEasing),
    )
    LaunchedEffect(Unit) {
        startOne = true
    }
    Row {
        // N
        Block(
            Modifier.width(width1)
                .fillMaxHeight(size1)
        )
        // Rotated 160 degrees so it grows from the top-left down to the bottom-right.
        Block(
            Modifier.width(width2)
                .fillMaxHeight(size2)
                .graphicsLayer {
                    this.rotationZ = 160f
                }
        )
        Block(
            Modifier.width(width3)
                .fillMaxHeight(size3)
        )
    }
}

/** A single stroke of a letter. */
@Composable
private fun Block(modifier: Modifier, color: Color = netflixColor) {
    Box(
        modifier.background(color).graphicsLayer { shadowElevation = 10f }
    )
}
