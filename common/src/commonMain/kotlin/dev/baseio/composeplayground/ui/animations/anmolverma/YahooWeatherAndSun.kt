package dev.baseio.composeplayground.ui.animations

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.baseio.common.PainterRes
import dev.baseio.composeplayground.contributors.AnmolVerma
import dev.baseio.composeplayground.ui.animations.anmolverma.drawText
import dev.baseio.composeplayground.ui.animations.anmolverma.googleio2022.PaintMode
import dev.baseio.composeplayground.ui.theme.Typography
import kotlin.math.cos
import kotlin.math.sin

private const val SunriseTime = "5:44 AM"
private const val SunsetTime = "7:00 PM"

private val sunYellow = Color(0xfff9d71c)

/** Diameter of the sun's orbit / daylight disc. */
private val OrbitDiameter = 320.dp

/** Radius of the sunrise/sunset marker dots on the horizon. */
private val HorizonDotRadius = 8.dp

/**
 * The Yahoo Weather sunrise/sunset widget: a sun icon travels along a dashed semicircular
 * arc above the horizon while spinning, and a translucent "daylight" fill sweeps across the
 * disc to show how much of the day has passed.
 *
 * Techniques: one [rememberInfiniteTransition] driving three synchronized `animateFloat`s
 * (sun spin, daylight fill scale, orbit angle), polar-to-cartesian positioning
 * (`cos`/`sin` of the angle) applied with the lambda form of `Modifier.offset`, a [Canvas]
 * with `drawArc` + `PathEffect.dashPathEffect`, and `graphicsLayer` scaleX with a left
 * `TransformOrigin` clipped to a circle for the fill.
 *
 * Inspired by https://github.com/amosgyamfi/swiftui-animation-library#yahoo-weather-sun--moon
 */
@Composable
fun YahooWeatherAndSun(modifier: Modifier = Modifier) {

    // All three animations share the same timing so they stay in lockstep.
    val sunSpec = infiniteRepeatable<Float>(
        animation = tween(durationMillis = 5000, delayMillis = 2000, easing = LinearEasing),
        repeatMode = RepeatMode.Reverse
    )

    val infiniteTransition = rememberInfiniteTransition()
    val angleRotation by infiniteTransition.animateFloat(
        initialValue = 20f,
        targetValue = 145f,
        animationSpec = sunSpec
    )

    val scaleRect by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0.9f,
        animationSpec = sunSpec
    )

    // Orbit angle in radians. Screen y points down, so negative angles (-3 ≈ -172°, -1 ≈ -57°)
    // are above the horizon: the sun moves left-to-right along the upper arc.
    val radian by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = -1f,
        animationSpec = sunSpec
    )

    val orbitDiameterPx = LocalDensity.current.run { OrbitDiameter.toPx() }
    val horizonDotRadiusPx = LocalDensity.current.run { HorizonDotRadius.toPx() }

    Box(
        modifier
            .background(Color(0xff112937))
    ) {

        Column(
            Modifier
                .fillMaxSize()
                .padding(4.dp),
            verticalArrangement = Arrangement.SpaceAround,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Sun Moon",
                style = Typography.h5.copy(color = Color.White),
            )
            Box {
                PathArcCanvas(Modifier.align(Alignment.Center), orbitDiameterPx, horizonDotRadiusPx)

                Icon(
                    painter = PainterRes.ic_sun(),
                    contentDescription = null,
                    modifier = Modifier
                        .offset {
                            // Polar -> cartesian around the canvas centre. The orbit radius is
                            // pushed out by one dot diameter so the sun rides just outside the arc.
                            val center = orbitDiameterPx / 2
                            val orbitRadius = orbitDiameterPx / 2 + horizonDotRadiusPx * 2
                            IntOffset(
                                (center + cos(radian) * orbitRadius).toInt(),
                                (center + sin(radian) * orbitRadius).toInt()
                            )
                        }
                        .rotate(angleRotation),
                    tint = sunYellow
                )

                Box(
                    Modifier
                        .clip(CircleShape)
                        .align(Alignment.Center)
                        .size(OrbitDiameter)
                ) {
                    ContainedCanvas(scaleRect)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                AnmolVerma(Modifier.align(Alignment.Center))
            }
        }
    }
}

/** Translucent "daylight" fill that grows from the left edge as the day progresses. */
@Composable
private fun ContainedCanvas(scaleRect: Float) {
    Box(
        modifier = Modifier
            .width(300.dp)
            .height(160.dp)
            .graphicsLayer(
                transformOrigin = TransformOrigin(0f, 0f),
                scaleX = scaleRect, scaleY = 1f, alpha = 0.1f
            )
            .background(sunYellow),
    )
}

/** Static parts of the widget: dashed upper arc, horizon line, sunrise/sunset dots and times. */
@Composable
private fun PathArcCanvas(
    modifier: Modifier,
    orbitDiameterPx: Float,
    horizonDotRadiusPx: Float,
) {
    Canvas(modifier = modifier.size(OrbitDiameter), onDraw = {
        val centerPoint = this.center
        val firstCircle = centerPoint.copy(x = centerPoint.x.minus(orbitDiameterPx / 2))
        val secondCircle = centerPoint.copy(x = centerPoint.x.plus(orbitDiameterPx / 2))
        drawArc(
            color = sunYellow,
            style = Stroke(
                width = 1f,
                pathEffect = PathEffect.dashPathEffect(intervals = floatArrayOf(27f, 27f))
            ), useCenter = false,
            startAngle = 180f,
            sweepAngle = 180f
        )

        drawLine(
            Color.White.copy(0.5f),
            start = firstCircle.copy(x = firstCircle.x.minus(80f)),
            secondCircle.copy(x = secondCircle.x.plus(80f)),
            4f
        )

        drawCircle(
            sunYellow,
            radius = horizonDotRadiusPx,
            center = firstCircle
        )

        drawCircle(
            sunYellow,
            radius = horizonDotRadiusPx,
            center = secondCircle
        )

        // Times sit under their horizon dots. There is no multiplatform text-measuring API in
        // Compose 1.2 commonMain, so the width is estimated to centre each label roughly.
        drawTimeLabel(SunriseTime, firstCircle)
        drawTimeLabel(SunsetTime, secondCircle)
    })
}

private const val LabelTextSizePx = 32f

/** Draws [text] horizontally centred (approximately) on [anchor], one line below it. */
private fun DrawScope.drawTimeLabel(text: String, anchor: Offset) {
    // Average glyph width is roughly half the text size for this font.
    val estimatedWidth = text.length * LabelTextSizePx * 0.5f
    drawContext.canvas.drawText(
        text,
        anchor.x - estimatedWidth / 2,
        anchor.y + LabelTextSizePx * 1.5f,
        textPaint(),
        LabelTextSizePx,
        PaintMode.FILL
    )
}

private fun textPaint(): NativePaint {
    return Paint().asFrameworkPaint().apply {
        this.color = Color.White.toArgb()
    }
}
