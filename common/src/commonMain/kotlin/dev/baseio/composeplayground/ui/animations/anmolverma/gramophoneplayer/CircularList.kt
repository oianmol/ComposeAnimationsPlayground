package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FloatSpringSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.splineBasedDecay
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Number of item slots that fit vertically in the list's height. */
private const val totalItemsOnScreen = 5

/**
 * Measurement inputs for [CircularListState].
 *
 * @param fullDiscHeight height (px) of the list; items are laid out on a circle of this diameter.
 * @param circularFraction how far items bulge horizontally; negative values curve to the left.
 * @param itemCount total number of children in the list.
 */
data class CircularListConfig(
  val fullDiscHeight: Float = 0f,
  val circularFraction: Float = 1f,
  val itemCount: Int = 0,
)

@Stable
interface CircularListState {
  val verticalOffset: Float
  val firstVisibleItem: Int
  val lastVisibleItem: Int

  suspend fun snapTo(value: Float)
  suspend fun decayTo(velocity: Float, value: Float)
  suspend fun stop()
  fun offsetFor(index: Int): IntOffset
  fun setup(config: CircularListConfig)
}

class CircularListStateImpl(
  currentOffset: Float = 0f,
) : CircularListState {

  private val animatable = Animatable(currentOffset)
  private var albumHeight = 0f
  private var config = CircularListConfig()
  private var initialOffset = 0f
  private val decayAnimationSpec = FloatSpringSpec(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow,
  )

  // The list can scroll until the last item sits in the center slot.
  private val minOffset: Float
    get() = -(config.itemCount - 1).coerceAtLeast(0) * albumHeight

  override val verticalOffset: Float
    get() = animatable.value

  override val firstVisibleItem: Int
    get() = ((-verticalOffset - initialOffset) / albumHeight).toInt().coerceAtLeast(0)

  override val lastVisibleItem: Int
    get() = (((-verticalOffset - initialOffset) / albumHeight).toInt() + totalItemsOnScreen)
      .coerceAtMost(config.itemCount - 1)

  override suspend fun snapTo(value: Float) {
    // While dragging, allow pulling the first item down by one slot (no overshoot at the end).
    val minOvershoot = minOffset
    val maxOvershoot = albumHeight
    animatable.snapTo(value.coerceIn(minOvershoot, maxOvershoot))
  }

  /** Flings towards [value], snapping to the nearest whole item with a bouncy spring. */
  override suspend fun decayTo(velocity: Float, value: Float) {
    val constrainedValue = value.coerceIn(minOffset, 0f).absoluteValue
    val remainder = (constrainedValue / albumHeight) - (constrainedValue / albumHeight).toInt()
    val extra = if (remainder <= 0.5f) 0 else 1
    val target = ((constrainedValue / albumHeight).toInt() + extra) * albumHeight
    animatable.animateTo(
      targetValue = -target,
      initialVelocity = velocity,
      animationSpec = decayAnimationSpec,
    )
  }

  override suspend fun stop() {
    animatable.stop()
  }

  override fun setup(config: CircularListConfig) {
    this.config = config
    albumHeight = (config.fullDiscHeight / totalItemsOnScreen)
    initialOffset = (config.fullDiscHeight - albumHeight) / 2f
  }

  /**
   * Places item [index] on a circle: y follows the scroll offset, and x is the circle's
   * half-chord sqrt(r^2 - dy^2) at the item's distance dy from the center, so items near the
   * middle bulge out the most.
   */
  override fun offsetFor(index: Int): IntOffset {
    val maxOffset = config.fullDiscHeight / 2f + albumHeight / 2f
    val y = (verticalOffset + initialOffset + index * albumHeight)
    val deltaFromCenter = (y - initialOffset)
    val radius = config.fullDiscHeight / 2f
    // Scale dy so that an item half a slot outside the viewport maps onto the circle's edge.
    val scaledY = deltaFromCenter.absoluteValue *
        (config.fullDiscHeight.div(2f).div(maxOffset))
    val x = if (scaledY < radius) {
      sqrt((radius * radius - scaledY * scaledY))
    } else {
      0f
    }
    return IntOffset(
      x = (x * config.circularFraction).roundToInt(),
      y = y.roundToInt()
    )
  }

  companion object {
    val Saver = Saver<CircularListStateImpl, List<Any>>(
      save = { listOf(it.verticalOffset) },
      restore = {
        CircularListStateImpl(it[0] as Float)
      }
    )
  }
}

@Composable
fun rememberCircularListState(): CircularListState {
  val state = rememberSaveable(saver = CircularListStateImpl.Saver) {
    CircularListStateImpl()
  }
  return state
}

/**
 * A vertically draggable list whose items are laid out along an arc, like entries on a wheel.
 * Flinging snaps to the nearest item with a bouncy spring.
 *
 * Techniques:
 * - A custom [Layout] that measures every child to a fixed slot size and places only the visible
 *   ones at positions computed by [CircularListState.offsetFor].
 * - Low-level gesture handling in [pointerInput] ([awaitFirstDown] + [verticalDrag]) with a
 *   [VelocityTracker] and [splineBasedDecay] to predict the fling target.
 * - An [Animatable] scroll offset that is snapped while dragging and spring-animated afterwards.
 *
 * Based on https://fvilarino.medium.com/creating-a-circular-list-in-jetpack-compose-29924c70e3e0
 */
@Composable
fun CircularList(
  modifier: Modifier = Modifier,
  state: CircularListState = rememberCircularListState(),
  circularFraction: Float = -1f,
  content: @Composable () -> Unit,
) {
  Layout(
    modifier = modifier
      .clipToBounds()
      .drag(state),
    content = content,
  ) { measurables, constraints ->
    val consMaxHeight = constraints.maxHeight
    val conMaxWidth = constraints.maxWidth

    val itemHeight = (consMaxHeight / totalItemsOnScreen)

    val itemConstraints = Constraints.fixed(width = conMaxWidth, height = itemHeight)
    val placeables = measurables.map { measurable -> measurable.measure(itemConstraints) }
    state.setup(
      CircularListConfig(
        fullDiscHeight = consMaxHeight.toFloat(),
        circularFraction = circularFraction,
        itemCount = placeables.size,
      )
    )
    layout(
      width = conMaxWidth,
      height = consMaxHeight,
    ) {
      for (i in state.firstVisibleItem..state.lastVisibleItem) {
        placeables[i].placeRelative(state.offsetFor(i))
      }
    }
  }
}

private fun Modifier.drag(
  state: CircularListState,
) = pointerInput(state) {
  val decay = splineBasedDecay<Float>(this)
  coroutineScope {
    while (true) {
      val pointerId = awaitPointerEventScope { awaitFirstDown().id }
      state.stop()
      val tracker = VelocityTracker()
      awaitPointerEventScope {
        verticalDrag(pointerId) { change ->
          // Follow the finger 1:1 while dragging.
          val verticalDragOffset = state.verticalOffset + change.positionChange().y
          launch {
            state.snapTo(verticalDragOffset)
          }
          tracker.addPosition(change.uptimeMillis, change.position)
          change.consume()
        }
      }
      // On release, predict where a natural fling would end and settle there.
      val velocity = tracker.calculateVelocity().y
      val targetValue = decay.calculateTargetValue(state.verticalOffset, velocity)
      launch {
        state.decayTo(velocity, targetValue)
      }
    }
  }
}
