package dev.baseio.composeplayground.ui.animations

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import dev.baseio.composeplayground.contributors.AnmolVerma
import dev.baseio.composeplayground.ui.theme.Typography

/**
 * A chat-message reaction picker that springs open: the pill scales out from its top-trailing
 * corner while each emoji pops, rotates and slides into place with a bouncy overshoot.
 *
 * Techniques:
 * - [animateFloatAsState] / [animateDpAsState] with an underdamped [spring] (a port of SwiftUI's
 *   interpolating spring) so all properties share the same bouncy feel.
 * - [graphicsLayer] scale with per-emoji [TransformOrigin]s so each item grows from a different
 *   anchor, combined with rotation and offset.
 *
 * Opens on first composition; tap "Repeat Animation!" to toggle it closed/open.
 *
 * Port of GetStream's SwiftUI spring animations:
 * https://github.com/GetStream/swiftui-spring-animations
 * https://github.com/GetStream/swiftui-spring-animations/blob/main/SwiftUISpringAnimations/ReactionsViewInterpolatingSpringSD.swift
 */
@Composable
fun ChatMessageReactions(modifier: Modifier = Modifier) {
  var isShowReaction by remember {
    mutableStateOf(false)
  }
  Surface(
    modifier
      .background(MaterialTheme.colors.background)
  ) {

    val scaleEffect by animateFloatAsState(
      targetValue = if (isShowReaction) 1f else 0f,
      animationSpec = reactionSpring(),
    )

    val rotationEffect by animateFloatAsState(
      targetValue = if (isShowReaction) 0f else -45f,
      animationSpec = reactionSpring()
    )

    val leadingTextOffset by animateDpAsState(
      targetValue = if (isShowReaction) 0.dp else (-15).dp,
      animationSpec = reactionSpring(),
    )

    val trailingTextOffset by animateDpAsState(
      targetValue = if (isShowReaction) 0.dp else (15).dp,
      animationSpec = reactionSpring(),
    )

    // Open the picker once when the screen first appears.
    LaunchedEffect(Unit) {
      isShowReaction = !isShowReaction
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Button(onClick = {
        isShowReaction = !isShowReaction
      }) {
        Text(text = "Repeat Animation!")
      }
      Spacer(modifier = Modifier.height(28.dp))
      Column(
        Modifier
          .padding(4.dp)
          .graphicsLayer(
            scaleX = scaleEffect,
            scaleY = scaleEffect,
            transformOrigin = TopTrailing
          )
          .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(28.dp))
      ) {
        Row(
          Modifier.padding(8.dp)
        ) {
          Text(
            "❤️",
            Modifier
              .graphicsLayer(
                scaleX = scaleEffect, scaleY = scaleEffect,
                transformOrigin = BottomCenter, rotationZ = rotationEffect
              )
              .offset(x = leadingTextOffset),
            style = Typography.h4
          )
          Text(
            "\uD83D\uDC4D",
            Modifier
              .graphicsLayer(
                scaleX = scaleEffect,
                scaleY = scaleEffect,
                transformOrigin = BottomCenter
              )
              .offset(x = leadingTextOffset),
            style = Typography.h4
          )
          Text(
            "\uD83D\uDC4E",
            Modifier
              .graphicsLayer(
                scaleX = scaleEffect,
                scaleY = scaleEffect,
                transformOrigin = TopTrailing
              )
              .rotate(rotationEffect)
              .offset(x = leadingTextOffset),
            style = Typography.h4
          )
          Text(
            "\uD83D\uDE2D",
            Modifier
              .graphicsLayer(
                scaleX = scaleEffect,
                scaleY = scaleEffect,
                transformOrigin = BottomCenter
              )
              .rotate(rotationEffect),
            style = Typography.h4
          )
          Text(
            "\uD83D\uDE02",
            Modifier
              .graphicsLayer(
                scaleX = scaleEffect,
                scaleY = scaleEffect,
                transformOrigin = BottomTrailing
              )
              .offset(x = trailingTextOffset),
            style = Typography.h4
          )
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(200.dp)
          .background(MaterialTheme.colors.background)
      ) {
        AnmolVerma(Modifier.align(Alignment.Center))
      }
    }
  }
}

/** Underdamped spring (damping ratio 0.35) shared by every property so they bounce in sync. */
private fun <T> reactionSpring(): SpringSpec<T> = spring(dampingRatio = 0.35f, stiffness = 270f)

// Note: the heart originally used a "bottomLeading" origin that was in fact bottom-center;
// the value is kept as-is to preserve the look.
private val BottomCenter = TransformOrigin(0.5f, 1f)
private val BottomTrailing = TransformOrigin(1f, 1f)
private val TopTrailing = TransformOrigin(1f, 0f)
