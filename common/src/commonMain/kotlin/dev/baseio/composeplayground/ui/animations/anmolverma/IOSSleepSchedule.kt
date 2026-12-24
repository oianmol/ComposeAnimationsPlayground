package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.baseio.common.LocalWindow
import dev.baseio.common.PainterRes
import dev.baseio.common.WindowSize
import dev.baseio.common.getWindowSizeClass
import dev.baseio.composeplayground.ui.animations.anmolverma.googleio2022.PaintMode
import dev.baseio.composeplayground.ui.theme.Typography
import kotlinx.datetime.*
import kotlin.math.*
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** The dial is a 24h clock: 360 degrees / 24 hours. */
const val DEGREE_IN_HOUR = 15f
const val MINUTES_IN_HOUR = 60
val offGray = Color(45, 44, 46)
val textSecondary = Color(157, 156, 167)

/** Near-black used for the knob track and the grip lines on the knob. */
private val knobTrackColor = Color(1, 0, 0)

/** Only the time of day matters; all times are anchored to this arbitrary date. */
private val REFERENCE_DATE = LocalDate(2022, 1, 1)

/**
 * Recreation of the iOS Health "Sleep Schedule" bedtime/wake-up dial.
 *
 * Drag anywhere on the ring to rotate the whole sleep window around a 24-hour clock face; the
 * bedtime/wake-up labels and the total sleep duration update live, with haptic feedback.
 * Adapts between a column (phones) and a row (larger windows) layout.
 *
 * Techniques: `Canvas` with `drawArc` and native-canvas text for the clock numerals,
 * `pointerInput` + `detectDragGestures` with `atan2` to map the finger position to an angle and
 * then to a time, rotated `Box`es for tick marks, and kotlinx-datetime for the time math.
 */
@Composable
fun IOSSleepSchedule() {

    val windowSize = getWindowSizeClass(LocalWindow.current)

    var startTime by remember {
        mutableStateOf(LocalDateTime(REFERENCE_DATE, LocalTime(22, 0)))
    }

    var endTime by remember {
        mutableStateOf(LocalDateTime(REFERENCE_DATE.plus(1, DateTimeUnit.DAY), LocalTime(8, 0)))
    }

    when (windowSize) {
        WindowSize.Phones, WindowSize.SmallTablets -> Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().background(offGray)
        ) {
            StartEndTime(startTime, endTime)

            TouchMoveControlTrack(Modifier.weight(1f), startTime, endTime, { time ->
                startTime = time
            }) { time ->
                endTime = time
            }
            MeetsSleepGoal(startTime, endTime)

        }

        else -> {
            Row(
                modifier = Modifier.fillMaxSize().background(offGray),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Spacer(Modifier.width(16.dp))
                TouchMoveControlTrack(Modifier.fillMaxHeight().weight(1f), startTime, endTime, { time ->
                    startTime = time
                }) { time ->
                    endTime = time
                }
                Spacer(Modifier.width(16.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center, modifier = Modifier.weight(1f)
                ) {
                    StartEndTime(startTime, endTime)
                    MeetsSleepGoal(startTime, endTime)
                }
                Spacer(Modifier.width(16.dp))
            }
        }
    }
}

@Composable
private fun MeetsSleepGoal(startTime: LocalDateTime, endTime: LocalDateTime) {
    val duration = startTime.toInstant(TimeZone.currentSystemDefault()).periodUntil(
        endTime.toInstant(TimeZone.currentSystemDefault()),
        TimeZone.currentSystemDefault()
    )

    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "${duration.hours}h ${duration.minutes}m",
            style = Typography.h5.copy(color = Color.White)
        )

        Spacer(modifier = Modifier.padding(8.dp))

        Text(
            text = "This schedule meets your sleep goal.",
            style = Typography.subtitle1.copy(color = textSecondary)
        )
    }
}

@Composable
private fun StartEndTime(startTime: LocalDateTime, endTime: LocalDateTime) {
    Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth()) {
        VerticalGroupTime(isStart = true, startTime, endTime)
        VerticalGroupTime(isStart = false, startTime = startTime, endTime = endTime)
    }
}


