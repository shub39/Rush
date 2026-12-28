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
package com.shub39.rush.shared.core.util

import com.shub39.rush.shared.core.dataclasses.ParsedLine

private const val GAP_SECONDS = 5.0

/** Inserts blank lines where the song is silent so scrolling stays consistent across sources. */
internal fun List<ParsedLine>.withTimelineGaps(): List<ParsedLine> {
    val lines = this
    return buildList {
        if (lines.firstOrNull()?.let { it.startTime > GAP_SECONDS } == true) {
            add(ParsedLine(text = "", startTime = 0.0, words = emptyList()))
        }
        lines.forEachIndexed { index, line ->
            add(line)
            val nextLine = lines.getOrNull(index + 1) ?: return@forEachIndexed
            // Without word timings the line end is unknown, so no blank is guessed for it.
            val wordEnd = line.words.maxOfOrNull { it.endTime } ?: return@forEachIndexed
            val currentLineEnd = maxOf(wordEnd, line.startTime)
            if (nextLine.startTime - currentLineEnd > GAP_SECONDS) {
                add(ParsedLine(text = "", startTime = currentLineEnd, words = emptyList()))
            }
        }
    }
}
