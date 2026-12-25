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
package com.shub39.rush.shared.ui.lyrics.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shub39.rush.shared.ui.lyrics.FIT_MIN_FONT_SIZE
import com.shub39.rush.shared.ui.lyrics.FitEdgePadding
import com.shub39.rush.shared.ui.lyrics.TextPrefs
import com.shub39.rush.shared.ui.lyrics.fitBottomPadding
import com.shub39.rush.shared.ui.lyrics.fitLineHeight
import com.shub39.rush.shared.ui.lyrics.fitViewport
import com.shub39.rush.shared.ui.lyrics.largestFittingFontSize
import com.shub39.rush.shared.ui.lyrics.linesFitHeight
import com.shub39.rush.shared.ui.lyrics.scaledToFontSize
import com.shub39.rush.shared.ui.toTextAlignment

@Composable
internal fun fitContentPadding(insets: WindowInsets, overlayClearance: Dp): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    val padding = insets.asPaddingValues()

    return PaddingValues(
        start = padding.calculateStartPadding(layoutDirection) + 16.dp,
        top = padding.calculateTopPadding() + FitEdgePadding,
        end = padding.calculateEndPadding(layoutDirection) + 16.dp,
        bottom = fitBottomPadding(padding.calculateBottomPadding(), overlayClearance),
    )
}

@Composable
internal fun rememberFittedTextPrefs(
    items: List<Map.Entry<Int, String>>,
    romanizedLyrics: Map<Int, String>,
    textPrefs: TextPrefs,
    contentPadding: PaddingValues,
    maxWidth: Int,
    maxHeight: Int,
): TextPrefs {
    val textMeasurer = rememberTextMeasurer(cacheSize = 0)
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val textStyle = LocalTextStyle.current

    return remember(
        items,
        romanizedLyrics,
        textPrefs,
        contentPadding,
        maxWidth,
        maxHeight,
        textMeasurer,
        density,
        layoutDirection,
        textStyle,
    ) {
        with(density) {
            val viewport =
                fitViewport(
                    pageWidth = maxWidth,
                    pageHeight = maxHeight,
                    startPadding =
                        contentPadding.calculateStartPadding(layoutDirection).roundToPx(),
                    endPadding = contentPadding.calculateEndPadding(layoutDirection).roundToPx(),
                    topPadding = contentPadding.calculateTopPadding().roundToPx(),
                    bottomPadding = contentPadding.calculateBottomPadding().roundToPx(),
                    linePadding =
                        2 * FitLyricPadding.calculateStartPadding(layoutDirection).roundToPx(),
                ) ?: return@remember textPrefs.scaledToFontSize(FIT_MIN_FONT_SIZE)

            val constraints = Constraints(maxWidth = viewport.textWidth)
            val verticalPadding = 2 * FitLyricPadding.calculateTopPadding().roundToPx()
            val romanizedGap = RomanizedTopPadding.roundToPx()

            fun measuredHeight(text: String, style: TextStyle): Int =
                textMeasurer
                    .measure(text = text, style = style, constraints = constraints)
                    .size
                    .height

            val fontSize = largestFittingFontSize { size ->
                val scaled = textPrefs.scaledToFontSize(size)
                val lyricStyle = textStyle.merge(scaled.lyricStyle())
                val romanizedStyle = textStyle.merge(scaled.romanizedStyle())

                linesFitHeight(
                    lines = items,
                    gap = lineGap(scaled, fitting = true).roundToPx(),
                    maxHeight = viewport.listHeight,
                ) { item ->
                    fitLineHeight(
                        lyricHeight = measuredHeight(item.value, lyricStyle),
                        romanizedHeight =
                            romanizedLyrics[item.key]
                                ?.takeIf { it.isNotBlank() }
                                ?.let { measuredHeight(it, romanizedStyle) },
                        verticalPadding = verticalPadding,
                        romanizedGap = romanizedGap,
                    )
                }
            }

            textPrefs.scaledToFontSize(fontSize)
        }
    }
}

internal fun TextPrefs.lyricStyle() =
    TextStyle(
        fontSize = fontSize.sp,
        letterSpacing = letterSpacing.sp,
        lineHeight = lineHeight.sp,
        textAlign = lyricsAlignment.toTextAlignment(),
        fontWeight = FontWeight.Bold,
    )

internal fun TextPrefs.romanizedStyle() =
    TextStyle(
        fontSize = (fontSize * 0.75f).sp,
        letterSpacing = (letterSpacing * 0.75f).sp,
        lineHeight = (lineHeight * 0.75f).sp,
        textAlign = lyricsAlignment.toTextAlignment(),
        fontWeight = FontWeight.Normal,
    )

internal fun Density.lineGap(textPrefs: TextPrefs, fitting: Boolean): Dp =
    textPrefs.lineHeight.sp.toDp() / if (fitting) 8 else 2