@Composable
private fun TouchMoveControlTrack(
    modifier: Modifier,
    sTime: LocalDateTime,
    enTime: LocalDateTime,
    startTimeUpdateInvoker: (LocalDateTime) -> Unit,
    endTimeUpdateInvoker: (LocalDateTime) -> Unit
) {

    // Derived directly from the times (previously mirrored into state from inside onDraw,
    // which lagged one frame and wrote state during the draw phase).
    val startIconAngle = convertTimeToAngle(sTime)
    val endIconAngle = convertTimeToAngle(enTime)

    var shapeCenter by remember {
        mutableStateOf(Offset.Zero)
    }

    var radius by remember {
        mutableStateOf(0f)
    }

    val reduceOffsetIcon = with(LocalDensity.current) {
        24.dp.toPx()
    }

    // Note: Tick and Handle offsets (-110dp / -150dp) are hand-tuned against this size.
    val clockSize = 300.dp
    val clockRadiusDp = clockSize.div(2)

    val fullClockRadius = with(LocalDensity.current) {
        clockRadiusDp.toPx()
    }

    val innerClockRadius = fullClockRadius.div(1.4f)

    val knobTrackStrokeWidth = fullClockRadius.div(2.8f)
    val knobStrokeWidth = fullClockRadius.div(4)

    val haptic = LocalHapticFeedback.current

    Box(modifier) {
        Canvas(modifier = Modifier.size(clockSize)
            .align(Alignment.Center),
            onDraw = {
                drawBlackKnobBackground(knobTrackStrokeWidth)
                drawClockCircle(innerClockRadius, shapeCenter)
            })

        DrawTicks(clockRadiusDp)

        Canvas(modifier = Modifier
            .size(clockSize)
            .align(Alignment.Center)
            .pointerInput(Unit) {
                // Note: sTime/enTime are captured from the first composition. That is fine here
                // because the finger angle is converted to an absolute time, so
                // newStart = sTime + (finger - sTime) == finger, and the window keeps its length.
                detectDragGestures(
                    onDrag = { change, _ ->
                        val angleAtUsersFinger = getAngleAtOffset(change.position, shapeCenter)
                        val timeAtUsersFinger = convertAngleToLocalDateTime(angleAtUsersFinger)
                        val elapsedTime = elapsedTime(timeAtUsersFinger, sTime)
                        var newStartTime =
                            sTime.toInstant(TimeZone.currentSystemDefault()).plus(elapsedTime)
                                .toLocalDateTime(TimeZone.currentSystemDefault())
                        var newEndTime = enTime.toInstant(TimeZone.currentSystemDefault()).plus(elapsedTime)
                            .toLocalDateTime(TimeZone.currentSystemDefault())

                        if (newEndTime.date.dayOfMonth > newStartTime.date.dayOfMonth) {
                            newStartTime = newStartTime.toInstant(TimeZone.currentSystemDefault()).minus(
                                1,
                                DateTimeUnit.DAY, TimeZone.currentSystemDefault()
                            ).toLocalDateTime(TimeZone.currentSystemDefault())
                            newEndTime = newEndTime.toInstant(TimeZone.currentSystemDefault()).minus(
                                1,
                                DateTimeUnit.DAY, TimeZone.currentSystemDefault()
                            ).toLocalDateTime(TimeZone.currentSystemDefault())
                        }

                        startTimeUpdateInvoker.invoke(newStartTime)
                        endTimeUpdateInvoker.invoke(newEndTime)

                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        change.consume()
                    })
            }, onDraw = {
            shapeCenter = center
            radius = size.minDimension / 2
            val sweepAngle = getSweepAngle(sTime, enTime, endIconAngle, startIconAngle)
            drawRotatingKnob(
                startIconAngle,
                knobStrokeWidth,
                sweepAngle
            )
        })

        val sweepAngle = getSweepAngle(sTime, enTime, endIconAngle, startIconAngle)

        DrawHandleLinesOnTheKnob(
            clockRadiusDp,
            knobTrackStrokeWidth,
            sweepAngle,
            startIconAngle
        )

        StartEndIcon(reduceOffsetIcon, shapeCenter, startIconAngle, radius, endIconAngle, clockSize)
    }

}

private fun elapsedTime(
    timeAtUsersFinger: LocalDateTime,
    sTime: LocalDateTime
): Duration {
    val timeAtUsersFingerInstant = timeAtUsersFinger.toInstant(TimeZone.currentSystemDefault())
    val sTimeInstant = sTime.toInstant(TimeZone.currentSystemDefault())
    val millisUntil = sTimeInstant.until(timeAtUsersFingerInstant, DateTimeUnit.MILLISECOND)
    return millisUntil.milliseconds
}

@Composable
private fun BoxScope.StartEndIcon(
    reduceOffsetIcon: Float,
    shapeCenter: Offset,
    startIconAngle: Float,
    radius: Float,
    endIconAngle: Float,
    clockSize: Dp
) {
    Box(
        Modifier
            .size(clockSize)
            .align(Alignment.Center)
    ) {
        KnobIcon(
            reduceOffsetIcon,
            shapeCenter,
            true,
            startIconAngle,
            radius,

            )
        KnobIcon(
            reduceOffsetIcon,
            shapeCenter,
            false,
            endIconAngle,
            radius,

            )
    }
}

