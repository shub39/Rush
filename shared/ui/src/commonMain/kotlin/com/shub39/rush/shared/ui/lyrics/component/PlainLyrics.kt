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

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.core.enums.Sources
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState
import com.shub39.rush.shared.ui.lyrics.TextPrefs
import com.shub39.rush.shared.ui.toAlignment
import com.shub39.rush.shared.ui.toArrangement

@Composable
fun PlainLyrics(
    state: LyricsPageState,
    lazyListState: LazyListState,
    cardContent: Color,
    action: (LyricsPageAction) -> Unit,
    onOpenSearchSheet: () -> Unit,
    modifier: Modifier = Modifier,
    fitInsets: WindowInsets = WindowInsets(0),
    fitOverlayClearance: Dp = 0.dp,
) {
    val song = (state.lyricsState as? LyricsState.Loaded)?.song ?: return
    val items = if (state.source == Sources.LRCLIB) song.lyrics else song.geniusLyrics
    val nonEmptyItems = remember(items) { items?.filter { it.value.isNotBlank() } ?: emptyList() }
    val shouldAutoFetch =
        state.source == Sources.GENIUS &&
            nonEmptyItems.isEmpty() &&
            !state.fetchingGenius.first &&
            state.fetchingGenius.second == null

    LaunchedEffect(song.id, state.source, shouldAutoFetch) {
        if (shouldAutoFetch) {
            action(LyricsPageAction.OnFetchGeniusLyrics(song.id, song.sourceUrl))
        }
    }

    val romanizedLyrics =
        when {
            !state.romanizationEnabled -> emptyMap()
            state.source == Sources.GENIUS -> song.romanizedGeniusLyrics
            else -> song.romanizedLyrics
        }
    val fitting = state.fitToScreen && nonEmptyItems.isNotEmpty()

    if (!fitting) {
        PlainLyricsList(
            state = state,
            song = song,
            items = nonEmptyItems,
            romanizedLyrics = romanizedLyrics,
            textPrefs = state.textPrefs,
            lineGap = with(LocalDensity.current) { lineGap(state.textPrefs, fitting = false) },
            lyricPadding = LyricPadding,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 64.dp),
            showBottomActions = true,
            lazyListState = lazyListState,
            cardContent = cardContent,
            action = action,
            onOpenSearchSheet = onOpenSearchSheet,
            modifier = modifier.fillMaxSize(),
        )
        return
    }

    BoxWithConstraints(modifier = modifier) {
        val fitPadding = fitContentPadding(fitInsets, fitOverlayClearance)
        val textPrefs =
            rememberFittedTextPrefs(
                items = nonEmptyItems,
                romanizedLyrics = romanizedLyrics,
                textPrefs = state.textPrefs,
                contentPadding = fitPadding,
                maxWidth = constraints.maxWidth,
                maxHeight = constraints.maxHeight,
            )

        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
            PlainLyricsList(
                state = state,
                song = song,
                items = nonEmptyItems,
                romanizedLyrics = romanizedLyrics,
                textPrefs = textPrefs,
                lineGap = with(LocalDensity.current) { lineGap(textPrefs, fitting = true) },
                lyricPadding = FitLyricPadding,
                contentPadding = fitPadding,
                showBottomActions = false,
                lazyListState = lazyListState,
                cardContent = cardContent,
                action = action,
                onOpenSearchSheet = onOpenSearchSheet,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun PlainLyric(
    textPrefs: TextPrefs,
    text: String,
    romanizedText: String?,
    onClick: () -> Unit,
    containerColor: Color,
    cardContent: Color,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = LyricPadding,
) {
    val localTextStyle = LocalTextStyle.current
    val lyricStyle =
        remember(textPrefs, localTextStyle) { localTextStyle.merge(textPrefs.lyricStyle()) }
    val romanizedStyle =
        remember(textPrefs, localTextStyle) { localTextStyle.merge(textPrefs.romanizedStyle()) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = textPrefs.lyricsAlignment.toArrangement(),
    ) {
        Card(
            onClick = onClick,
            shape = MaterialTheme.shapes.small,
            colors =
                CardDefaults.cardColors(containerColor = containerColor, contentColor = cardContent),
        ) {
            Column(
                horizontalAlignment = textPrefs.lyricsAlignment.toAlignment(),
                modifier = Modifier.padding(contentPadding),
            ) {
                Text(text = text, style = lyricStyle)
                if (!romanizedText.isNullOrBlank()) {
                    Text(
                        text = romanizedText,
                        style = romanizedStyle,
                        color = cardContent.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = RomanizedTopPadding),
                    )
                }
            }
        }
    }
}

internal val LyricPadding = PaddingValues(6.dp)

internal val FitLyricPadding = PaddingValues(horizontal = 6.dp, vertical = 1.dp)

internal val RomanizedTopPadding = 4.dp
