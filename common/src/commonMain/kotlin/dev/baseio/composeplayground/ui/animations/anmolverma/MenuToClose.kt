package dev.baseio.composeplayground.ui.animations

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import dev.baseio.composeplayground.contributors.AnmolVerma

/**
 * Hamburger-menu-to-close morph: the top and bottom bars rotate +/-48 degrees into an "X" on a
 * bouncy spring while the middle bar is removed (and pops back in with a scale/fade on reopen).
 *
 * Techniques:
 * - [animateFloatAsState] with an underdamped [spring] for rotation, scale and alpha.
 * - [graphicsLayer] rotation around an off-center [TransformOrigin] so the bars cross neatly.
 * - Swapping the container height and [Arrangement] to pull the remaining bars together.
 *
 * Tap the menu icon to toggle between menu and close.
 *
 * Inspired by https://twitter.com/amos_gyamfi/status/1491506689408909316
 */
@Composable
fun MenuToClose(modifier: Modifier = Modifier) {
  Surface(modifier.background(MaterialTheme.colors.background)) {

    var isRotated by remember {
      mutableStateOf(false)
    }
    var isHidden by remember {
      mutableStateOf(false)
    }

    val rotateFirst by animateFloatAsState(
      targetValue = if (isRotated) 48f else 0f,
      animationSpec = menuSpring,
    )
    val rotateSecond by animateFloatAsState(
      targetValue = if (isRotated) -48f else 0f,
      animationSpec = menuSpring,
    )
    val hiddenFirst by animateFloatAsState(
      targetValue = if (isHidden) 0f else 1f,
      animationSpec = menuSpring,
    )

    Column {
      Column(
        Modifier
          .align(Alignment.CenterHorizontally)
          .padding(32.dp)
          .height(if (isHidden) 40.dp else 50.dp)
          .clickable {
            isRotated = !isRotated
            isHidden = !isHidden
          }, verticalArrangement = if (isHidden) Arrangement.SpaceAround else Arrangement.SpaceBetween
      ) {

        Box(
          Modifier
            .graphicsLayer(
              shape = RoundedCornerShape(8.dp),
              clip = true,
              rotationZ = rotateFirst,
              transformOrigin = TransformOrigin(0.3f, 0.3f)
            )
            .width(64.dp)
            .background(MaterialTheme.colors.onBackground)
            .height(10.dp)
        )

        // The middle bar leaves composition once hidden, so its fade/scale only shows on re-entry.
        if (!isHidden) {
          Box(
            Modifier
              .graphicsLayer(
                shape = RoundedCornerShape(8.dp),
                clip = true,
                scaleX = hiddenFirst, scaleY = hiddenFirst, alpha = hiddenFirst
              )
              .width(64.dp)
              .height(10.dp)
              .background(MaterialTheme.colors.onBackground)
          )
        }

        Box(
          Modifier
            .graphicsLayer(
              shape = RoundedCornerShape(8.dp),
              clip = true,
              rotationZ = rotateSecond,
              transformOrigin = TransformOrigin(0.3f, 0.3f)
            )
            .width(64.dp)
            .height(10.dp)
            .background(MaterialTheme.colors.onBackground)
        )
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(200.dp).background(MaterialTheme.colors.background)
      ) {
        AnmolVerma(Modifier.align(Alignment.Center))
      }
    }
  }
}

/** Underdamped spring (damping ratio 0.35) for a playful overshoot. */
private val menuSpring: SpringSpec<Float> = spring(dampingRatio = 0.35f, stiffness = 300f)
