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

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.shub39.rush.shared.core.dataclasses.ParsedLine
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState
import com.shub39.rush.shared.ui.lyrics.calculateLineProgress

private fun currentLineIndex(playbackPosition: Long, lines: List<ParsedLine>): Int =
    lines.indexOfLast { (it.startTime * 1000).toLong() <= playbackPosition }.coerceAtLeast(0)

@Composable
fun SyllableSyncedLyrics(
    state: LyricsPageState,
    position: () -> Long,
    speed: Float,
    lazyListState: LazyListState,
    cardContent: Color,
    action: (LyricsPageAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val song = (state.lyricsState as? LyricsState.Loaded)?.song ?: return
    val ttmlLyrics = song.ttmlLyrics ?: return

    val currentPlayingIndex = currentLineIndex(position(), ttmlLyrics)

    val romanizedTtml =
        remember(state.romanizationEnabled, song) {
            if (state.romanizationEnabled) song.romanizedTtmlLyrics else emptyMap()
        }

    BaseSyncedLyrics(
        state = state,
        speed = speed,
        lazyListState = lazyListState,
        items = ttmlLyrics,
        currentPlayingIndex = currentPlayingIndex,
        itemKey = { index, line -> "${index}_${line.startTime}" },
        modifier = modifier,
    ) { index, line, blur ->
        val currentTime = position()
        val isCurrent = index == currentPlayingIndex

        val nextTime = ttmlLyrics.getOrNull(index + 1)?.startTime
        val animatedProgress =
            animateFloatAsState(
                targetValue =
                    calculateLineProgress(
                        currentTime = currentTime,
                        startTime = line.startTime,
                        nextTime = nextTime,
                    ),
                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "loadingProgress",
            )

        val underTextAlpha =
            animateFloatAsState(
                targetValue = if (isCurrent) 0.5f else 0.2f,
                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "underTextAlpha",
            )

        val scale =
            animateFloatAsState(
                targetValue = if (isCurrent) 1f else 0.8f,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "scale",
            )

        val textColor =
            animateColorAsState(
                targetValue =
                    when {
                        (line.startTime * 1000).toLong() <= currentTime -> cardContent
                        else -> cardContent.copy(0.3f)
                    },
                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "textColor",
            )

        SyllableLine(
            textPrefs = state.textPrefs,
            blur = blur,
            action = action,
            line = line,
            romanizedText = romanizedTtml[line.startTime],
            textColor = textColor,
            scale = scale,
            currentTime = currentTime,
            animatedProgress = animatedProgress,
            underTextAlpha = underTextAlpha,
            isCurrent = isCurrent,
            expressiveSyllables = state.expressiveSyllables,
        )
    }
}
