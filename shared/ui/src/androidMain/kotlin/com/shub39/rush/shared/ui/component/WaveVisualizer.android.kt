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

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.shub39.rush.shared.core.dataclasses.WaveColors
import io.gitlab.bpavuk.viz.bassBucket
import io.gitlab.bpavuk.viz.midBucket
import io.gitlab.bpavuk.viz.trebleBucket
import kotlin.math.absoluteValue

// TODO: handle errors more gracefully. among solutions:
//  - make waveData a part of LyricsState or, even better, make it globally accessible
//  - provide fallback animation

/**
 * Wave visualizer. Intended to be used as a background for currently playing music.
 *
 * @param waveData - A list of Int values within a 0..128 range. Each value represents a separate
 *   wave point
 */
@Composable
actual fun WaveVisualizer(waveData: List<Byte>?, colors: WaveColors, modifier: Modifier) {
    if (waveData.isNullOrEmpty()) return

    // One pass per bucket. Mapping each bucket into a second list only to read its maximum was
    // three throwaway lists on every fft frame.
    val bassPeak =
        remember(waveData) { waveData.bassBucket().maxOfOrNull { it.toInt().absoluteValue } ?: 0 }
    val midPeak =
        remember(waveData) { waveData.midBucket().maxOfOrNull { it.toInt().absoluteValue } ?: 0 }
    val treblePeak =
        remember(waveData) { waveData.trebleBucket().maxOfOrNull { it.toInt().absoluteValue } ?: 0 }

    val bassMax by
        animateFloatAsState(
            targetValue = bassPeak.toFloat(),
            animationSpec =
                spring(
                    stiffness = Spring.StiffnessVeryLow,
                    dampingRatio = Spring.DampingRatioNoBouncy,
                ),
            label = "bass",
        )
    val midMax by
        animateFloatAsState(
            targetValue = midPeak.toFloat(),
            animationSpec =
                spring(
                    stiffness = Spring.StiffnessVeryLow,
                    dampingRatio = Spring.DampingRatioNoBouncy,
                ),
            label = "mid",
        )
    val trebleMax by
        animateFloatAsState(
            targetValue = treblePeak.toFloat(),
            animationSpec =
                spring(
                    stiffness = Spring.StiffnessVeryLow,
                    dampingRatio = Spring.DampingRatioNoBouncy,
                ),
            label = "treble",
        )

    val waveColor = remember(colors) { Color(colors.cardWaveBackground) }

    // The path is allocated once per size and rewound each frame, and the animated values are read
    // in the draw phase, so a frame no longer puts a path and a colour on the heap.
    Box(
        modifier.drawWithCache {
            val path = Path()

            onDrawBehind {
                val width = size.width
                val height = size.height / 2

                path.rewind()
                path.moveTo(0f, size.height)
                path.lineTo(0f, height * (1 - midMax / 128f))
                path.cubicTo(
                    width / 4,
                    height * (1 - midMax / 128f),
                    width / 4,
                    height * (1 - bassMax / 128f),
                    width / 2,
                    height * (1 - bassMax / 128f),
                )
                path.cubicTo(
                    width * 3 / 4,
                    height * (1 - bassMax / 128f),
                    width * 3 / 4,
                    height * (1 - trebleMax / 128f),
                    width,
                    height * (1 - trebleMax / 128f),
                )
                path.lineTo(width, size.height)
                path.close()

                drawPath(path = path, color = waveColor)
            }
        }
    )
}
