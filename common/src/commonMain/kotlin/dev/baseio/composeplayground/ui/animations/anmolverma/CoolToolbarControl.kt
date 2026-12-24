package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.baseio.composeplayground.ui.animations.anmolverma.googleio2022.colorBlue
import dev.baseio.composeplayground.ui.animations.anmolverma.googleio2022.colorGreen
import dev.baseio.composeplayground.ui.animations.anmolverma.googleio2022.colorOrange
import dev.baseio.composeplayground.ui.animations.anmolverma.pulltorefresh.yellow

/**
 * A vertical floating toolbar where long-pressing an action and then dragging up/down "scrubs"
 * through the actions: the active one slides out to the right, expanding to reveal its label,
 * and the previous one slides back in.
 *
 * Techniques:
 * - [detectDragGesturesAfterLongPress] inside [pointerInput] to start a scrub gesture, while
 *   temporarily disabling the [LazyColumn]'s own scrolling (`userScrollEnabled`).
 * - Per-item snapshot state driving [animateFloatAsState] (horizontal slide-out) and
 *   [AnimatedVisibility] (label reveal with slide + fade).
 * - An [Animatable] scale-in as each item enters composition.
 *
 * Interaction: long-press an icon, then keep dragging vertically to move between actions;
 * release to collapse.
 *
 * Inspired by https://twitter.com/jmtrivedi/status/1517561485622321152?s=20&t=cp99MJHWwc4bosgrDCqbWA
 */
@Composable
fun CoolToolbarControl(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 40.dp)
    ) {
        CoolToolBar()
    }
}

@Composable
private fun BoxScope.CoolToolBar() {
    // Created per composition of the screen so selection state does not leak between visits.
    val toolbarItems = remember { createToolbarItems() }

    var canAcceptTouchScroll by remember {
        mutableStateOf(true)
    }

    val listState = rememberLazyListState()

    // Toolbar card drawn behind the list.
    Box(
        Modifier
            .align(Alignment.TopStart)
            .width(CoolToolbarControlSpec.toolbarWidth.dp)
            .height(CoolToolbarControlSpec.toolbarHeight.dp)
            .shadow(12.dp, shape = RoundedCornerShape(15))
            .background(Color.White, shape = RoundedCornerShape(15))
    )

    // Accumulated vertical drag (px) since the last selection change.
    var swipeOffset by remember {
        mutableStateOf(0f)
    }
    var indexSelected by remember {
        mutableStateOf(0)
    }

    fun select(newIndex: Int) {
        toolbarItems[indexSelected].shouldAnimate = false
        toolbarItems[newIndex].shouldAnimate = true
        indexSelected = newIndex
        swipeOffset = 0f
    }

    fun endScrub() {
        canAcceptTouchScroll = true
        toolbarItems[indexSelected].shouldAnimate = false
        swipeOffset = 0f
        indexSelected = 0
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .height(CoolToolbarControlSpec.toolbarHeight.dp)
            .padding(start = 8.dp),
        userScrollEnabled = canAcceptTouchScroll
    ) {
        itemsIndexed(toolbarItems) { index, item ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .pointerInput(index) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                indexSelected = index
                                canAcceptTouchScroll = false
                                item.shouldAnimate = true
                                swipeOffset = it.y
                            },
                            onDragEnd = { endScrub() },
                            onDragCancel = { endScrub() },
                            onDrag = { _, dragAmount ->
                                // dragAmount.y is positive when dragging down, negative when dragging up.
                                swipeOffset += dragAmount.y
                                when {
                                    swipeOffset > CoolToolbarControlSpec.dragStepThresholdPx &&
                                        indexSelected < toolbarItems.lastIndex -> select(indexSelected + 1)

                                    swipeOffset < -CoolToolbarControlSpec.dragStepThresholdPx &&
                                        indexSelected > 0 -> select(indexSelected - 1)
                                }
                            }
                        )
                    }
            ) {
                Spacer(modifier = Modifier.height(4.dp))
                ToolBarItemView(toolbarItemData = item)
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun ToolBarItemView(toolbarItemData: ToolbarItemData) {
    val shouldAnimate = toolbarItemData.shouldAnimate
    val scale = remember {
        Animatable(0.6f)
    }
    // Slide the selected item out just past the right edge of the toolbar.
    val offset by animateFloatAsState(
        targetValue = if (shouldAnimate) CoolToolbarControlSpec.toolbarWidth.toFloat()
            .times(1.1f) else 0f,
        tween(700)
    )

    // Pop each item in as it enters composition (also when scrolled into view).
    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(400))
    }

    Row(
        Modifier
            .scale(scale.value)
            .offset(x = offset.dp)
            .background(toolbarItemData.color, shape = RoundedCornerShape(15))
            .height(CoolToolbarControlSpec.toolbarWidth.times(0.8).dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = toolbarItemData.icon,
            contentDescription = toolbarItemData.title,
            tint = Color.White,
            modifier = Modifier.padding(
                start = 16.dp,
                top = 12.dp,
                bottom = 12.dp,
                end = if (shouldAnimate) 8.dp else 16.dp
            )
        )
        AnimatedVisibility(
            visible = shouldAnimate,
            enter = slideInHorizontally() + fadeIn(),
            exit = slideOutHorizontally() + fadeOut(),
        ) {
            Text(
                text = toolbarItemData.title, style = TextStyle(color = Color.White, fontSize = 16.sp),
                modifier = Modifier.padding(end = 8.dp)
            )
        }
    }
}

private class ToolbarItemData(
    val title: String,
    val color: Color,
    val icon: ImageVector
) {
    /** Whether this item is currently expanded (slid out with its label visible). */
    var shouldAnimate by mutableStateOf(false)
}

/** The demo actions, listed twice so the toolbar has enough items to scroll. */
private fun createToolbarItems() = listOf(
    ToolbarItemData(
        title = "Edit",
        color = Color.Green,
        icon = Icons.Default.Edit,
    ),
    ToolbarItemData(
        title = "Delete",
        color = yellow,
        icon = Icons.Default.Delete,
    ),
    ToolbarItemData(
        title = "Comment",
        color = colorOrange,
        icon = Icons.Default.Menu,
    ),
    ToolbarItemData(
        title = "Post",
        color = colorBlue,
        icon = Icons.Default.AddCircle,
    ),
    ToolbarItemData(
        title = "Favorite",
        color = colorGreen,
        icon = Icons.Default.Favorite,
    ),
    ToolbarItemData(
        title = "Shopping",
        color = Color.Magenta,
        icon = Icons.Default.ShoppingCart,
    ),
    ToolbarItemData(
        title = "Edit",
        color = Color.Green,
        icon = Icons.Default.Edit,
    ),
    ToolbarItemData(
        title = "Delete",
        color = yellow,
        icon = Icons.Default.Delete,
    ),
    ToolbarItemData(
        title = "Comment",
        color = colorOrange,
        icon = Icons.Default.Menu,
    ),
    ToolbarItemData(
        title = "Post",
        color = colorBlue,
        icon = Icons.Default.AddCircle,
    ),
    ToolbarItemData(
        title = "Favorite",
        color = colorGreen,
        icon = Icons.Default.Favorite,
    ),
    ToolbarItemData(
        title = "Shopping",
        color = Color.Magenta,
        icon = Icons.Default.ShoppingCart,
    ),
)

private object CoolToolbarControlSpec {
    const val toolbarHeight = 420
    const val toolbarWidth = 70

    /** Vertical drag distance (px) needed to move the selection by one item. */
    const val dragStepThresholdPx = 150
}