/** Angle covered by the sleep window, going clockwise from bedtime to wake-up (wrapping past midnight). */
private fun getSweepAngle(
    startTimeValue: LocalDateTime,
    endTimeValue: LocalDateTime,
    endIconAngle: Float,
    startIconAngle: Float
): Float {
    when {
        startTimeValue.dayOfMonth < endTimeValue.dayOfMonth -> {
            // adjust the sweepAngle
            return endIconAngle.plus(360.minus(startIconAngle))
        }
        else -> {
            val result = endIconAngle.minus(startIconAngle)
            if (result < 0) {
                return (360.minus(startIconAngle)).plus(endIconAngle)
            }
            return result
        }
    }
}

/** Canvas arcs start at 3 o'clock; the dial's 0 degrees (midnight) is at 12 o'clock. */
fun Float.asCanvasArcStartAngle(): Float {
    return this.minus(90f)
}

/**
 * Grip lines on the knob: one line every 3 degrees of the sweep, skipping a few at each end
 * so they don't overlap the bed/alarm icons. The container is rotated to the bedtime angle.
 * Children are centered and pushed out by a fixed offset, so the container size only
 * defines the rotation pivot (the dial center).
 */
@Composable
private fun BoxScope.DrawHandleLinesOnTheKnob(
    clockRadius: Dp,
    knobTrackStrokeWidth: Float,
    endAngle: Float,
    startAngle: Float
) {
    val handleLinesCount = endAngle.div(3).toInt()
    val halfTrackWidth = with(LocalDensity.current) { knobTrackStrokeWidth.div(2).toDp() }
    Box(
        modifier = Modifier
            .rotate(startAngle)
            .align(Alignment.Center)
            .size(clockRadius.plus(halfTrackWidth))
    ) {
        repeat(handleLinesCount) {
            if (it > 3 && it < handleLinesCount.minus(3)) {
                Handle(it, endAngle, handleLinesCount)
            }
        }
    }
}

/** 120 tick marks (every 12 minutes); every 5th tick (hourly) is longer. */
@Composable
private fun BoxScope.DrawTicks(clockRadius: Dp) {
    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .size(clockRadius)
    ) {
        repeat(120) {
            Tick(it)
        }
    }
}

@Composable
fun BoxScope.Handle(handle: Int, totalAngle: Float, handleLinesCount: Int) {
    val angle = totalAngle / handleLinesCount * handle

    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .width(3.dp)
            .height(14.dp)
            .rotate(angle)
            .offset(0.dp, (-150).dp)
            .background(knobTrackColor.copy(alpha = 0.6f))
    )

}

@Composable
fun BoxScope.Tick(tick: Int) {
    val angle = 360f / 120f * tick
    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .width(if (tick % 5 == 0) 1.5.dp else 1.dp)
            .height(if (tick % 5 == 0) 6.dp else 2.dp)
            .rotate(angle)
            .offset(0.dp, (-110).dp)
            .background(textSecondary.copy(alpha = 0.5f)),
    )

}

@Composable
private fun KnobIcon(
    reduceOffsetIcon: Float,
    shapeCenter: Offset,
    isStart: Boolean,
    angleKnob: Float,
    radius: Float
) {
    // Shift by -90 degrees because trig angle 0 is at 3 o'clock, but the dial's 0 is at 12 o'clock.
    val trigAngle = angleKnob.minus(90f)
    // Polar to cartesian: point on the ring at trigAngle.
    val iconX = (shapeCenter.x + cos(trigAngle.toDouble().toRadians()) * radius).toFloat()
    val iconY = (shapeCenter.y + sin(trigAngle.toDouble().toRadians()) * radius).toFloat()
    val iconOffset = Offset(iconX, iconY)

    SleepBedTimeIcon(isStart,
        Modifier
            .offset {
                iconIntOffset(iconOffset, reduceOffsetIcon)
            })
}

/** Offsets the icon by half its size so it is centered on [startIconOffset]. */
private fun iconIntOffset(
    startIconOffset: Offset,
    reduceOffsetIcon: Float
) = IntOffset(
    startIconOffset.x
        .toInt()
        .minus(reduceOffsetIcon / 2)
        .toInt(),
    startIconOffset.y
        .toInt()
        .minus(reduceOffsetIcon / 2)
        .toInt()
)

private fun DrawScope.drawClockCircle(clockRadius: Float, shapeCenter: Offset) {
    drawCircle(color = offGray, radius = clockRadius)
    drawClockNumerals(shapeCenter, clockRadius)
}

