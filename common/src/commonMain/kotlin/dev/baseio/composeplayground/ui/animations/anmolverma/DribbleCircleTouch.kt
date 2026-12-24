package dev.baseio.composeplayground.ui.animations.anmolverma

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * A Dribbble-style "touch burst": tapping the red button makes it (and its outline ring) swell on
 * a bouncy spring while ten outlined confetti shapes (triangles, circles, squares) shoot out
 * radially, spin, and spring back to the center.
 *
 * Techniques:
 * - [animateDpAsState] with high-bounce [spring]s for the pulsing circles.
 * - One set of [Animatable]s per particle (x, y, rotation) sequenced in a [LaunchedEffect] keyed
 *   on the open state: burst out, then spring back.
 * - Polar-to-cartesian placement (`cos`/`sin` of evenly spaced angles) and a custom
 *   [GenericShape] triangle.
 *
 * Interaction: tap the center circle to toggle; particles burst when it opens.
 */
@Composable
fun DribbleCircleTouch(modifier: Modifier = Modifier) {
    var isOpen by remember {
        mutableStateOf(false)
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(31, 34, 43))
    ) {
        RandomParticles(isOpen, Modifier.align(Alignment.Center))

        CenterCircle(
            isOpen,
            Modifier
                .align(Alignment.Center)
                .clickable {
                    isOpen = !isOpen
                }
        )
        OuterCircle(isOpen, Modifier.align(Alignment.Center))
    }
}

@Composable
private fun RandomParticles(open: Boolean, modifier: Modifier) {
    // Particles are positioned relative to the center-aligned parent, so they start at (0, 0).
    val particles = remember { dribbleCircleParticles() }

    particles.forEach {
        DrawParticle(open, modifier, it)
    }
}

@Composable
private fun DrawParticle(open: Boolean, modifier: Modifier, dribbleParticle: DribbleParticle) {
    val animateX = remember {
        Animatable(dribbleParticle.posX)
    }
    val animateY = remember {
        Animatable(dribbleParticle.posY)
    }
    val rotation = remember {
        Animatable(0f)
    }

    LaunchedEffect(open) {
        // When opening, fly out along the particle's angle and then spring back to the start;
        // when closing, the particle simply stays home and spins.
        launch {
            val finalValue = if (!open) dribbleParticle.posX else dribbleParticle.finalX().toFloat()
            animateX.animateTo(finalValue, particleSpring())
            animateX.animateTo(dribbleParticle.posX, particleSpring())
        }
        launch {
            val finalValue = if (!open) dribbleParticle.posY else dribbleParticle.finalY().toFloat()
            animateY.animateTo(finalValue, particleSpring())
            animateY.animateTo(dribbleParticle.posY, particleSpring())
        }
        launch {
            rotation.animateTo(
                if (rotation.value == 0f) 360f else 0f, particleSpring()
            )
        }
    }

    Box(
        modifier = modifier
            // Rotating before offsetting also swings the offset vector, so particles swirl.
            .rotate(rotation.value)
            .offset {
                IntOffset(animateX.value.toInt(), animateY.value.toInt())
            }
            .border(
                shape = dribbleParticle.shape,
                color = dribbleParticle.color,
                width = dribbleParticle.borderWidth
            )
            .size(dribbleParticle.shapeSize)
    )
}

private fun particleSpring(): SpringSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioHighBouncy,
    stiffness = Spring.StiffnessLow
)

/** Distance (px) a particle travels from the center at the peak of the burst. */
private const val BURST_RADIUS_PX = 250f

private const val PARTICLE_COUNT = 10

private fun DribbleParticle.finalX(): Double {
    return this.posX + cos(this.angle.toDouble().toRadians()) * BURST_RADIUS_PX
}

private fun DribbleParticle.finalY(): Double {
    return this.posY + sin(this.angle.toDouble().toRadians()) * BURST_RADIUS_PX
}

/** Converts degrees to radians. Also used by other animations in this package. */
fun Double.toRadians(): Double {
    return this * PI / 180
}

private val particleColors = listOf(
    Color(202, 141, 149),
    Color(197, 65, 80),
    Color(190, 64, 79),
)

private val particleShapes = listOf<Shape>(
    // Isosceles triangle: top-center -> bottom-right -> bottom-left.
    GenericShape { size, _ ->
        moveTo(size.width / 2f, 0f)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
    },
    CircleShape,
    RoundedCornerShape(0),
)

private val particleSizes = listOf(16, 20, 24)

@Composable
private fun OuterCircle(openRequested: Boolean, modifier: Modifier) {
    val circleSize by animateDpAsState(
        targetValue = if (openRequested) 90.dp else 70.dp,
        animationSpec = outerCircleSpring()
    )

    Box(
        modifier = modifier
            .border(2.dp, Color(219, 72, 88), CircleShape)
            .size(circleSize)
    )
}

@Composable
private fun CenterCircle(openRequested: Boolean, modifier: Modifier) {
    val circleSize by animateDpAsState(
        targetValue = if (openRequested) 70.dp else 50.dp,
        animationSpec = centerCircleSpring()
    )

    Box(
        modifier = modifier
            .background(Color(219, 72, 88), shape = CircleShape)
            .size(circleSize)
    )
}

private fun outerCircleSpring(): SpringSpec<Dp> =
    spring(
        dampingRatio = Spring.DampingRatioHighBouncy,
        stiffness = Spring.StiffnessLow
    )

private fun centerCircleSpring(): SpringSpec<Dp> =
    spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )

/** Builds [PARTICLE_COUNT] particles evenly spaced around a circle with random styling. */
private fun dribbleCircleParticles(): List<DribbleParticle> {
    val angleStep = 360f / PARTICLE_COUNT
    return List(PARTICLE_COUNT) { index ->
        DribbleParticle(
            posX = 0f,
            posY = 0f,
            angle = index * angleStep,
            shape = particleShapes.random(),
            color = particleColors.random(),
            borderWidth = Random.nextDouble(0.5, 2.5).dp,
            shapeSize = particleSizes.random().dp
        )
    }
}

private data class DribbleParticle(
    val posX: Float,
    val posY: Float,
    val angle: Float,
    val shape: Shape,
    val color: Color,
    val borderWidth: Dp,
    val shapeSize: Dp
)
