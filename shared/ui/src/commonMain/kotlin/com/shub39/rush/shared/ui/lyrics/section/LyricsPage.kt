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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.ui.component.Empty
import com.shub39.rush.shared.ui.component.PageFill
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState
import com.shub39.rush.shared.ui.lyrics.PlaybackInfo
import com.shub39.rush.shared.ui.lyrics.RushOverlayBottomPadding
import com.shub39.rush.shared.ui.lyrics.calculateGlowMultiplier
import com.shub39.rush.shared.ui.lyrics.component.CardColorPair
import com.shub39.rush.shared.ui.lyrics.component.ErrorCard
import com.shub39.rush.shared.ui.lyrics.component.FetchingCard
import com.shub39.rush.shared.ui.lyrics.component.LrcCorrectDialog
import com.shub39.rush.shared.ui.lyrics.component.PlaybackControls
import com.shub39.rush.shared.ui.lyrics.component.RushOverlay
import com.shub39.rush.shared.ui.lyrics.getCardColors
import com.shub39.rush.shared.ui.lyrics.rushOverlayClearance
import com.shub39.rush.shared.ui.navigation.rushSharedBounds
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import rush.shared.ui.generated.resources.Res
import rush.shared.ui.generated.resources.music

private val AutoHideControlsDelay = 5_000.milliseconds

@Composable
private fun rememberGlowMultiplier(waveData: State<List<Byte>?>): State<Float> =
    animateFloatAsState(
        targetValue = calculateGlowMultiplier(waveData.value),
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "glowMultiplier",
    )

@Composable
expect fun LyricsPage(
    modifier: Modifier = Modifier,
    onNavigateToCustomisations: () -> Unit,
    onShare: () -> Unit,
    action: (LyricsPageAction) -> Unit,
    state: LyricsPageState,
    playbackInfo: State<PlaybackInfo>,
    notificationAccess: Boolean,
    isCustomisationsOpened: Boolean,
    onOpenSearchSheet: () -> Unit,
)

@Composable
fun LyricsPageContent(
    modifier: Modifier = Modifier,
    onNavigateToCustomisations: () -> Unit,
    onShare: () -> Unit,
    action: (LyricsPageAction) -> Unit,
    state: LyricsPageState,
    playbackInfo: State<PlaybackInfo>,
    waveData: State<List<Byte>?>,
    notificationAccess: Boolean,
    isCustomisationsOpened: Boolean,
    onOpenSearchSheet: () -> Unit,
) =
    PageFill(modifier = modifier) {
        val lazyListState = rememberLazyListState()

        val speed by remember(playbackInfo) { computedStateOf { playbackInfo.value.speed } }
        val position = remember(playbackInfo) { { playbackInfo.value.position } }

        val cardColors = getCardColors(state)
        val cardBackground = cardColors.first
        val cardContent = cardColors.second
        val contentColors =
            remember(cardContent, cardBackground) {
                CardColorPair(content = cardContent, background = cardBackground)
            }

        var controlsVisible by remember { mutableStateOf(true) }
        val interactions = remember { mutableIntStateOf(0) }
        val glowMultiplier = rememberGlowMultiplier(waveData)

        val showArt by
            remember(lazyListState) { computedStateOf { lazyListState.firstVisibleItemIndex <= 2 } }

        var rushOverlayHeight by remember { mutableIntStateOf(0) }
        val fitOverlayClearance =
            rushOverlayClearance(
                rushEnabled = state.rushEnabled,
                searchState = state.searchState,
                overlayHeight = with(LocalDensity.current) { rushOverlayHeight.toDp() },
            )

        val songId = (state.lyricsState as? LyricsState.Loaded)?.song?.id

        LaunchedEffect(songId) {
            if (songId == null) return@LaunchedEffect
            delay(100.milliseconds)
            lazyListState.animateScrollToItem(0)
            action(LyricsPageAction.OnSetPosition(0))
        }

        LaunchedEffect(state.hideUI) {
            if (!state.hideUI) return@LaunchedEffect
            snapshotFlow { interactions.intValue }
                .collectLatest {
                    delay(AutoHideControlsDelay)
                    controlsVisible = false
                }
        }

        Box(
            modifier =
                Modifier.fillMaxSize().keepScreenOn().pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(pass = PointerEventPass.Initial)
                            controlsVisible = true
                            interactions.intValue++
                        }
                    }
                }
        ) {
            Card(
                modifier = Modifier.fillMaxSize().rushSharedBounds("lyrics_card_container"),
                colors =
                    CardDefaults.cardColors(
                        containerColor = cardBackground,
                        contentColor = cardContent,
                    ),
                shape = RoundedCornerShape(0.dp),
            ) {
                AnimatedContent(
                    targetState = state.lyricsState,
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) { lyricsState ->
                    when (lyricsState) {
                        LyricsState.Idle -> {
                            Empty(
                                suggestion = false,
                                color = cardContent,
                                icon = Res.drawable.music,
                            )
                        }

                        is LyricsState.Fetching -> {
                            FetchingCard(fetching = lyricsState.name, colors = contentColors)
                        }

                        is LyricsState.LyricsError -> {
                            ErrorCard(
                                error = lyricsState.errorCode,
                                debugMessage = lyricsState.debugMessage,
                                colors = contentColors,
                            )
                        }

                        is LyricsState.Loaded -> {
                            LaunchedEffect(lyricsState.song.artUrl) {
                                lyricsState.song.artUrl?.let {
                                    action(LyricsPageAction.UpdateExtractedColors(it))
                                }
                            }

                            LoadedLyrics(
                                state = state,
                                song = lyricsState.song,
                                cardColors = contentColors,
                                waveData = waveData,
                                lazyListState = lazyListState,
                                position = position,
                                speed = speed,
                                controlsVisible = controlsVisible,
                                showArt = showArt,
                                fitOverlayClearance = fitOverlayClearance,
                                action = action,
                                notificationAccess = notificationAccess,
                                onShare = onShare,
                                onEdit = onNavigateToCustomisations,
                                isCustomisationsOpened = isCustomisationsOpened,
                                onOpenSearchSheet = onOpenSearchSheet,
                            )
                        }
                    }
                }
            }

            Column(
                modifier =
                    Modifier.align(Alignment.BottomCenter)
                        .padding(bottom = RushOverlayBottomPadding)
                        .animateFloatingActionButton(
                            visible = controlsVisible,
                            alignment = Alignment.Center,
                        ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                RushOverlay(
                    state = state,
                    cardBackground = cardBackground,
                    cardContent = cardContent,
                    onOpenSearchSheet = onOpenSearchSheet,
                    onHeightChanged = { rushOverlayHeight = it },
                    onShowControls = { controlsVisible = true },
                )

                PlaybackControls(
                    state = state,
                    action = action,
                    cardBackground = cardBackground,
                    cardContent = cardContent,
                    speed = speed,
                    glowMultiplier = glowMultiplier,
                )
            }
        }

        if (state.lyricsCorrect) {
            LrcCorrectDialog(
                action = action,
                state = state,
                track = (state.lyricsState as? LyricsState.Loaded)?.song?.title ?: "",
                artist = (state.lyricsState as? LyricsState.Loaded)?.song?.artists ?: "",
            )
        }
    }
