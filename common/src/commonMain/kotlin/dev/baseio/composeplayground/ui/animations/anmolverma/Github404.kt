package dev.baseio.composeplayground.ui.animations

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import dev.baseio.common.LocalWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import dev.baseio.common.PainterRes
import dev.baseio.composeplayground.contributors.AnmolVerma

/** Max vertical float distance (px) of the avatar and spaceship. */
private const val FloatDistancePx = 30f

/** Base scale applied to the scene's foreground images. */
private const val SpriteScale = 1.8f

/** How much the shadows grow per px of float, so they react as the objects bob. */
private const val ShadowScalePerPx = 0.02f

/**
 * A recreation of GitHub's animated "404 – This is not the web page you are looking for"
 * page: the Octocat avatar and its spaceship float up and down over a desert scene while
 * their shadows grow and shrink, and the background slowly "breathes" (zooms in and out).
 *
 * Techniques: a single [rememberInfiniteTransition] with two `animateFloat` loops
 * (float offset and background scale, deliberately out of phase via `delayMillis`),
 * layered [Image]s positioned with the lambda form of `Modifier.offset` (layout-phase only,
 * no recomposition of the image itself) and `Modifier.scale` for parallax-like depth.
 */
@Composable
fun Github404() {
    val infiniteTransition = rememberInfiniteTransition()
    val yFactor by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = FloatDistancePx,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, delayMillis = 0, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val bgImageScaleFactor by infiniteTransition.animateFloat(
        initialValue = 1.3f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, delayMillis = 500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val width = with(LocalDensity.current) {
        LocalWindow.current.screenWidthDp.toPx()
    }
    val height = with(LocalDensity.current) {
        LocalWindow.current.screenHeightDp.toPx()
    }

    // Anchor point (screen centre, px) that every sprite is positioned relative to.
    // Recomputed from the window size so the scene follows window resizes/rotation.
    val anchorX = width / 2
    val anchorY = height / 2

    Box(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colors.background)
    ) {

        Box(Modifier.fillMaxSize()) {
            BackgroundImageGithub(bgImageScaleFactor)
            // The "404" text bobs opposite to the avatar/spaceship (+yFactor vs -yFactor).
            PositionedImage(PainterRes.notfound(), anchorX - 480, anchorY + yFactor - 130, SpriteScale)
            PositionedImage(PainterRes.deserthome1(), anchorX + 680, anchorY - 220, 1.5f)
            PositionedImage(PainterRes.deserthome1(), anchorX + 190, anchorY - 180, 2.8f)
            // Shadows scale up as their object rises, faking depth.
            PositionedImage(
                PainterRes.spshipshadow(),
                anchorX + 80,
                anchorY + 180 - yFactor,
                SpriteScale + yFactor * ShadowScalePerPx
            )
            PositionedImage(PainterRes.spaceship(), anchorX + 80, anchorY + 30 - yFactor, SpriteScale)
            PositionedImage(
                PainterRes.avatarshadow(),
                anchorX - 180,
                anchorY + 210,
                SpriteScale + yFactor * ShadowScalePerPx
            )
            GithubAvatar(anchorX - 180, anchorY - yFactor)
        }

        Box(
            modifier = Modifier
                .scale(0.6f)
                .align(Alignment.BottomEnd)
                .background(MaterialTheme.colors.background.copy(alpha = 0.4f))
        ) {
            AnmolVerma(Modifier.align(Alignment.Center))
        }
    }
}

/** Draws [painter] with its top-left at ([x], [y]) px, scaled by [scale] around its centre. */
@Composable
private fun PositionedImage(
    painter: Painter,
    x: Float,
    y: Float,
    scale: Float
) {
    Image(
        painter = painter,
        contentDescription = null,
        modifier = Modifier
            .offset { IntOffset(x.toInt(), y.toInt()) }
            .scale(scale)
    )
}

/** The GitHub Octocat avatar, placed at ([githubAvatarX], [githubAvatarY]) px. Also reused by `RandomFlutterCopy`. */
@Composable
fun GithubAvatar(
    githubAvatarX: Float,
    githubAvatarY: Float
) {
    PositionedImage(PainterRes.githubavatar(), githubAvatarX, githubAvatarY, SpriteScale)
}

/** Full-screen cropped desert background, scaled by [bgImageScaleFactor]. */
@Composable
fun BackgroundImageGithub(bgImageScaleFactor: Float) {
    Image(
        painter = PainterRes.background(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxSize()
            .scale(bgImageScaleFactor)
    )
}
