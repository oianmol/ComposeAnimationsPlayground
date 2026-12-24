package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import dev.baseio.common.LocalWindow
import dev.baseio.composeplayground.contributors.NetworkImageBox

private val discBackground = Color(229, 236, 229)

private val colorRedStart = Color(230, 100, 91)

private val innerDisc = Color(52, 46, 45)

private const val ALBUM_ART_URL =
    "https://wpimg.pixelied.com/blog/wp-content/uploads/2021/06/15134504/Spotify-Cover-Art-with-Text-Aligned-480x480.png"

/** Time (ms) for one full revolution of the record. */
private const val DISC_REVOLUTION_MS = 6000

/**
 * A music-player screen with a spinning vinyl record peeking in from the right and a curved,
 * draggable list of album covers wrapping around it, over a blurred album-art backdrop.
 *
 * Techniques:
 * - [rememberInfiniteTransition] driving a linear 0-360 degree rotation of the record.
 * - Layered [Box] composition: blurred background ([blur]), a radial-gradient vinyl [Surface]
 *   with elevation, and a circular-clipped album label.
 * - [CircularList], a custom [androidx.compose.ui.layout.Layout] with fling physics that places
 *   items along an arc.
 *
 * Interaction: drag the album list vertically. Album art is loaded from the network.
 */
@Composable
fun GramophoneDisc(modifier: Modifier = Modifier) {

    val screenHeight = LocalWindow.current.screenHeightDp
    val screenWidth = LocalWindow.current.screenWidthDp
    val gramophoneSize = screenHeight / 3

    val centerOffset = DpOffset(screenWidth.div(2), screenHeight.div(2))

    // Put the disc's top-left slightly right of the screen center so the (scaled-up) record
    // overflows the right edge, vertically centered.
    val xOffset = centerOffset.x.plus(gramophoneSize.div(4))
    val yOffset = centerOffset.y.minus(gramophoneSize.div(2))

    val infiniteRotate = rememberInfiniteTransition()
    val rotateAnimation by infiniteRotate.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = DISC_REVOLUTION_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier = modifier
            .background(discBackground)
    ) {
        AlbumArtBackground()
        BlurredAlbumArt()
        OuterRing(xOffset, yOffset, gramophoneSize, rotateAnimation)
        InnerRing(xOffset, yOffset, gramophoneSize, rotateAnimation)
        AlbumSongsList()
    }
}

@Composable
private fun AlbumArtBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorRedStart)
    )
}

@Composable
private fun AlbumSongsList() {
    CircularList(
        modifier = Modifier.fillMaxSize(),
        circularFraction = -0.50f,
    ) {
        repeat(10) {
            Album()
        }
    }
}

@Composable
private fun Album() {
    NetworkImageBox(
        imageUrl = ALBUM_ART_URL,
        modifier = Modifier,
    )
}

@Composable
private fun BlurredAlbumArt() {
    NetworkImageBox(
        imageUrl = ALBUM_ART_URL,
        modifier = Modifier
            .fillMaxSize()
            .blur(16.dp),
    )
}

/** The record's center label: the album art clipped to a circle, spinning with the disc. */
@Composable
private fun InnerRing(
    xOffset: Dp,
    yOffset: Dp,
    gramophoneSize: Dp,
    rotateAnimation: Float
) {
    NetworkImageBox(
        imageUrl = ALBUM_ART_URL,
        modifier = Modifier
            .size(gramophoneSize)
            .offset(x = xOffset, y = yOffset)
            .clip(shape = CircleShape)
            .rotate(rotateAnimation)
    )
}

/** The vinyl itself: a translucent dark radial gradient, scaled up around the label. */
@Composable
private fun OuterRing(
    xOffset: Dp,
    yOffset: Dp,
    gramophoneSize: Dp,
    rotateAnimation: Float
) {
    Surface(
        modifier = Modifier
            .offset(x = xOffset, y = yOffset)
            .size(gramophoneSize)
            .scale(2.3f)
            .rotate(rotateAnimation),
        elevation = 8.dp,
        shape = CircleShape,
        color = Color.Transparent,
        contentColor = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.radialGradient(
                        colorStops = arrayOf(
                            Pair(0f, innerDisc.copy(alpha = 0.8f)),
                            Pair(0.2f, innerDisc.copy(alpha = 0.5f)),
                            Pair(0.4f, innerDisc.copy(alpha = 0.6f)),
                            Pair(0.6f, innerDisc.copy(alpha = 0.8f)),
                            Pair(0.8f, innerDisc.copy(alpha = 0.95f)),
                            Pair(1f, innerDisc.copy(alpha = 1f)),
                        )
                    ),
                    shape = CircleShape
                )
        )
    }
}
