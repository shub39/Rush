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

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.window.core.layout.WindowSizeClass
import kotlin.math.roundToInt

/** Window size class of the whole window. */
val LocalWindowSizeClass: ProvidableCompositionLocal<WindowSizeClass> = staticCompositionLocalOf {
    error("No window size class provided")
}

/** Whether this content is one pane of a split scene. */
val LocalInSplitPane: ProvidableCompositionLocal<Boolean> = staticCompositionLocalOf { false }

/** Provides the window size class of the current pane. */
@Composable
fun PaneWindowSizeClass(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    BoxWithConstraints(modifier = modifier) {
        val paneSizeClass =
            remember(maxWidth, maxHeight) {
                WindowSizeClass(
                    minWidthDp = maxWidth.value.roundToInt(),
                    minHeightDp = maxHeight.value.roundToInt(),
                )
            }

        CompositionLocalProvider(
            LocalWindowSizeClass provides paneSizeClass,
            LocalInSplitPane provides true,
        ) {
            content()
        }
    }
}
