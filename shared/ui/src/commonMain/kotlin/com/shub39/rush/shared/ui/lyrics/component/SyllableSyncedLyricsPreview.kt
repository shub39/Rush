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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import com.shub39.rush.shared.core.dataclasses.LyricsPrefs
import com.shub39.rush.shared.core.dataclasses.ParsedLine
import com.shub39.rush.shared.core.dataclasses.ParsedWord
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.ui.RushPreviewWrapper
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

@PreviewWrapper(RushPreviewWrapper::class)
@Preview(showBackground = true, backgroundColor = 0xAB89)
@Composable
fun SyllableSyncedLyricsPreview() {
    var position by remember { mutableLongStateOf(0L) }
    val ttmlLyrics = remember {
        listOf(
            ParsedLine(
                text = "Welcome to Rush",
                startTime = 0.0,
                words =
                    listOf(
                        ParsedWord("Welcome", 0.0, 1.0),
                        ParsedWord("to", 1.0, 1.5),
                        ParsedWord("Rush", 1.5, 2.5),
                    ),
            ),
            ParsedLine(
                text = "Per-syllable highlight",
                startTime = 6.0,
                words =
                    listOf(
                        ParsedWord("Per-", 6.0, 6.5),
                        ParsedWord("syl-", 6.5, 7.0),
                        ParsedWord("la-", 7.0, 7.5),
                        ParsedWord("ble", 7.5, 8.0),
                        ParsedWord("high-", 8.0, 8.5),
                        ParsedWord("light", 8.5, 9.0),
                    ),
            ),
            ParsedLine(
                text = "Enjoy the music",
                startTime = 10.0,
                words =
                    listOf(
                        ParsedWord("En-", 10.0, 10.5),
                        ParsedWord("joy", 10.5, 11.0),
                        ParsedWord("the", 11.0, 11.5),
                        ParsedWord("mu-", 11.5, 12.0),
                        ParsedWord("sic", 12.0, 13.0),
                    ),
            ),
            ParsedLine(
                text = "Slow and heavy beats",
                startTime = 14.0,
                words =
                    listOf(
                        ParsedWord("Sloooooooooooooooooooooooooooooooooow", 14.0, 16.0),
                        ParsedWord("and", 16.0, 16.5),
                        ParsedWord("hea-", 16.5, 18.0),
                        ParsedWord("vy", 18.0, 19.0),
                        ParsedWord("beats", 19.0, 21.0),
                    ),
            ),
            ParsedLine(
                text = "Fast fast fast fast",
                startTime = 22.0,
                words =
                    listOf(
                        ParsedWord("Fast", 22.0, 22.3),
                        ParsedWord("fast", 22.3, 22.6),
                        ParsedWord("fast", 22.6, 22.9),
                        ParsedWord("fast", 22.9, 23.2),
                    ),
            ),
            ParsedLine(
                text = "Varied rhythm here",
                startTime = 24.0,
                words =
                    listOf(
                        ParsedWord("Va-", 24.0, 24.2),
                        ParsedWord("ried", 24.2, 25.0),
                        ParsedWord("rhy-", 25.0, 25.1),
                        ParsedWord("thm", 25.1, 26.5),
                        ParsedWord("here", 26.5, 28.0),
                    ),
            ),
        )
    }

    LaunchedEffect(Unit) {
        val startTime = Clock.System.now().toEpochMilliseconds()
        while (true) {
            val elapsed = Clock.System.now().toEpochMilliseconds() - startTime
            position = elapsed % 30000
            delay(16.milliseconds)
        }
    }

    val state =
        LyricsPageState(
            lyricsState =
                LyricsState.Loaded(
                    song =
                        SongUi(
                            id = 1,
                            title = "Preview Song",
                            artists = "Rush",
                            album = "Rush Demo",
                            sourceUrl = "",
                            artUrl = null,
                            lyrics = emptyList(),
                            syncedLyrics = null,
                            geniusLyrics = null,
                            ttmlLyrics = ttmlLyrics,
                        )
                ),
            prefs = LyricsPrefs(expressiveSyllables = true),
        )

    Box(modifier = Modifier.fillMaxSize()) {
        SyllableSyncedLyrics(
            state = state,
            position = { position },
            speed = 1f,
            lazyListState = rememberLazyListState(),
            cardContent = Color.White,
            action = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}
