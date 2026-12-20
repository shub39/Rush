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

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

/**
 * The scrolling list shared by every synced-lyrics flavour.
 *
 * [position] is a provider rather than a value: the playback position changes ten times a second
 * and reading it here would recompose the whole list container on every tick. Only the item that
 * reads it, and the leaves that read the animated states, are invalidated.
 */
@Composable
fun <T> BaseSyncedLyrics(
    state: LyricsPageState,
    position: () -> Long,
    speed: Float,
    lazyListState: LazyListState,
    items: List<T>,
    currentPlayingIndex: Int,
    modifier: Modifier = Modifier,
    itemKey: ((Int, T) -> Any)? = null,
    itemContentType: (T) -> Any = { "lyric" },
    itemContent: @Composable LazyItemScope.(index: Int, item: T, blur: State<Dp>) -> Unit,
) {
    val isUserScrolling by lazyListState.interactionSource.collectIsDraggedAsState()
    var pauseAutoScroll by remember { mutableStateOf(false) }

    val density = LocalDensity.current

    // Only read from the scroll coroutine below: writing it from layout must never invalidate
    // composition, and it must never be an effect key or the scroll animation restarts on every
    // measurement.
    val itemHeights = remember { mutableStateMapOf<Int, Int>() }

    // A division, not worth a slot table entry.
    val lineSpacing = with(density) { state.textPrefs.lineHeight.sp.toDp() / 2 }

    // updater for synced lyrics
    LaunchedEffect(currentPlayingIndex, pauseAutoScroll, isUserScrolling, speed) {
        if (currentPlayingIndex < 0 || pauseAutoScroll || isUserScrolling || speed == 0f) {
            return@LaunchedEffect
        }

        // Cheap, computed once per line change, and from the layout info the list already keeps.
        val layoutInfo = lazyListState.layoutInfo
        val viewportHeight = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
        val itemHeight =
            layoutInfo.visibleItemsInfo.firstOrNull { it.index == currentPlayingIndex }?.size
                ?: itemHeights[currentPlayingIndex]
                // Off-screen lines have never been measured. Lyric lines are close enough in
                // height that any visible one is a better estimate than zero.
                ?: layoutInfo.visibleItemsInfo.firstOrNull()?.size
                ?: 0
        val centerOffset = (viewportHeight / 3) - (itemHeight / 2)
        val distance = abs(currentPlayingIndex - lazyListState.firstVisibleItemIndex)

        if (distance > 10) {
            lazyListState.scrollToItem(index = currentPlayingIndex, scrollOffset = -centerOffset)
        } else {
            lazyListState.animateScrollToItem(
                index = currentPlayingIndex,
                scrollOffset = -centerOffset,
            )
        }
    }

    // scroll interaction
    LaunchedEffect(isUserScrolling) {
        if (!isUserScrolling) {
            delay(3000.milliseconds)
            pauseAutoScroll = false
        } else {
            pauseAutoScroll = true
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 64.dp, bottom = 256.dp),
        verticalArrangement = Arrangement.spacedBy(lineSpacing),
        state = lazyListState,
    ) {
        itemsIndexed(
            items = items,
            key = itemKey ?: { index, _ -> index },
            contentType = { _, item -> itemContentType(item) },
        ) { index, item ->
            val blur =
                animateDpAsState(
                    targetValue =
                        if (!state.blurSyncedLyrics || pauseAutoScroll) 0.dp
                        else (abs(index - currentPlayingIndex) * 3).coerceIn(0..10).dp,
                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    label = "blur",
                )

            BaseSyncedItemWrapper(
                onHeightMeasured = { if (index == currentPlayingIndex) itemHeights[index] = it },
                content = { itemContent(index, item, blur) },
            )
        }
    }
}

@Composable
private fun BaseSyncedItemWrapper(
    onHeightMeasured: (Int) -> Unit,
    content: @Composable (BoxScope.() -> Unit),
) {
    Box(
        // onSizeChanged only fires when the size changes, unlike onGloballyPositioned which fires
        // on every scroll frame.
        modifier = Modifier.onSizeChanged { onHeightMeasured(it.height) },
        content = content,
    )
}
