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
package com.shub39.rush.shared.ui.lyrics

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max

const val FIT_MIN_FONT_SIZE = 14f

const val FIT_MAX_FONT_SIZE = 128f

const val FIT_FONT_SIZE_STEP = 0.5f

val FitEdgePadding = 8.dp

val RushOverlayBottomPadding = 32.dp

fun largestFittingFontSize(
    min: Float = FIT_MIN_FONT_SIZE,
    max: Float = FIT_MAX_FONT_SIZE,
    step: Float = FIT_FONT_SIZE_STEP,
    fits: (Float) -> Boolean,
): Float {
    var low = 0
    var high = ((max - min) / step).toInt()

    while (low < high) {
        val middle = (low + high + 1) / 2
        if (fits(min + middle * step)) low = middle else high = middle - 1
    }

    return min + low * step
}

fun TextPrefs.scaledToFontSize(fontSize: Float): TextPrefs {
    if (this.fontSize <= 0f) return copy(fontSize = fontSize)

    val scale = fontSize / this.fontSize

    return copy(
        fontSize = fontSize,
        lineHeight = lineHeight * scale,
        letterSpacing = letterSpacing * scale,
    )
}

fun fitBottomPadding(systemInset: Dp, overlayClearance: Dp = 0.dp): Dp =
    max(systemInset + FitEdgePadding, overlayClearance)

fun rushOverlayClearance(rushEnabled: Boolean, searchState: SearchState, overlayHeight: Dp): Dp =
    if (rushEnabled && searchState != SearchState.Idle && overlayHeight > 0.dp) {
        RushOverlayBottomPadding + overlayHeight + FitEdgePadding
    } else {
        0.dp
    }

data class FitViewport(val textWidth: Int, val listHeight: Int)

fun fitViewport(
    pageWidth: Int,
    pageHeight: Int,
    startPadding: Int,
    endPadding: Int,
    topPadding: Int,
    bottomPadding: Int,
    linePadding: Int,
): FitViewport? {
    val textWidth = pageWidth - startPadding - endPadding - linePadding
    val listHeight = pageHeight - topPadding - bottomPadding

    return if (textWidth > 0 && listHeight > 0) FitViewport(textWidth, listHeight) else null
}

fun fitLineHeight(
    lyricHeight: Int,
    romanizedHeight: Int?,
    verticalPadding: Int,
    romanizedGap: Int,
): Int =
    verticalPadding +
        lyricHeight +
        if (romanizedHeight != null) romanizedGap + romanizedHeight else 0

inline fun <T> linesFitHeight(
    lines: List<T>,
    gap: Int,
    maxHeight: Int,
    lineHeight: (T) -> Int,
): Boolean {
    var total = 0

    lines.forEachIndexed { index, line ->
        total += lineHeight(line) + if (index > 0) gap else 0
        if (total > maxHeight) return false
    }

    return true
}
