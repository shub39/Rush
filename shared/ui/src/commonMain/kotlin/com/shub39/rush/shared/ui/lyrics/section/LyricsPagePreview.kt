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
package com.shub39.rush.shared.ui.lyrics.section

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.tooling.preview.PreviewWrapper
import com.shub39.rush.shared.core.dataclasses.ExtractedColors
import com.shub39.rush.shared.core.dataclasses.Lyric
import com.shub39.rush.shared.core.dataclasses.LyricsPrefs
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.core.enums.CardColors
import com.shub39.rush.shared.core.enums.LyricsAlignment
import com.shub39.rush.shared.core.enums.LyricsBackground
import com.shub39.rush.shared.ui.RushPreviewWrapper
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState
import com.shub39.rush.shared.ui.lyrics.PlaybackInfo
import com.shub39.rush.shared.ui.rushmode.RushPhase
import com.shub39.rush.shared.ui.rushmode.RushState
import com.shub39.rush.shared.ui.session.SessionState

@PreviewWrapper(RushPreviewWrapper::class)
@PreviewScreenSizes
@Preview(
    device = "spec:width=411dp,height=891dp",
    showSystemUi = false,
    showBackground = false,
    fontScale = 1.0f,
)
@Composable
private fun LyricsPagePreview() {
    val song =
        SongUi(
            id = 0L,
            title = "Sample Title",
            artists = "Sample Artist",
            album = "Sample Album",
            sourceUrl = "",
            artUrl = "",
            lyrics = (0..100).associateWith { "Line No : $it" }.entries.toList(),
            syncedLyrics = (0..100).map { Lyric(it.toLong(), "Line No : $it") },
            geniusLyrics = null,
            ttmlLyrics = null,
        )

    LyricsPage(
        onNavigateToCustomisations = {},
        onShare = {},
        action = {},
        state =
            LyricsPageState(
                session =
                    SessionState(
                        song = song,
                        sync = true,
                        syncedAvailable = true,
                        extractedColors =
                            ExtractedColors(
                                cardContentMuted = Color.White.toArgb(),
                                cardContentDominant = Color.White.toArgb(),
                                cardBackgroundMuted = Color.Cyan.toArgb(),
                                cardBackgroundDominant = Color.Blue.toArgb(),
                            ),
                    ),
                rush = RushState(enabled = true, phase = RushPhase.NotFound),
                prefs =
                    LyricsPrefs(
                        cardColors = CardColors.VIBRANT,
                        alignment = LyricsAlignment.START,
                        lyricsBackground = LyricsBackground.HYPNOTIC,
                    ),
                lyricsState = LyricsState.Loaded(song),
            ),
        notificationAccess = true,
        playbackInfo = remember { mutableStateOf(PlaybackInfo()) },
        isCustomisationsOpened = false,
        onOpenSearchSheet = {},
    )
}
