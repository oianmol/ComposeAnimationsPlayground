package dev.baseio.composeplayground.ui.animations.anmolverma.pulltorefresh

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.baseio.common.LocalWindow
import dev.baseio.common.PainterRes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Pull-to-refresh with a sky header: drag the list down to reveal clouds that grow and a paper
 * plane that glides into place. Release past the threshold and the plane bobs up and down a few
 * times, then flies off the top-right corner and the header slides away again.
 *
 * Techniques:
 * - [pointerInput] + [detectVerticalDragGestures] with a resistance factor for the drag.
 * - Several [Animatable]s driven from the drag offset (cloud scale, plane position, line length)
 *   in parallel coroutines, and a sequenced "refresh" choreography that uses `animateTo` in a
 *   loop followed by two joined parallel jobs.
 * - The lambda form of [Modifier.offset], so the header offset is read in the layout phase.
 *
 * Interaction: drag down on the list and release.
 *
 * Inspired by https://dribbble.com/shots/1623131-Pull-to-Refresh
 */
@Composable
fun PullToRefreshOne() {

  val canAcceptTouch = remember {
    mutableStateOf(true)
  }

  val heightOfRefreshView = with(LocalDensity.current) {
    200.dp.toPx()
  }

  val coroutineScope = rememberCoroutineScope()
  val animateOffset = remember {
    Animatable(-heightOfRefreshView)
  }

  val sideCloudScale = remember {
    Animatable(1.05f)
  }
  val centerCloudScale = remember {
    Animatable(0.8f)
  }

  val widthScreen = with(LocalDensity.current) {
    LocalWindow.current.screenWidthDp.toPx()
  }

  val airplaneXPixels = (widthScreen * 0.2f)
  val airplaneYPixels = (heightOfRefreshView * 1.2f)

  val airplaneOffsetX = remember {
    Animatable(airplaneXPixels)
  }
  val airplaneOffsetY = remember {
    Animatable(airplaneYPixels)
  }

  // Starts at 0: the header is hidden, and the lines grow as it is pulled down.
  val dividerHeight = remember {
    Animatable(0f)
  }
  val airplaneVerticalOffset = with(LocalDensity.current) {
    4.dp.toPx()
  }

  Box(
    Modifier
      .fillMaxSize().background(MaterialTheme.colors.background)
  ) {
    CloudList(
      animateOffset,
      airplaneOffsetX,
      airplaneOffsetY,
      sideCloudScale,
      centerCloudScale,
      dividerHeight,
      heightOfRefreshView,
      coroutineScope,
      { refreshViewOffset ->
        onRefreshViewTranslated(
          coroutineScope,
          heightOfRefreshView,
          refreshViewOffset,
          sideCloudScale,
          centerCloudScale,
          airplaneXPixels,
          airplaneOffsetX,
          airplaneYPixels,
          airplaneOffsetY, widthScreen, dividerHeight
        )
      }, {
        canAcceptTouch.value = false

        upDownAirplaneMove(
          airplaneOffsetY,
          airplaneVerticalOffset,
          animateOffset,
          heightOfRefreshView,
          airplaneOffsetX,
          widthScreen,
          coroutineScope,
        )

        canAcceptTouch.value = true
      }, canAcceptTouch.value
    )
  }
}

/**
 * Maps the header's current offset onto the decorative animations while dragging.
 *
 * [refreshViewOffset] goes from `-heightOfRefreshView` (hidden) to `0` (fully pulled), so
 * `abs(heightOfRefreshView / refreshViewOffset)` grows from 1 towards infinity as the user pulls;
 * every value is clamped so the clouds and the plane stop at sensible limits.
 */
