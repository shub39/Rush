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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.core.dataclasses.ExtractedColors
import com.shub39.rush.shared.core.dataclasses.Lyric
import com.shub39.rush.shared.core.dataclasses.LyricsPrefs
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.core.enums.CardColors
import com.shub39.rush.shared.core.enums.LyricsAlignment
import com.shub39.rush.shared.core.enums.LyricsBackground
import com.shub39.rush.shared.ui.LocalProgressiveBlurEnabled
import com.shub39.rush.shared.ui.LocalWindowSizeClass
import com.shub39.rush.shared.ui.LyricsMaxWidth
import com.shub39.rush.shared.ui.RushPreviewWrapper
import com.shub39.rush.shared.ui.WindowSize.Companion.isLyricsPortrait
import com.shub39.rush.shared.ui.audioDependentBackgrounds
import com.shub39.rush.shared.ui.component.ArtFromUrl
import com.shub39.rush.shared.ui.component.Empty
import com.shub39.rush.shared.ui.component.PageFill
import com.shub39.rush.shared.ui.conditional
import com.shub39.rush.shared.ui.fadeTopToBottom
import com.shub39.rush.shared.ui.glowBackground
import com.shub39.rush.shared.ui.lyrics.ApplyLyricsBackground
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState
import com.shub39.rush.shared.ui.lyrics.PlaybackInfo
import com.shub39.rush.shared.ui.lyrics.RushOverlayBottomPadding
import com.shub39.rush.shared.ui.lyrics.SearchState
import com.shub39.rush.shared.ui.lyrics.calculateGlowMultiplier
import com.shub39.rush.shared.ui.lyrics.component.Actions
import com.shub39.rush.shared.ui.lyrics.component.ActionsState
import com.shub39.rush.shared.ui.lyrics.component.CardColorPair
import com.shub39.rush.shared.ui.lyrics.component.ErrorCard
import com.shub39.rush.shared.ui.lyrics.component.FetchingCard
import com.shub39.rush.shared.ui.lyrics.component.LineSyncedLyrics
import com.shub39.rush.shared.ui.lyrics.component.LrcCorrectDialog
import com.shub39.rush.shared.ui.lyrics.component.PlainLyrics
import com.shub39.rush.shared.ui.lyrics.component.SyllableSyncedLyrics
import com.shub39.rush.shared.ui.lyrics.getCardColors
import com.shub39.rush.shared.ui.lyrics.getHypnoticColors
import com.shub39.rush.shared.ui.lyrics.getWaveColors
import com.shub39.rush.shared.ui.lyrics.rushOverlayClearance
import com.shub39.rush.shared.ui.navigation.getImageBoundsTransform
import com.shub39.rush.shared.ui.navigation.getTextBoundsTransform
import com.shub39.rush.shared.ui.navigation.rushSharedBounds
import com.shub39.rush.shared.ui.rushmode.RushPhase
import com.shub39.rush.shared.ui.rushmode.RushState
import com.shub39.rush.shared.ui.session.SessionState
import com.shub39.rush.shared.ui.theme.flexFontRounded
import com.shub39.rush.shared.ui.toAlignment
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import rush.shared.ui.generated.resources.*

/** How long the playback controls stay on screen after the last interaction. */
private val AutoHideControlsDelay = 5_000.milliseconds

/**
 * The pulse of the playback button. Its own composable so that the fft frames, which arrive at
 * capture rate, only invalidate this animation and not the page that hosts it.
 */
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

