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

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Creates a "glowing" background of specified [shape] and [color] only for android.
 *
 * [radius] is a provider so that callers animating it read the value in the draw phase: passing an
 * animated `Dp` directly would recompose the caller on every animation frame.
 */
expect fun Modifier.glowBackground(
    radius: () -> Dp,
    shape: Shape,
    color: Color,
    xShifting: () -> Dp = { 0.dp },
    yShifting: () -> Dp = { 0.dp },
): Modifier
