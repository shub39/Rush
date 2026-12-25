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

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.ui.WindowSize.Companion.isWidthCompact

private val NavBarHeight = 88.dp
private val PageEdge = 16.dp

@Composable
private fun navBarClearance(): Dp =
    if (LocalWindowSizeClass.current.isWidthCompact()) NavBarHeight else 0.dp

@Composable
private fun appBarClearance(): Dp =
    if (LocalWindowSizeClass.current.isWidthCompact()) 6.dp else 0.dp

@Composable
fun pagePadding(): PaddingValues =
    PaddingValues(
        start = PageEdge,
        end = PageEdge,
        top = PageEdge + appBarClearance(),
        bottom = PageEdge + navBarClearance(),
    )

@Composable
fun pageContentPadding(scaffoldPadding: PaddingValues): PaddingValues {
    val direction = LocalLayoutDirection.current
    val page = pagePadding()

    return PaddingValues(
        start =
            scaffoldPadding.calculateStartPadding(direction) +
                page.calculateStartPadding(direction),
        end = scaffoldPadding.calculateEndPadding(direction) + page.calculateEndPadding(direction),
        top = scaffoldPadding.calculateTopPadding() + page.calculateTopPadding(),
        bottom = scaffoldPadding.calculateBottomPadding() + page.calculateBottomPadding(),
    )
}
