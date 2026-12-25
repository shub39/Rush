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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.core.enums.Sources
import com.shub39.rush.shared.ui.copyToClipboard
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.TextPrefs
import com.shub39.rush.shared.ui.lyrics.updateSelectedLines
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import rush.shared.ui.generated.resources.Res
import rush.shared.ui.generated.resources.arrow_warm_up
import rush.shared.ui.generated.resources.copy_error
import rush.shared.ui.generated.resources.genius
import rush.shared.ui.generated.resources.loading_genius
import rush.shared.ui.generated.resources.no_lyrics
import rush.shared.ui.generated.resources.retry
import rush.shared.ui.generated.resources.search
import rush.shared.ui.generated.resources.warning

@Composable
internal fun PlainLyricsList(
    state: LyricsPageState,
    song: SongUi,
    items: List<Map.Entry<Int, String>>,
    romanizedLyrics: Map<Int, String>,
    textPrefs: TextPrefs,
    lineGap: Dp,
    lyricPadding: PaddingValues,
    contentPadding: PaddingValues,
    showBottomActions: Boolean,
    lazyListState: LazyListState,
    cardContent: Color,
    action: (LyricsPageAction) -> Unit,
    onOpenSearchSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hapticFeedback = LocalHapticFeedback.current

    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(lineGap),
        state = lazyListState,
    ) {
        if (items.isNotEmpty()) {
            items(items = items, key = { it.key }, contentType = { "lyric" }) {
                val isSelected = state.selectedLines.contains(it.key)
                val containerColor by
                    animateColorAsState(
                        targetValue =
                            when (!isSelected) {
                                true -> Color.Transparent
                                else -> cardContent.copy(alpha = 0.3f)
                            },
                        label = "container",
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    )

                PlainLyric(
                    text = it.value,
                    romanizedText = romanizedLyrics[it.key],
                    containerColor = containerColor,
                    textPrefs = textPrefs,
                    contentPadding = lyricPadding,
                    cardContent = cardContent,
                    onClick = {
                        action(
                            LyricsPageAction.OnChangeSelectedLines(
                                updateSelectedLines(
                                    state.selectedLines,
                                    it.key,
                                    it.value,
                                    state.maxLines,
                                )
                            )
                        )

                        if (!isSelected) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    },
                )
            }
        } else {
            item(
                key = if (state.source == Sources.GENIUS) "genius_empty" else "lrclib_empty",
                contentType = "empty_state",
            ) {
                PlainLyricsEmptyState(
                    state = state,
                    song = song,
                    cardContent = cardContent,
                    action = action,
                )
            }
        }

        if (showBottomActions) {
            item(key = "bottom_actions", contentType = "actions") {
                PlainLyricsBottomActions(
                    song = song,
                    state = state,
                    lazyListState = lazyListState,
                    cardContent = cardContent,
                    onOpenSearchSheet = onOpenSearchSheet,
                )
            }
        }
    }
}

@Composable
private fun PlainLyricsEmptyState(
    state: LyricsPageState,
    song: SongUi,
    cardContent: Color,
    action: (LyricsPageAction) -> Unit,
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    when (state.source) {
        Sources.GENIUS -> {
            AnimatedContent(targetState = state.fetchingGenius) { fetching ->
                val error = fetching.second
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (fetching.first) {
                        CircularProgressIndicator(
                            color = cardContent,
                            modifier = Modifier.padding(16.dp),
                        )

                        Text(stringResource(Res.string.loading_genius))
                    } else if (error != null) {
                        Icon(
                            painter = painterResource(Res.drawable.warning),
                            contentDescription = null,
                            modifier = Modifier.size(100.dp),
                        )

                        Text(stringResource(error.errorCode))

                        TextButton(
                            onClick = {
                                action(
                                    LyricsPageAction.OnFetchGeniusLyrics(song.id, song.sourceUrl)
                                )
                            },
                            colors =
                                ButtonDefaults.buttonColors(
                                    contentColor = cardContent,
                                    containerColor = Color.Transparent,
                                ),
                            modifier = Modifier.padding(vertical = 4.dp),
                        ) {
                            Text(stringResource(Res.string.retry))
                        }

                        error.debugMessage?.let { debug ->
                            TextButton(
                                onClick = { scope.launch { clipboard.copyToClipboard(debug) } },
                                colors =
                                    ButtonDefaults.buttonColors(
                                        contentColor = cardContent,
                                        containerColor = Color.Transparent,
                                    ),
                                modifier = Modifier.padding(vertical = 4.dp),
                            ) {
                                Text(stringResource(Res.string.copy_error))
                            }
                        }
                    }
                }
            }
        }

        Sources.LRCLIB -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.padding(10.dp))

                Icon(
                    painter = painterResource(Res.drawable.warning),
                    contentDescription = null,
                    modifier = Modifier.size(100.dp),
                )

                Spacer(modifier = Modifier.padding(10.dp))

                Text(text = stringResource(Res.string.no_lyrics))
            }
        }
    }
}

@Composable
private fun PlainLyricsBottomActions(
    song: SongUi,
    state: LyricsPageState,
    lazyListState: LazyListState,
    cardContent: Color,
    onOpenSearchSheet: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()

    Row(
        modifier = Modifier.padding(vertical = 100.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        IconButton(
            onClick = { scope.launch { lazyListState.scrollToItem(0) } },
            enabled =
                if (state.source == Sources.LRCLIB) song.lyrics.isNotEmpty()
                else !song.geniusLyrics.isNullOrEmpty(),
        ) {
            Icon(
                painter = painterResource(Res.drawable.arrow_warm_up),
                contentDescription = "Move To Top",
            )
        }

        Button(
            onClick = { uriHandler.openUri(song.sourceUrl) },
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = cardContent.copy(alpha = 0.3f),
                    contentColor = cardContent,
                ),
        ) {
            Icon(
                painter = painterResource(Res.drawable.genius),
                contentDescription = "Genius Source",
            )
        }

        IconButton(onClick = onOpenSearchSheet) {
            Icon(painter = painterResource(Res.drawable.search), contentDescription = "Search")
        }
    }
}
