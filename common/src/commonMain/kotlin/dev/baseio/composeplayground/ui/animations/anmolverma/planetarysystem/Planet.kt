package dev.baseio.composeplayground.ui.animations.anmolverma.planetarysystem

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Gap, in px, between a planet's surface and its moon's orbit. */
private const val MOON_ORBIT_GAP = 5f

/**
 * A body on a circular orbit around ([startX], [startY]).
 *
 * @param velocity angular speed in radians per frame; `0` keeps the body fixed (the sun).
 * @param orbitRadius distance from the orbit centre, in px.
 * @param isForward `true` for clockwise (screen coordinates, y down), `false` for counter-clockwise.
 */
class Planet(
  var x: Float,
  var y: Float,
  val radius: Float,
  val planetColor: Color,
  private val velocity: Float,
  val orbitRadius: Float,
  val isForward: Boolean = true
) {
  var radian: Float = 0f
  val moon = Moon()
  val startX = x
  val startY = y

  init {
    moon.prepare(this)
  }

  /** Advances the planet (and its moon) by one frame along its orbit. */
  fun update() {
    if (this.velocity > 0) {
      this.updateMoon()
      when {
        isForward -> {
          this.radian += this.velocity
        }
        else -> {
          this.radian -= this.velocity
        }
      }
      // Polar to cartesian: point on a circle of radius orbitRadius around the start position.
      this.x = (this.startX + cos(this.radian.toDouble()) * this.orbitRadius).toFloat()
      this.y = (this.startY + sin(this.radian.toDouble()) * this.orbitRadius).toFloat()
    }
  }
}

private fun Planet.updateMoon() {
  moon.radian += moon.velocity
  moon.x =
    (this.x + cos(moon.radian.toDouble()) * (this.radius + MOON_ORBIT_GAP)).toFloat()
  moon.y =
    (this.y + sin(moon.radian.toDouble()) * (this.radius + MOON_ORBIT_GAP)).toFloat()
}

/**
 * The sun plus nine planets, all orbiting [centerOffset]. Sizes and orbit radii are in px and are
 * stylised, not to scale.
 */
class SolarSystem(private val centerOffset: Offset) {
  val planets by lazy {
    val planets = mutableListOf<Planet>()
    planets.add(
      getPlanetForOptions(
        centerOffset.x,
        centerOffset.y,
        radius = 35f,
        velocity = 0f,
        orbitRadius = 0f,
        color = Color(0xfff9d71c), isForward = true
      )
    ) // sun
    planets.add(
      getPlanetForOptions(
        centerOffset.x,
        centerOffset.y,
        radius = 5f,
        color = Color.Gray,
        velocity = 20f,
        orbitRadius = 65f,
        isForward = false
      )
    ) // mercury
    planets.add(
      getPlanetForOptions(
        centerOffset.x,
        centerOffset.y,
        radius = 10f,
        color = Color(0xffFFA500),
        velocity = 10f,
        orbitRadius = 90f,
        isForward = true
      )
    ) // venus
    planets.add(
      getPlanetForOptions(
        centerOffset.x,
        centerOffset.y,
        radius = 15f,
        color = Color.Blue,
        velocity = 5f,
        orbitRadius = 125f,
        isForward = false
      )
    ) // earth
    planets.add(
      getPlanetForOptions(
        centerOffset.x,
        centerOffset.y,
        radius = 20f,
        color = Color.Red,
        velocity = 7f,
        orbitRadius = 175f,
        isForward = true
      )
    ) // mars
    planets.add(
      getPlanetForOptions(
        centerOffset.x,
        centerOffset.y,
        radius = 25f,
        color = Color(0xffFFA500),
        velocity = 5f,
        orbitRadius = 225f,
        isForward = true
      )
    ) // jupiter
    planets.add(
      getPlanetForOptions(
        centerOffset.x,
        centerOffset.y,
        radius = 20f,
        color = Color(0xfff9d71c),
        velocity = 4f,
        orbitRadius = 275f,
        isForward = true
      )
    ) // saturn
    planets.add(
      getPlanetForOptions(
        centerOffset.x,
        centerOffset.y,
        radius = 15f,
        color = Color.Blue,
        velocity = 10f,
        orbitRadius = 325f,
        isForward = true
      )
    ) // uranus
    planets.add(
      getPlanetForOptions(
        centerOffset.x,
        centerOffset.y,
        radius = 25f,
        color = Color(0xff800080),
        velocity = 15f,
        orbitRadius = 375f,
        isForward = true
      )
    ) // neptune
    planets.add(
      getPlanetForOptions(
        centerOffset.x,
        centerOffset.y,
        radius = 18f,
        color = Color.Gray,
        velocity = 10f,
        orbitRadius = 450f,
        isForward = false
      )
    ) // pluto
    planets
  }

  private fun getPlanetForOptions(
    centerX: Float,
    centerY: Float,
    radius: Float,
    color: Color,
    velocity: Float,
    orbitRadius: Float,
    isForward: Boolean
  ): Planet {
    return Planet(
      centerX,
      centerY,
      radius,
      color,
      velocity / 1000, // the table above uses milli-radians per frame
      orbitRadius, isForward = isForward
    )
  }
}

/** A small satellite that circles its [Planet] at a random angular speed. */
class Moon {
  var x: Float = 0f
  var y: Float = 0f
  var radian: Float = 0f
  var velocity: Float = 0f

  fun prepare(planet: Planet) {
    this.x = planet.x + planet.orbitRadius + planet.radius
    this.y = planet.y
    this.radian = 0f
    // Random speed in roughly [0.0033, 0.0367] radians per frame.
    this.velocity = (Random.nextFloat() + 0.1).div(30).toFloat()
  }
}

