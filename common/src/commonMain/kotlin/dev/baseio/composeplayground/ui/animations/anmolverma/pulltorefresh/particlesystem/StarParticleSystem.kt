package dev.baseio.composeplayground.ui.animations.anmolverma.pulltorefresh.particlesystem

import androidx.compose.ui.geometry.Offset
import kotlin.random.Random

/**
 * Stars scattered over a viewport. Positions are fixed (seeded by [particleCount] so the layout
 * is stable between runs); [update] re-randomises every star's radius and alpha to twinkle.
 */
class StarParticleSystem(
  override val viewPortWidth: Float,
  override val viewPortHeight: Float,
  override val particleCount: Int
) : ParticleSystem() {

  private val random = Random(particleCount)

  val particles by lazy {
    prepare()
  }

  /** Re-randomises every star once. The caller decides how often to call this. */
  override suspend fun update() {
    particles.forEach {
      it.scale = Random.nextDouble(1.0, 3.0).toFloat()
      it.alpha = Random.nextDouble(0.0, 1.0).toFloat()
    }
  }

  override fun prepare(): List<Particle> {
    val particles = mutableListOf<Particle>()
    repeat(particleCount) {
      val position = getRandomVect(0f, 0f, viewPortWidth, viewPortHeight, random)
      val particle =
        Particle(
          alpha = 1f,
          pos = Offset(position[0], position[1]),
          scale = Random.nextDouble(1.0, 3.0).toFloat()
        )
      particles.add(particle)
    }
    return particles
  }
}
