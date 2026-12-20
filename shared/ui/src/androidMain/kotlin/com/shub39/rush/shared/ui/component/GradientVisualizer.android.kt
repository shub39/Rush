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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.shub39.rush.shared.core.dataclasses.WaveColors
import io.gitlab.bpavuk.viz.bassBucket
import kotlin.math.absoluteValue

/**
 * Gradient visualizer. Intended to be used as a background for currently playing music.
 *
 * @param waveData - A list of Byte values within a -128..127 range. Each value represents a
 *   separate wave point
 * @param modifier - usual modifier
 */
@Composable
actual fun GradientVisualizer(waveData: List<Byte>?, modifier: Modifier, colors: WaveColors) {
    if (waveData.isNullOrEmpty()) return

    // One pass, and no second list just to read the maximum.
    val bassPeak =
        remember(waveData) { waveData.bassBucket().maxOfOrNull { it.toInt().absoluteValue } ?: 0 }

    val bassMax by
        animateFloatAsState(
            targetValue = bassPeak.toFloat(),
            animationSpec = spring(stiffness = 25f),
            label = "bass",
        )

    val backgroundColor = remember(colors) { Color(colors.cardBackground) }
    val waveColor = remember(colors) { Color(colors.cardWaveBackground) }

    // Only the two stop positions move with the bass; the colours were being rebuilt from their
    // argb values on every frame, and the animated read now happens in the draw phase.
    Box(
        modifier.drawWithCache {
            onDrawBehind {
                drawRect(
                    brush =
                        Brush.verticalGradient(
                            0f to backgroundColor,
                            1f - (bassMax / 128f) to waveColor,
                            1f to waveColor,
                        )
                )
            }
        }
    )
}