/**
 * The lyrics screen.
 *
 * [playbackInfo] and [waveData] are `State`s and never values. The position ticks ten times a
 * second and the fft frames arrive at capture rate, so unwrapping them here would recompose this
 * whole page (colour extraction, gradients, background) on every one of those ticks. Only the
 * composables that actually read them are invalidated.
 */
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
        val windowSizeClass = LocalWindowSizeClass.current
        val progressiveBlur = LocalProgressiveBlurEnabled.current

        // Play/pause only. A ComputedState invalidates when the speed changes, not when the
        // position does, and there is nothing worth caching here.
        val speed by remember(playbackInfo) { computedStateOf { playbackInfo.value.speed } }
        // Handed to the synced lyric lists, which read it inside their item scopes.
        val position = remember(playbackInfo) { { playbackInfo.value.position } }

        // Read through first/second rather than a destructuring declaration: ktfmt cannot parse the
        // square-bracket form the IDE inspection asks for, and a destructuring would be rewritten
        // to it on every save.
        val cardColors = getCardColors(state)
        val cardBackground = cardColors.first
        val cardContent = cardColors.second
        val hypnoticColors = getHypnoticColors(state)
        val hypnoticColor1 = hypnoticColors.first
        val hypnoticColor2 = hypnoticColors.second
        val waveColors = getWaveColors(state)
        // One instance for the whole page: rebuilding the pair per card allocated on every
        // recomposition, and a pair is not a stable argument.
        val contentColors =
            remember(cardContent, cardBackground) {
                CardColorPair(content = cardContent, background = cardBackground)
            }

        var controlsVisible by remember { mutableStateOf(true) }
        // Pointer events arrive at input rate. They are only a trigger for the hide timer, so they
        // must never be read in composition: a counter used as an effect key recomposed this whole
        // page while the finger moved.
        val interactions = remember { mutableIntStateOf(0) }

        val glowMultiplier = rememberGlowMultiplier(waveData)

        // Only invalidates when the art actually has to leave or come back, not on every item
        // boundary crossed while scrolling.
        val showArt by
            remember(lazyListState) { computedStateOf { lazyListState.firstVisibleItemIndex <= 2 } }

        // The size of the card and not of the overlay, which animates: the lyrics are fitted again
        // when this changes, so it should change once and not on every frame.
        var rushOverlayHeight by remember { mutableIntStateOf(0) }
        val fitOverlayClearance =
            rushOverlayClearance(
                rushEnabled = state.rushEnabled,
                searchState = state.searchState,
                overlayHeight = with(LocalDensity.current) { rushOverlayHeight.toDp() },
            )

        val songId = (state.lyricsState as? LyricsState.Loaded)?.song?.id
        val loadedSong = (state.lyricsState as? LyricsState.Loaded)?.song
        val lyricsAlignment =
            remember(state.textPrefs.lyricsAlignment) {
                state.textPrefs.lyricsAlignment.toAlignment()
            }
        val actionsState =
            remember(
                loadedSong,
                state.selectedLines,
                state.source,
                state.syncedAvailable,
                state.sync,
                state.rushEnabled,
                state.fitToScreen,
            ) {
                ActionsState(
                    song = loadedSong,
                    selectedLines = state.selectedLines,
                    source = state.source,
                    syncedAvailable = state.syncedAvailable,
                    sync = state.sync,
                    rushEnabled = state.rushEnabled,
                    fitToScreen = state.fitToScreen,
                )
            }

        LaunchedEffect(songId) {
            if (songId == null) return@LaunchedEffect
            delay(100.milliseconds)
            lazyListState.animateScrollToItem(0)
            action(LyricsPageAction.OnSetPosition(0))
        }

        // The counter is observed from a coroutine instead of as an effect key, so a drag no
        // longer recomposes the page, and collectLatest restarts the timer on every new value.
        // snapshotFlow emits the current value on subscription, so the start-up behaviour stands.
        LaunchedEffect(state.hideUI) {
            if (!state.hideUI) return@LaunchedEffect
            snapshotFlow { interactions.intValue }
                .collectLatest {
                    delay(AutoHideControlsDelay)
                    controlsVisible = false
                }
        }

        // Content Start
        Box(
            modifier =
                Modifier.fillMaxSize().keepScreenOn().pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(pass = PointerEventPass.Initial)
                            // Showing the controls is one deduplicated write; restarting the hide
                            // timer only writes an int, which nothing reads in composition.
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
                            // Updating colors
                            LaunchedEffect(lyricsState.song.artUrl) {
                                lyricsState.song.artUrl?.let {
                                    action(LyricsPageAction.UpdateExtractedColors(it))
                                }
                            }

                            PageFill {
                                ApplyLyricsBackground(
                                    background = state.lyricsBackground,
                                    artUrl = lyricsState.song.artUrl,
                                    cardBackground = cardBackground,
                                    waveData = waveData,
                                    waveColors = waveColors,
                                    hypnoticColor1 = hypnoticColor1,
                                    hypnoticColor2 = hypnoticColor2,
                                )

                                Column(modifier = Modifier.widthIn(max = LyricsMaxWidth)) {
                                    if (windowSizeClass.isLyricsPortrait()) {
                                        // portrait ui
                                        Box(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(
                                                modifier =
                                                    Modifier.fillMaxWidth()
                                                        .padding(
                                                            start = 16.dp,
                                                            end = 16.dp,
                                                            top = 36.dp,
                                                        ),
                                                horizontalAlignment = lyricsAlignment,
                                            ) {
                                                Spacer(modifier = Modifier.height(20.dp))

                                                // Not animated while fitting, every frame of the
                                                // animation would change the space for the lyrics.
                                                // Hiding it regardless of the scroll position also
                                                // stops scrolling from changing that space.
                                                if (!state.fitToScreen) {
                                                    AnimatedVisibility(
                                                        visible = showArt && !state.sync
                                                    ) {
                                                        ArtFromUrl(
                                                            imageUrl = lyricsState.song.artUrl!!,
                                                            highlightColor = cardContent,
                                                            baseColor = Color.Transparent,
                                                            contentScale = ContentScale.Crop,
                                                            modifier =
                                                                Modifier.rushSharedBounds(
                                                                        "song_art_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                        getImageBoundsTransform(),
                                                                    )
                                                                    .size(80.dp)
                                                                    .aspectRatio(1f)
                                                                    .clip(
                                                                        MaterialTheme.shapes.small
                                                                    ),
                                                        )
                                                    }
                                                }

                                                Text(
                                                    text = lyricsState.song.title,
                                                    style =
                                                        MaterialTheme.typography.headlineMedium
                                                            .copy(fontFamily = flexFontRounded()),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier =
                                                        Modifier.rushSharedBounds(
                                                                "song_title_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                boundsTransform =
                                                                    getTextBoundsTransform(),
                                                            )
                                                            .padding(top = 8.dp)
                                                            .basicMarquee(),
                                                )

                                                Text(
                                                    text = lyricsState.song.artists,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontFamily = flexFontRounded(),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier =
                                                        Modifier.rushSharedBounds(
                                                                "song_artist_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                boundsTransform =
                                                                    getTextBoundsTransform(),
                                                            )
                                                            .basicMarquee(),
                                                )

                                                // Actions Row
                                                AnimatedVisibility(visible = controlsVisible) {
                                                    Row(
                                                        modifier =
                                                            Modifier.padding(vertical = 8.dp)
                                                                .animateContentSize()
                                                                .horizontalScroll(
                                                                    rememberScrollState()
                                                                )
                                                    ) {
                                                        Actions(
                                                            state = actionsState,
                                                            action = action,
                                                            notificationAccess = notificationAccess,
                                                            cardBackground = cardBackground,
                                                            cardContent = cardContent,
                                                            onShare = onShare,
                                                            onEdit = onNavigateToCustomisations,
                                                            isCustomisationsOpened =
                                                                isCustomisationsOpened,
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (!state.sync) {
                                            PlainLyrics(
                                                state = state,
                                                lazyListState = lazyListState,
                                                cardContent = cardContent,
                                                action = action,
                                                modifier =
                                                    Modifier.weight(1f).conditional(
                                                        !state.fitToScreen
                                                    ) {
                                                        fadeTopToBottom(
                                                            progressiveBlur = progressiveBlur
                                                        )
                                                    },
                                                onOpenSearchSheet = onOpenSearchSheet,
                                                fitInsets =
                                                    WindowInsets.safeDrawing.only(
                                                        WindowInsetsSides.Bottom
                                                    ),
                                                fitOverlayClearance = fitOverlayClearance,
                                            )
                                        } else if (lyricsState.song.ttmlLyrics != null) {
                                            SyllableSyncedLyrics(
                                                state = state,
                                                position = position,
                                                speed = speed,
                                                lazyListState = lazyListState,
                                                cardContent = cardContent,
                                                action = action,
                                                modifier =
                                                    Modifier.weight(1f)
                                                        .fadeTopToBottom(
                                                            progressiveBlur = progressiveBlur
                                                        ),
                                            )
                                        } else if (lyricsState.song.syncedLyrics != null) {
                                            LineSyncedLyrics(
                                                state = state,
                                                position = position,
                                                speed = speed,
                                                lazyListState = lazyListState,
                                                cardContent = cardContent,
                                                action = action,
                                                modifier =
                                                    Modifier.weight(1f)
                                                        .fadeTopToBottom(
                                                            progressiveBlur = progressiveBlur
                                                        ),
                                            )
                                        }
                                    } else {
                                        // landscape UI
                                        Row(
                                            modifier =
                                                Modifier.fillMaxSize()
                                                    .padding(start = 36.dp, end = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        ) {
                                            val controlsAlpha =
                                                animateFloatAsState(
                                                    targetValue = if (controlsVisible) 1f else 0f,
                                                    label = "controlsAlpha",
                                                )
                                            Column(
                                                modifier =
                                                    Modifier.animateContentSize()
                                                        .verticalScroll(rememberScrollState())
                                                        .graphicsLayer {
                                                            alpha = controlsAlpha.value
                                                        }
                                            ) {
                                                Actions(
                                                    state = actionsState,
                                                    action = action,
                                                    notificationAccess = notificationAccess,
                                                    cardBackground = cardBackground,
                                                    cardContent = cardContent,
                                                    onShare = onShare,
                                                    onEdit = onNavigateToCustomisations,
                                                    isCustomisationsOpened = isCustomisationsOpened,
                                                )
                                            }

                                            Column(
                                                modifier =
                                                    Modifier.fillMaxWidth(0.3f)
                                                        .animateContentSize(),
                                                horizontalAlignment = Alignment.Start,
                                            ) {
                                                ArtFromUrl(
                                                    imageUrl = lyricsState.song.artUrl!!,
                                                    highlightColor = cardContent,
                                                    baseColor = Color.Transparent,
                                                    contentScale = ContentScale.Fit,
                                                    modifier =
                                                        Modifier.rushSharedBounds(
                                                                "song_art_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                getImageBoundsTransform(),
                                                            )
                                                            .fillMaxWidth(0.8f)
                                                            .aspectRatio(1f)
                                                            .clip(MaterialTheme.shapes.large),
                                                )

                                                Spacer(modifier = Modifier.height(12.dp))

                                                Text(
                                                    text = lyricsState.song.title,
                                                    style =
                                                        MaterialTheme.typography.titleLarge.copy(
                                                            fontFamily = flexFontRounded()
                                                        ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier =
                                                        Modifier.rushSharedBounds(
                                                                "song_title_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                getTextBoundsTransform(),
                                                            )
                                                            .basicMarquee(),
                                                )

                                                Text(
                                                    text = lyricsState.song.artists,
                                                    style =
                                                        MaterialTheme.typography.bodyMedium.copy(
                                                            fontFamily = flexFontRounded()
                                                        ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier =
                                                        Modifier.rushSharedBounds(
                                                                "song_artist_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                getTextBoundsTransform(),
                                                            )
                                                            .basicMarquee(),
                                                )
                                            }

                                            if (!state.sync) {
                                                PlainLyrics(
                                                    state = state,
                                                    lazyListState = lazyListState,
                                                    cardContent = cardContent,
                                                    action = action,
                                                    onOpenSearchSheet = onOpenSearchSheet,
                                                    modifier =
                                                        Modifier.weight(1f)
                                                            .fillMaxHeight()
                                                            .conditional(!state.fitToScreen) {
                                                                fadeTopToBottom(
                                                                    progressiveBlur =
                                                                        progressiveBlur
                                                                )
                                                            },
                                                    fitInsets =
                                                        WindowInsets.safeDrawing.only(
                                                            WindowInsetsSides.Vertical +
                                                                WindowInsetsSides.End
                                                        ),
                                                    fitOverlayClearance = fitOverlayClearance,
                                                )
                                            } else if (lyricsState.song.ttmlLyrics != null) {
                                                SyllableSyncedLyrics(
                                                    state = state,
                                                    position = position,
                                                    speed = speed,
                                                    lazyListState = lazyListState,
                                                    cardContent = cardContent,
                                                    action = action,
                                                    modifier =
                                                        Modifier.weight(1f)
                                                            .fillMaxHeight()
                                                            .fadeTopToBottom(
                                                                progressiveBlur = progressiveBlur
                                                            ),
                                                )
                                            } else if (lyricsState.song.syncedLyrics != null) {
                                                LineSyncedLyrics(
                                                    state = state,
                                                    position = position,
                                                    speed = speed,
                                                    lazyListState = lazyListState,
                                                    cardContent = cardContent,
                                                    action = action,
                                                    modifier =
                                                        Modifier.weight(1f)
                                                            .fillMaxHeight()
                                                            .fadeTopToBottom(
                                                                progressiveBlur = progressiveBlur
                                                            ),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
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
                // AnimatedVisibility rather than an animated alpha: the overlay is taken out of
                // the composition when it is hidden, and no animated float is read in composition.
                AnimatedVisibility(
                    visible = state.rushEnabled,
                    enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()),
                    exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                ) {
                    Box(modifier = Modifier.widthIn(max = 150.dp)) {
                        AnimatedContent(
                            targetState = state.searchState,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "searchState",
                        ) { searchState ->
                            when (searchState) {
                                SearchState.Idle -> {}
                                is SearchState.Searching -> {
                                    LaunchedEffect(Unit) { controlsVisible = true }

                                    Card(
                                        modifier =
                                            Modifier.onSizeChanged {
                                                rushOverlayHeight = it.height
                                            },
                                        shape = RoundedCornerShape(100.dp),
                                        colors =
                                            CardDefaults.cardColors(
                                                contentColor = cardBackground,
                                                containerColor = cardContent,
                                            ),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            LoadingIndicator(
                                                color = cardBackground,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = searchState.query,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }

                                SearchState.UserPrompt -> {
                                    LaunchedEffect(Unit) { controlsVisible = true }

                                    Card(
                                        modifier =
                                            Modifier.onSizeChanged {
                                                rushOverlayHeight = it.height
                                            },
                                        shape = RoundedCornerShape(100.dp),
                                        colors =
                                            CardDefaults.cardColors(
                                                contentColor = cardBackground,
                                                containerColor = cardContent,
                                            ),
                                        onClick = onOpenSearchSheet,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                painter = painterResource(Res.drawable.search_off),
                                                contentDescription = "No exact match found",
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column {
                                                Text(
                                                    text = stringResource(Res.string.not_found),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = stringResource(Res.string.open_search),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = state.sync,
                    enter = fadeIn(MaterialTheme.motionScheme.fastSpatialSpec()),
                    exit = fadeOut(MaterialTheme.motionScheme.fastSpatialSpec()),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { action(LyricsPageAction.OnPlayPrevious) },
                            colors =
                                IconButtonDefaults.outlinedIconButtonColors(
                                    contentColor = cardBackground,
                                    containerColor = cardContent,
                                ),
                            shapes =
                                IconButtonShapes(
                                    shape = CircleShape,
                                    pressedShape = RoundedCornerShape(16.dp),
                                ),
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.skip_previous),
                                contentDescription = "Skip Previous",
                            )
                        }

                        IconButton(
                            colors =
                                IconButtonDefaults.iconButtonColors(
                                    contentColor = cardBackground,
                                    containerColor = cardContent,
                                ),
                            shapes =
                                IconButtonShapes(
                                    shape = CircleShape,
                                    pressedShape = RoundedCornerShape(16.dp),
                                ),
                            onClick = { action(LyricsPageAction.OnPauseOrResume) },
                            modifier =
                                Modifier.conditional(
                                        state.lyricsBackground in audioDependentBackgrounds
                                    ) {
                                        glowBackground(
                                            { (24 * glowMultiplier.value).dp },
                                            CircleShape,
                                            cardContent,
                                        )
                                    }
                                    .height(60.dp)
                                    .width(120.dp),
                        ) {
                            Icon(
                                painter =
                                    painterResource(
                                        if (speed == 0f) {
                                            Res.drawable.play
                                        } else {
                                            Res.drawable.pause
                                        }
                                    ),
                                contentDescription = "Pause or Resume",
                            )
                        }

                        IconButton(
                            onClick = { action(LyricsPageAction.OnPlayNext) },
                            shapes =
                                IconButtonShapes(
                                    shape = CircleShape,
                                    pressedShape = RoundedCornerShape(16.dp),
                                ),
                            colors =
                                IconButtonDefaults.outlinedIconButtonColors(
                                    contentColor = cardBackground,
                                    containerColor = cardContent,
                                ),
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.skip_next),
                                contentDescription = "Skip Next",
                            )
                        }
                    }
                }
            }
        }

        // Lyrics Correction from LRCLIB
        if (state.lyricsCorrect) {
            LrcCorrectDialog(
                action = action,
                state = state,
                track = (state.lyricsState as? LyricsState.Loaded)?.song?.title ?: "",
                artist = (state.lyricsState as? LyricsState.Loaded)?.song?.artists ?: "",
            )
        }
    }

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
    LyricsPage(
        onNavigateToCustomisations = {},
        onShare = {},
        action = {},
        state =
            LyricsPageState(
                session =
                    SessionState(
                        song =
                            SongUi(
                                id = 0L,
                                title = "Sample Title",
                                artists = "Sample Artist",
                                album = "Sample Album",
                                sourceUrl = "",
                                artUrl = "",
                                lyrics =
                                    (0..100).associateWith { "Line No : $it" }.entries.toList(),
                                syncedLyrics = (0..100).map { Lyric(it.toLong(), "Line No : $it") },
                                geniusLyrics = null,
                                ttmlLyrics = null,
                            ),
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
                lyricsState =
                    LyricsState.Loaded(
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
                    ),
            ),
        notificationAccess = true,
        playbackInfo = remember { mutableStateOf(PlaybackInfo()) },
        isCustomisationsOpened = false,
        onOpenSearchSheet = {},
    )
}
