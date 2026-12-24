package dev.baseio.composeplayground.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.baseio.composeplayground.ui.animations.*
import dev.baseio.composeplayground.ui.animations.anmolverma.*
import dev.baseio.composeplayground.ui.animations.anmolverma.googleio2022.GoogleIO
import dev.baseio.composeplayground.ui.animations.anmolverma.loadingindicators.LoadingPreviewView
import dev.baseio.composeplayground.ui.animations.anmolverma.planetarysystem.PlanetarySystem
import dev.baseio.composeplayground.ui.animations.anmolverma.pulltorefresh.PullToRefreshOne

/**
 * A single entry in the playground: a human readable [title] shown in the overlay
 * and the [content] that renders the animation full screen.
 */
class Showcase(val title: String, val content: @Composable () -> Unit)

/**
 * Root screen of the playground. Shows one [Showcase] at a time, full screen, with
 * previous / next buttons on either edge and a title chip with the current position.
 *
 * Navigation wraps around, so the last animation leads back to the first. Switching
 * cross-fades between animations with [AnimatedContent]; each animation is disposed
 * when it leaves, so its infinite transitions and coroutines are cancelled.
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AnimationsPager(modifier: Modifier = Modifier) {
    var currentIndex by remember { mutableStateOf(0) }
    val count = showcases.size

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentIndex,
            transitionSpec = { fadeIn() with fadeOut() },
            modifier = Modifier.fillMaxSize()
        ) { index ->
            Box(Modifier.fillMaxSize()) {
                showcases[index].content()
            }
        }

        Text(
            text = "${currentIndex + 1} / $count  ·  ${showcases[currentIndex].title}",
            color = Color.White,
            style = MaterialTheme.typography.subtitle2,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .background(NavScrim, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        )

        PagerButton(
            onClick = { currentIndex = (currentIndex - 1 + count) % count },
            modifier = Modifier.align(Alignment.CenterStart),
            isNext = false
        )
        PagerButton(
            onClick = { currentIndex = (currentIndex + 1) % count },
            modifier = Modifier.align(Alignment.CenterEnd),
            isNext = true
        )
    }
}

private val NavScrim = Color.Black.copy(alpha = 0.4f)

@Composable
private fun PagerButton(onClick: () -> Unit, modifier: Modifier, isNext: Boolean) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .padding(8.dp)
            .background(NavScrim, CircleShape)
    ) {
        Icon(
            imageVector = if (isNext) Icons.Default.ArrowForward else Icons.Default.ArrowBack,
            contentDescription = if (isNext) "Next animation" else "Previous animation",
            tint = Color.White
        )
    }
}

/** Wraps [content] in a full-size box and centers it. */
@Composable
private fun Centered(content: @Composable (Modifier) -> Unit) {
    Box(Modifier.fillMaxSize()) {
        content(Modifier.align(Alignment.Center))
    }
}

/** Every animation in the playground, in the order the pager shows them. */
val showcases: List<Showcase> = listOf(
    Showcase("Netflix Splash") { NetflixSplashAnim() },
    Showcase("macOS Dock") { MacOsxDock() },
    Showcase("iOS Sleep Schedule") { IOSSleepSchedule() },
    Showcase("Loading Indicators") { LoadingPreviewView(Modifier.fillMaxSize()) },
    Showcase("Pull To Refresh (Yalantis)") { PullToRefreshOne() },
    Showcase("Flutter Copy") { RandomFlutterCopy() },
    Showcase("Glowing Ring Loader") { Centered { GlowingRingLoader(it) } },
    Showcase("Yahoo Weather Sun & Moon") { Centered { YahooWeatherAndSun(it) } },
    Showcase("Twitter Splash") { TwitterSplashAnimation() },
    Showcase("Android Dev MAD Skills") { AndroidMadSkills() },
    Showcase("Shooting Stars") { ShootingStarsAnimation() },
    Showcase("Netflix Intro") { NetflixIntroAnimation() },
    Showcase("Google I/O 2022") { GoogleIO() },
    Showcase("GitHub 404") { Github404() },
    Showcase("Scaling Rotating Loader") { ScalingRotatingLoader() },
    Showcase("Planetary System") { Centered { PlanetarySystem(it) } },
    Showcase("Like Button") { Centered { LikeAnimation(it) } },
    Showcase("Slack Splash") { SlackAnimation() },
    Showcase("Diwali Flame") { DiwaliFlame() },
    Showcase("Chat Message Reactions") { Centered { ChatMessageReactions(it) } },
    Showcase("Menu To Close") { Centered { MenuToClose(it) } },
    Showcase("Toolbar Control") { CoolToolbarControl(Modifier.fillMaxSize()) },
    Showcase("Dribbble Circle Touch") { DribbleCircleTouch(Modifier.fillMaxSize()) },
    Showcase("Notification Bell") { Centered { BellAnimation(it) } },
    Showcase("Duolingo Owl") {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            DuolingoBird(Modifier.align(Alignment.Center))
        }
    },
)
