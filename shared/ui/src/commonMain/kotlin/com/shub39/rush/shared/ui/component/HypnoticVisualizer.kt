/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.shub39.rush.shared.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.MeshGradientPainter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.ui.RushPreviewWrapper
import com.shub39.rush.shared.ui.generateGradientColors
import com.shub39.rush.shared.ui.lerp
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/** Number of mesh patches along the vertical axis. */
private const val ROWS = 3

/** Number of mesh patches along the horizontal axis. */
private const val COLUMNS = 3

/** Maximum vertex drift as a fraction of the drawing bounds. */
private const val WOBBLE = 0.12f

/** Duration of one seamless animation loop. */
private const val LOOP_MILLIS = 60_000

/** Phase used when the animation is disabled, so the frozen frame still looks composed. */
private const val STATIC_PHASE = 0.17f

/** Resolution divisor for the mesh. */
private const val DOWNSCALE = 4

private const val TAU = 6.2831855f

/** Animated mesh gradient background. */
@Composable
fun HypnoticVisualizer(
    modifier: Modifier = Modifier,
    colors: List<Color>,
    animated: Boolean = true,
) {
    if (colors.isEmpty()) return

    val phase: State<Float>? = rememberAnimatedPhase(animated)

    val painter =
        remember(colors, phase) {
            MeshGradientPainter(rows = ROWS, columns = COLUMNS, hasBicubicColor = true) {
                val time = phase?.value ?: STATIC_PHASE

                for (row in 0..ROWS) {
                    for (column in 0..COLUMNS) {
                        val fx = column / COLUMNS.toFloat()
                        val fy = row / ROWS.toFloat()

                        val driftX = sin((time + fy * 1.5f + fx * 0.5f) * TAU) * WOBBLE
                        val driftY = sin((time + fx * 1.7f - fy * 0.4f) * TAU) * WOBBLE

                        setVertex(
                            row = row,
                            column = column,
                            position =
                                Offset(
                                    x = if (column == 0 || column == COLUMNS) fx else fx + driftX,
                                    y = if (row == 0 || row == ROWS) fy else fy + driftY,
                                ),
                            color = colors.sampleColor(wave(fy * 0.55f + fx * 0.45f + time)),
                        )
                    }
                }
            }
        }

    Box(
        modifier =
            modifier.layout { measurable, constraints ->
                if (!constraints.hasBoundedWidth || !constraints.hasBoundedHeight) {
                    val placeable = measurable.measure(constraints)
                    return@layout layout(placeable.width, placeable.height) {
                        placeable.place(0, 0)
                    }
                }

                val width = constraints.maxWidth
                val height = constraints.maxHeight
                val placeable =
                    measurable.measure(
                        Constraints.fixed(
                            (width / DOWNSCALE).coerceAtLeast(1),
                            (height / DOWNSCALE).coerceAtLeast(1),
                        )
                    )

                layout(width, height) { placeable.place(0, 0) }
            }
    ) {
        Box(
            modifier =
                Modifier.graphicsLayer {
                        scaleX = DOWNSCALE.toFloat()
                        scaleY = DOWNSCALE.toFloat()
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
                    .paint(painter)
        )
    }
}

/** Infinite mesh phase, or null when not animated. */
@Composable
private fun rememberAnimatedPhase(animated: Boolean): State<Float>? {
    if (!animated) return null

    return rememberInfiniteTransition(label = "hypnotic")
        .animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = LOOP_MILLIS, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
            label = "phase",
        )
}

/** Maps [t] onto 0f..1f as a smooth cosine wave. */
private fun wave(t: Float): Float = (1f - cos(t * TAU)) / 2f

/** Samples this list of colours at [t] in `0f..1f`, interpolating between adjacent entries. */
private fun List<Color>.sampleColor(t: Float): Color {
    if (size == 1) return first()

    val scaled = t.coerceIn(0f, 1f) * (size - 1)
    val index = floor(scaled).toInt().coerceAtMost(size - 2)

    return lerp(this[index], this[index + 1], scaled - index)
}

@PreviewWrapper(RushPreviewWrapper::class)
@Preview(widthDp = 320, heightDp = 320)
@Composable
private fun HypnoticVisualizerPreview() {
    HypnoticVisualizer(
        modifier = Modifier.size(320.dp),
        colors = generateGradientColors(color1 = Color(0xFF0068B4), color2 = Color(0xFFB1D1F3)),
    )
}

@PreviewWrapper(RushPreviewWrapper::class)
@Preview(widthDp = 320, heightDp = 320)
@Composable
private fun HypnoticVisualizerFrozenPreview() {
    HypnoticVisualizer(
        modifier = Modifier.size(320.dp),
        colors = generateGradientColors(color1 = Color(0xFF0068B4), color2 = Color(0xFFB1D1F3)),
        animated = false,
    )
}