private fun onRefreshViewTranslated(
  coroutineScope: CoroutineScope,
  heightOfRefreshView: Float,
  refreshViewOffset: Float,
  sideCloudScale: Animatable<Float, AnimationVector1D>,
  centerCloudScale: Animatable<Float, AnimationVector1D>,
  airplaneXPixels: Float,
  airplaneOffsetX: Animatable<Float, AnimationVector1D>,
  airplaneYPixels: Float,
  airplaneOffsetY: Animatable<Float, AnimationVector1D>,
  widthScreen: Float,
  dividerHeight: Animatable<Float, AnimationVector1D>
) {
  coroutineScope.launch {
    val newScale = abs(heightOfRefreshView / refreshViewOffset)
    sideCloudScale.animateTo(max(1f, min(1.55f, newScale)))
  }
  coroutineScope.launch {
    val newScale = abs(heightOfRefreshView / refreshViewOffset)
    centerCloudScale.animateTo(max(1f, min(1.30f, newScale)))
  }
  coroutineScope.launch {
    val newAirplaneX = airplaneXPixels.times(abs(heightOfRefreshView / refreshViewOffset))
    airplaneOffsetX.animateTo(min(newAirplaneX, widthScreen / 2.5f))
  }
  coroutineScope.launch {
    val newAirplaneY = airplaneYPixels.times(abs(refreshViewOffset / heightOfRefreshView))
    airplaneOffsetY.animateTo(max(newAirplaneY, heightOfRefreshView / 2))
  }
  coroutineScope.launch {
    // refreshViewOffset runs from -heightOfRefreshView (hidden) to 0 (fully pulled), so
    // `heightOfRefreshView + refreshViewOffset` is how far the header has been pulled. The yellow
    // lines grow with the pull, up to 80% of the header's height.
    dividerHeight.animateTo((heightOfRefreshView + refreshViewOffset) * DIVIDER_HEIGHT_FRACTION)
  }
}

/**
 * The "refreshing" sequence: bob the plane up and down ten times around its current position,
 * then fly it to the top-right (x and y in parallel) and finally hide the header.
 */
private suspend fun upDownAirplaneMove(
  airplaneOffsetY: Animatable<Float, AnimationVector1D>,
  airplaneVerticalOffset: Float,
  animateOffset: Animatable<Float, AnimationVector1D>,
  heightOfRefreshView: Float,
  airplaneOffsetX: Animatable<Float, AnimationVector1D>,
  widthScreen: Float,
  coroutineScope: CoroutineScope
) {
  val currentPlaneOffsetY = airplaneOffsetY.value

  repeat(10) {
    airplaneOffsetY.animateTo(
      if (it % 2 != 0) (currentPlaneOffsetY.minus(airplaneVerticalOffset)) else (currentPlaneOffsetY.plus(
        airplaneVerticalOffset
      )),
      tween(390, easing = FastOutLinearInEasing)
    )
  }

  val airplaneXJob = coroutineScope.launch {
    airplaneOffsetX.animateTo(widthScreen, animationSpec = tween(500))
  }
  val airplaneYJob = coroutineScope.launch {
    airplaneOffsetY.animateTo(0f, animationSpec = tween(500))
  }

  joinAll(airplaneXJob, airplaneYJob)
  animateOffset.animateTo(-heightOfRefreshView, animationSpec = tween(250))
}

@Composable
private fun CloudList(
  animateOffset: Animatable<Float, AnimationVector1D>,
  airplaneOffsetX: Animatable<Float, AnimationVector1D>,
  airplaneOffsetY: Animatable<Float, AnimationVector1D>,
  sideCloudScale: Animatable<Float, AnimationVector1D>,
  centerCloudScale: Animatable<Float, AnimationVector1D>,
  dividerHeight: Animatable<Float, AnimationVector1D>,
  heightOfRefreshView: Float,
  coroutineScope: CoroutineScope,
  onUpdate: (Float) -> Unit,
  loadData: suspend () -> Unit,
  canAcceptTouch: Boolean,
) {
  Column(
    Modifier.verticalScroll(rememberScrollState())
      .offset {
        IntOffset(
          0,
          animateOffset.value.toInt()
        )
      }
      .pointerInput(canAcceptTouch) {
        if (!canAcceptTouch) return@pointerInput

        detectVerticalDragGestures(
          onDragEnd = {
            // Refresh once the header has been pulled more than ~37% of the way down.
            if (animateOffset.value >= (-heightOfRefreshView / REFRESH_THRESHOLD_DIVISOR)) {
              coroutineScope.launch {
                loadData()
              }
            } else {
              coroutineScope.launch {
                animateOffset.animateTo(-heightOfRefreshView, animationSpec = tween(50))
              }
            }
          },
          onVerticalDrag = { change, dragAmount ->
            // Damp the finger movement and clamp the header between hidden and fully shown.
            val summed = animateOffset.targetValue + dragAmount.times(RESISTANCE_SCROLL)
            val newOffset = min(0f, max(-heightOfRefreshView, summed))
            change.consume()
            onUpdate(newOffset)

            coroutineScope.launch {
              animateOffset.animateTo(newOffset, animationSpec = tween(50))
            }
          })
      }) {

    CloudPlaneComposable(
      airplaneOffsetX.value,
      airplaneOffsetY.value,
      sideCloudScale.value,
      centerCloudScale.value,
      dividerHeight = dividerHeight.value
    )

    RandomCard(yellow)

    RandomCard(green)

    RandomCard(red)
  }
}

