package dev.baseio.composeplayground.ui.animations.anmolverma.netflixanim

import androidx.compose.ui.graphics.Brush

/**
 * A single bristle (vertical strip) of a Netflix brush stroke, see [EffectBrush].
 *
 * @param left horizontal position as a percentage of the brush width.
 * @param width strip width (CSS percentage value, interpreted as px by [EffectBrush]).
 * @param background gradient painted on the strip.
 */
data class BrushFurModel(val left: Float, val width: Float, val background: Brush)
