package dev.baseio.composeplayground.ui.animations.anmolverma.pulltorefresh.particlesystem

import androidx.compose.ui.geometry.Offset
import kotlin.random.Random

/** A single star: [scale] is used as its radius in px. */
data class Particle(
  var alpha: Float,
  var pos: Offset,
  var scale: Float,
)

/** Minimal particle-system contract: create particles once, then mutate them on [update]. */
abstract class ParticleSystem {
  abstract val viewPortWidth: Float
  abstract val viewPortHeight: Float
  abstract val particleCount: Int

  abstract suspend fun update()
  abstract fun prepare(): List<Particle>
}

/** Returns a random point `[x, y]` inside the given rectangle. */
fun getRandomVect(
  minX: Float,
  minY: Float,
  maxX: Float,
  maxY: Float,
  random: Random,
): FloatArray {
  val result = FloatArray(2)
  result[0] = (random.nextDouble() * (maxX - minX) + minX).toFloat()
  result[1] = (random.nextDouble() * (maxY - minY) + minY).toFloat()
  return result
}