/** Placeholder list item: a coloured block with a cart icon and a hint. */
@Composable
fun RandomCard(color: Color) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(200.dp)
      .background(color)
  ) {
    Column(
      Modifier.align(Alignment.Center),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = Icons.Filled.ShoppingCart,
        contentDescription = null,
        modifier = Modifier
          .size(100.dp), tint = Color.White
      )
      Text(text = "Pull down to refresh")
    }
  }
}

/** Fraction of the finger's drag distance applied to the header. */
const val RESISTANCE_SCROLL = 0.3f

/** Release threshold: refresh if the header offset is past `-height / REFRESH_THRESHOLD_DIVISOR`. */
private const val REFRESH_THRESHOLD_DIVISOR = 1.6f

/** Fully pulled, the yellow divider lines reach this fraction of the header height. */
private const val DIVIDER_HEIGHT_FRACTION = 0.8f

val yellow = Color(0xffefa92f)
val green = Color(0xff079c6d)
val red = Color(0xffe35050)

@Composable
private fun CloudPlaneComposable(
  airplaneOffsetX: Float,
  airplaneOffsetY: Float,
  cloudsZoom: Float,
  centerCloud: Float,
  dividerHeight: Float
) {
  Sky {
    Image(
      painter = PainterRes.airplane(),
      contentDescription = null,
      Modifier
        .offset {
          IntOffset(
            airplaneOffsetX.toInt(),
            airplaneOffsetY.toInt()
          )
        }
    )

    it.CloudsBottom(cloudsZoom, centerCloud)

    it.ArrowsExpanding(dividerHeight)
  }
}

@Composable
private fun BoxScope.ArrowsExpanding(dividerHeight: Float) {
  val dividerHeightDp = with(LocalDensity.current) {
    dividerHeight.toDp()
  }
  Box(
    Modifier
      .align(Alignment.Center)
      .fillMaxWidth()
  ) {
    Row(
      Modifier
        .height(IntrinsicSize.Max)
        .fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceAround
    ) {
      Spacer(Modifier)
      Divider(
        color = yellow,
        modifier = Modifier
          .height(dividerHeightDp)
          .width(4.dp)
      )
      Spacer(Modifier)
      Divider(
        color = yellow,
        modifier = Modifier
          .height(dividerHeightDp)
          .width(4.dp)
      )
      Spacer(Modifier)
    }
  }
}

@Composable
private fun BoxScope.CloudsBottom(
  cloudsZoom: Float,
  centerCloud: Float,
) {
  // NOTE: the left and centre images use `cloudsZoom` while the right image uses `centerCloud`,
  // so the parameter names do not match the images they scale.
  Box(
    Modifier
      .align(Alignment.BottomCenter)
      .fillMaxWidth()
  ) {
    Image(
      painter = PainterRes.clouds_left(),
      contentDescription = null,
      Modifier
        .scale(cloudsZoom)
        .align(Alignment.BottomStart)
    )
    Image(
      painter = PainterRes.clouds_right(),
      contentDescription = null,
      Modifier
        .scale(centerCloud)
        .align(Alignment.BottomEnd)
    )
    Image(
      painter = PainterRes.clouds_center(),
      contentDescription = null,
      Modifier
        .scale(cloudsZoom)
        .align(Alignment.BottomCenter)
    )
  }
}