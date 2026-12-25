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
package com.shub39.rush.shared.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.materialkolor.ktx.blend

expect fun hypnoticAvailable(): Boolean

expect fun blurAvailable(): Boolean

expect fun agslAvailable(): Boolean

expect suspend fun Clipboard.copyToClipboard(text: String)

fun Map<Int, String>.sortMapByKeys(take: Int = 16): Map<Int, String> {
    val sortedEntries = this.entries.toList().sortedBy { it.key }.take(take)
    val sortedMap = LinkedHashMap<Int, String>()
    for ((key, value) in sortedEntries) {
        sortedMap[key] = value
    }
    return sortedMap
}

fun generateGradientColors(
    color1: Color,
    color2: Color,
    steps: Int = 6,
    variety: Boolean = true,
): List<Color> {
    val colors = buildList {
        for (i in 0 until steps) {
            val t = i / (steps - 1).toFloat()
            val interpolatedColor = lerp(color1, color2, t)
            add(interpolatedColor)
        }
        if (variety) {
            val blend = 0.2f

            listOf(Color.Blue, Color.Red, Color.Green).forEach {
                add(color1.blend(it, blend))
                add(color2.blend(it, blend))
            }
        }
    }

    return colors
}

fun lerp(color1: Color, color2: Color, t: Float): Color {
    val r = (color1.red * (1 - t) + color2.red * t).coerceIn(0f, 1f)
    val g = (color1.green * (1 - t) + color2.green * t).coerceIn(0f, 1f)
    val b = (color1.blue * (1 - t) + color2.blue * t).coerceIn(0f, 1f)
    val a = (color1.alpha * (1 - t) + color2.alpha * t).coerceIn(0f, 1f)

    return Color(r, g, b, a)
}

/** Default height of the fade at each edge, as a fraction of the height of the content. */
private const val DefaultFadeHeightFraction = 0.1f

/**
 * The specs for the default fade height, built once. Every call site takes the defaults, so the
 * gradient and its stops no longer land on the heap on each recomposition that applies this.
 */
private val DefaultBottomBlurSpec: BlurRadiusSpec =
    BlurRadiusSpec.verticalGradient(
        listOf(
            BlurStop(0f, 6.dp),
            BlurStop(DefaultFadeHeightFraction, 0.dp),
            BlurStop(1 - DefaultFadeHeightFraction, 0.dp),
            BlurStop(1f, 6.dp),
        )
    )

private val DefaultTopBlurSpec: BlurRadiusSpec =
    BlurRadiusSpec.verticalGradient(
        listOf(BlurStop(0f, 6.dp), BlurStop(DefaultFadeHeightFraction, 0.dp), BlurStop(1f, 0.dp))
    )

// fades the top of the composable to the bottom
fun Modifier.fadeTopToBottom(
    fadeHeightFraction: Float = DefaultFadeHeightFraction,
    bottom: Boolean = true,
    progressiveBlur: Boolean = true,
): Modifier {
    require(fadeHeightFraction in 0f..1f) {
        "fadeHeightFraction must be between 0f and 1f, got $fadeHeightFraction"
    }

    val faded =
        this.graphicsLayer { alpha = 0.99f }
            .drawWithCache {
                val fadeHeight = size.height * fadeHeightFraction
                val gradient =
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black),
                        tileMode = TileMode.Clamp,
                        startY = 0f,
                        endY = fadeHeight,
                    )
                onDrawWithContent {
                    drawContent()
                    drawRect(brush = gradient, blendMode = BlendMode.DstIn)
                }
            }

    // The alpha fade above is what fades the content out at the edges, so it is always applied. The
    // blur on top of it is the expensive part and can be turned off in the Look and Feel settings.
    if (!progressiveBlur) return faded

    val spec =
        if (fadeHeightFraction == DefaultFadeHeightFraction) {
            if (bottom) DefaultBottomBlurSpec else DefaultTopBlurSpec
        } else {
            fadeBlurSpec(fadeHeightFraction, bottom)
        }

    return faded.blur(blurRadiusSpec = spec, edgeTreatment = BlurredEdgeTreatment.Unbounded)
}

private fun fadeBlurSpec(fadeHeightFraction: Float, bottom: Boolean): BlurRadiusSpec =
    if (!bottom) {
        BlurRadiusSpec.verticalGradient(
            listOf(BlurStop(0f, 6.dp), BlurStop(fadeHeightFraction, 0.dp), BlurStop(1f, 0.dp))
        )
    } else {
        BlurRadiusSpec.verticalGradient(
            listOf(
                BlurStop(0f, 6.dp),
                BlurStop(fadeHeightFraction, 0.dp),
                BlurStop(1 - fadeHeightFraction, 0.dp),
                BlurStop(1f, 6.dp),
            )
        )
    }

fun Modifier.rotateVertically(clockwise: Boolean = true): Modifier {
    val rotate = rotate(if (clockwise) 90f else -90f)

    val adjustBounds = layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(placeable.height, placeable.width) {
            placeable.place(
                x = -(placeable.width / 2 - placeable.height / 2),
                y = -(placeable.height / 2 - placeable.width / 2),
            )
        }
    }
    return rotate then adjustBounds
}

fun Modifier.conditional(condition: Boolean, modifier: Modifier.() -> Modifier): Modifier {
    return if (condition) {
        then(modifier(Modifier))
    } else {
        this
    }
}

@Composable
fun pxToSp(px: Int): TextUnit {
    val density = LocalDensity.current
    return with(density) { px.toSp() }
}

@Composable
fun pxToDp(px: Int): Dp {
    val density = LocalDensity.current
    return with(density) { px.toDp() }
}

@Composable
fun TextStyle.fromPx(
    fontSize: Int,
    letterSpacing: Int,
    lineHeight: Int,
    fontWeight: FontWeight = FontWeight.Normal,
): TextStyle {
    return copy(
        fontSize = pxToSp(fontSize),
        letterSpacing = pxToSp(letterSpacing),
        lineHeight = pxToSp(lineHeight),
        fontWeight = fontWeight,
    )
}