private fun DrawScope.drawClockNumerals(
    shapeCenter: Offset,
    clockRadius: Float
) {
    val labels = clockLabels()
    val paint = normalTextPaint()
    val boldPaint = boldTextPaint()

    labels.forEachIndexed { index, it ->
        // 24 labels evenly spaced; -PI/2 puts "12AM" at the top.
        val angle = index * PI * 2 / 24 - (PI / 2)

        val x = (shapeCenter.x + cos(angle) * clockRadius.times(0.75f)).toFloat()
        val y = (shapeCenter.y + sin(angle) * clockRadius.times(0.78f)).toFloat()
        // Draw AM/PM markers plus every even hour. isClockBoldNeeded is checked first so
        // toInt() is never called on "12AM" etc.
        if (isClockBoldNeeded(it) || it.toInt() % 2 == 0) {
            drawContext.canvas.drawText(
                it,
                x,
                y,
                if (isClockBoldNeeded(it)) boldPaint else paint,
                textSize = 32f,
                PaintMode.FILL,
            )
        }

    }
}


private fun DrawScope.drawBlackKnobBackground(knobTrackStrokeWidth: Float) {
    drawArc(
        knobTrackColor, 0f, 360f,
        useCenter = true, style = Stroke(width = knobTrackStrokeWidth)
    )
}

private fun DrawScope.drawRotatingKnob(
    startAngle: Float,
    knobStrokeWidth: Float,
    sweepAngleForKnob: Float
) {
    drawArc(
        color = offGray,
        startAngle = startAngle.asCanvasArcStartAngle(),
        sweepAngle = sweepAngleForKnob,
        false,
        style = Stroke(width = knobStrokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

@Composable
fun VerticalGroupTime(isStart: Boolean, startTime: LocalDateTime, endTime: LocalDateTime) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.padding(top = 28.dp))

        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {

            SleepBedTimeIcon(isStart, Modifier.size(18.dp))
            Spacer(modifier = Modifier.padding(end = 6.dp))
            Text(
                text = if (isStart) "BEDTIME" else "WAKE UP",
                style = Typography.subtitle2.copy(color = textSecondary)
            )
        }
        Spacer(modifier = Modifier.padding(top = 2.dp))
        Text(
            text = if (isStart) startTime.formatHourMinute() else endTime.formatHourMinute(),
            style = Typography.h5.copy(color = Color.White)
        )
        Spacer(modifier = Modifier.padding(top = 2.dp))
        Text(
            text = if (isStart) "Today" else "Tomorrow",
            style = Typography.subtitle2.copy(color = textSecondary)
        )
    }
}

private fun LocalDateTime.formatHourMinute(): String =
    "$hour:${minute.toString().padStart(2, '0')}"

@Composable
private fun SleepBedTimeIcon(isStart: Boolean, modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(isStart),
        tint = textSecondary,
        contentDescription = null, modifier = modifier
    )

}

@Composable
private fun painterResource(isStart: Boolean) =
    if (isStart) PainterRes.ic_bed() else PainterRes.ic_alarm()

private fun getAngleAtOffset(currentPosition: Offset, center: Offset): Float {
    val theta = angleInRadians(currentPosition, center)
    val angle = theta.degreesFromRadian()
    var finalAngle = angle.plus(90).toFloat()
    if (finalAngle < 0) {
        finalAngle += 360
    }
    return finalAngle
}

fun Double.degreesFromRadian(): Double {
    return this * 180.div(PI)
}

private fun angleInRadians(
    currentPosition: Offset,
    center: Offset
): Double {
    val (dx, dy) = currentPosition - center
    return atan2(dy, dx).toDouble()
}


fun convertTimeToAngle(startTime: LocalDateTime): Float {
    return startTime.hour.times(DEGREE_IN_HOUR) +
            startTime.minute.times(DEGREE_IN_HOUR / MINUTES_IN_HOUR)
}

fun convertAngleToLocalDateTime(angle: Float): LocalDateTime {
    var decimalValue = angle.div(DEGREE_IN_HOUR)
    if (decimalValue < 0) decimalValue += 12.0f
    var hours = decimalValue.toInt()
    val minutes = (decimalValue * 60).toInt() % 60
    if (hours == 24) {
        hours = 0
    }
    return LocalDateTime(REFERENCE_DATE, LocalTime(hours, minutes))
}


private fun clockLabels() =
    arrayOf(
        "12AM",
        "1",
        "2",
        "3",
        "4",
        "5",
        "6AM",
        "7",
        "8",
        "9",
        "10",
        "11",
        "12PM",
        "1",
        "2",
        "3",
        "4",
        "5",
        "6PM",
        "7",
        "8",
        "9",
        "10",
        "11"
    )

private fun boldTextPaint(): NativePaint {
    return Paint().asFrameworkPaint().apply {
        color = Color.White.toArgb()
    }
}

private fun normalTextPaint(): NativePaint {
    return Paint().asFrameworkPaint().apply {
        color = Color.LightGray.toArgb()
    }
}

private fun isClockBoldNeeded(it: String) =
    it.contains("AM", ignoreCase = true) || it.contains(
        "PM",
        ignoreCase = true
    )
