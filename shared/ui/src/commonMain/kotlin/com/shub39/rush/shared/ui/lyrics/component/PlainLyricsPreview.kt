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

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import com.shub39.rush.shared.core.dataclasses.LyricsPrefs
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.ui.RushPreviewWrapper
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState

@PreviewWrapper(RushPreviewWrapper::class)
@Preview(device = "spec:width=411dp,height=600dp")
@Composable
private fun FitToScreenPreview() {
    PlainLyrics(
        state =
            LyricsPageState(
                prefs = LyricsPrefs(fitToScreen = true),
                lyricsState =
                    LyricsState.Loaded(
                        SongUi(
                            id = 0L,
                            title = "Sample Title",
                            artists = "Sample Artist",
                            album = "Sample Album",
                            sourceUrl = "",
                            artUrl = "",
                            lyrics = (0..12).associateWith { "Line No : $it" }.entries.toList(),
                            syncedLyrics = null,
                            geniusLyrics = null,
                            ttmlLyrics = null,
                        )
                    ),
            ),
        lazyListState = rememberLazyListState(),
        cardContent = Color.White,
        action = {},
        onOpenSearchSheet = {},
        modifier = Modifier.fillMaxSize(),
    )
}
