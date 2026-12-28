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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.ui.LocalWindowSizeClass
import com.shub39.rush.shared.ui.LyricsMaxWidth
import com.shub39.rush.shared.ui.WindowSize.Companion.isLyricsPortrait
import com.shub39.rush.shared.ui.component.ArtFromUrl
import com.shub39.rush.shared.ui.component.PageFill
import com.shub39.rush.shared.ui.fadeTopEdge
import com.shub39.rush.shared.ui.lyrics.ApplyLyricsBackground
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.component.Actions
import com.shub39.rush.shared.ui.lyrics.component.ActionsState
import com.shub39.rush.shared.ui.lyrics.component.CardColorPair
import com.shub39.rush.shared.ui.lyrics.component.LineSyncedLyrics
import com.shub39.rush.shared.ui.lyrics.component.PlainLyrics
import com.shub39.rush.shared.ui.lyrics.component.SyllableSyncedLyrics
import com.shub39.rush.shared.ui.lyrics.getHypnoticColors
import com.shub39.rush.shared.ui.lyrics.getWaveColors
import com.shub39.rush.shared.ui.navigation.getImageBoundsTransform
import com.shub39.rush.shared.ui.navigation.getTextBoundsTransform
import com.shub39.rush.shared.ui.navigation.rushSharedBounds
import com.shub39.rush.shared.ui.theme.flexFontRounded
import com.shub39.rush.shared.ui.toAlignment

@Composable
internal fun LoadedLyrics(
    state: LyricsPageState,
    song: SongUi,
    cardColors: CardColorPair,
    waveData: State<List<Byte>?>,
    lazyListState: LazyListState,
    position: () -> Long,
    speed: Float,
    controlsVisible: Boolean,
    showArt: Boolean,
    fitOverlayClearance: Dp,
    action: (LyricsPageAction) -> Unit,
    notificationAccess: Boolean,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    isCustomisationsOpened: Boolean,
    onOpenSearchSheet: () -> Unit,
) {
    val actionsState =
        remember(
            song,
            state.selectedLines,
            state.source,
            state.syncedAvailable,
            state.sync,
            state.rushEnabled,
            state.fitToScreen,
        ) {
            ActionsState(
                song = song,
                selectedLines = state.selectedLines,
                source = state.source,
                syncedAvailable = state.syncedAvailable,
                sync = state.sync,
                rushEnabled = state.rushEnabled,
                fitToScreen = state.fitToScreen,
            )
        }
    val waveColors = getWaveColors(state)
    val hypnoticColors = getHypnoticColors(state)

    PageFill {
        ApplyLyricsBackground(
            background = state.lyricsBackground,
            artUrl = song.artUrl,
            cardBackground = cardColors.background,
            waveData = waveData,
            waveColors = waveColors,
            hypnoticColor1 = hypnoticColors.first,
            hypnoticColor2 = hypnoticColors.second,
        )

        Column(modifier = Modifier.widthIn(max = LyricsMaxWidth)) {
            if (LocalWindowSizeClass.current.isLyricsPortrait()) {
                PortraitLyricsLayout(
                    state = state,
                    song = song,
                    cardColors = cardColors,
                    lazyListState = lazyListState,
                    position = position,
                    speed = speed,
                    controlsVisible = controlsVisible,
                    actionsState = actionsState,
                    action = action,
                    notificationAccess = notificationAccess,
                    onShare = onShare,
                    onEdit = onEdit,
                    isCustomisationsOpened = isCustomisationsOpened,
                    onOpenSearchSheet = onOpenSearchSheet,
                    showArt = showArt,
                    fitOverlayClearance = fitOverlayClearance,
                )
            } else {
                LandscapeLyricsLayout(
                    state = state,
                    song = song,
                    cardColors = cardColors,
                    lazyListState = lazyListState,
                    position = position,
                    speed = speed,
                    controlsVisible = controlsVisible,
                    actionsState = actionsState,
                    action = action,
                    notificationAccess = notificationAccess,
                    onShare = onShare,
                    onEdit = onEdit,
                    isCustomisationsOpened = isCustomisationsOpened,
                    onOpenSearchSheet = onOpenSearchSheet,
                    fitOverlayClearance = fitOverlayClearance,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.PortraitLyricsLayout(
    state: LyricsPageState,
    song: SongUi,
    cardColors: CardColorPair,
    lazyListState: LazyListState,
    position: () -> Long,
    speed: Float,
    controlsVisible: Boolean,
    actionsState: ActionsState,
    action: (LyricsPageAction) -> Unit,
    notificationAccess: Boolean,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    isCustomisationsOpened: Boolean,
    onOpenSearchSheet: () -> Unit,
    showArt: Boolean,
    fitOverlayClearance: Dp,
) {
    val lyricsAlignment =
        remember(state.textPrefs.lyricsAlignment) { state.textPrefs.lyricsAlignment.toAlignment() }

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 36.dp),
            horizontalAlignment = lyricsAlignment,
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            if (!state.fitToScreen) {
                AnimatedVisibility(visible = showArt && !state.sync) {
                    ArtFromUrl(
                        imageUrl = song.artUrl!!,
                        highlightColor = cardColors.content,
                        baseColor = Color.Transparent,
                        contentScale = ContentScale.Crop,
                        modifier =
                            Modifier.rushSharedBounds(
                                    "song_art_${song.title}_${song.artists}",
                                    getImageBoundsTransform(),
                                )
                                .size(80.dp)
                                .aspectRatio(1f)
                                .clip(MaterialTheme.shapes.small),
                    )
                }
            }

            Text(
                text = song.title,
                style =
                    MaterialTheme.typography.headlineMedium.copy(fontFamily = flexFontRounded()),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    Modifier.rushSharedBounds(
                            "song_title_${song.title}_${song.artists}",
                            boundsTransform = getTextBoundsTransform(),
                        )
                        .padding(top = 8.dp)
                        .basicMarquee(),
            )

            Text(
                text = song.artists,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = flexFontRounded(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    Modifier.rushSharedBounds(
                            "song_artist_${song.title}_${song.artists}",
                            boundsTransform = getTextBoundsTransform(),
                        )
                        .basicMarquee(),
            )

            AnimatedVisibility(visible = controlsVisible) {
                Row(
                    modifier =
                        Modifier.padding(vertical = 8.dp)
                            .animateContentSize()
                            .horizontalScroll(rememberScrollState())
                ) {
                    Actions(
                        state = actionsState,
                        action = action,
                        notificationAccess = notificationAccess,
                        cardBackground = cardColors.background,
                        cardContent = cardColors.content,
                        onShare = onShare,
                        onEdit = onEdit,
                        isCustomisationsOpened = isCustomisationsOpened,
                    )
                }
            }
        }
    }

    LyricsPane(
        state = state,
        song = song,
        cardContent = cardColors.content,
        lazyListState = lazyListState,
        position = position,
        speed = speed,
        action = action,
        onOpenSearchSheet = onOpenSearchSheet,
        fitInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom),
        fitOverlayClearance = fitOverlayClearance,
        modifier = Modifier.weight(1f),
    )
}

@Composable
private fun LandscapeLyricsLayout(
    state: LyricsPageState,
    song: SongUi,
    cardColors: CardColorPair,
    lazyListState: LazyListState,
    position: () -> Long,
    speed: Float,
    controlsVisible: Boolean,
    actionsState: ActionsState,
    action: (LyricsPageAction) -> Unit,
    notificationAccess: Boolean,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    isCustomisationsOpened: Boolean,
    onOpenSearchSheet: () -> Unit,
    fitOverlayClearance: Dp,
) {
    Row(
        modifier = Modifier.fillMaxSize().padding(start = 36.dp, end = 16.dp),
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
                Modifier.animateContentSize().verticalScroll(rememberScrollState()).graphicsLayer {
                    alpha = controlsAlpha.value
                }
        ) {
            Actions(
                state = actionsState,
                action = action,
                notificationAccess = notificationAccess,
                cardBackground = cardColors.background,
                cardContent = cardColors.content,
                onShare = onShare,
                onEdit = onEdit,
                isCustomisationsOpened = isCustomisationsOpened,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(0.3f).animateContentSize(),
            horizontalAlignment = Alignment.Start,
        ) {
            ArtFromUrl(
                imageUrl = song.artUrl!!,
                highlightColor = cardColors.content,
                baseColor = Color.Transparent,
                contentScale = ContentScale.Fit,
                modifier =
                    Modifier.rushSharedBounds(
                            "song_art_${song.title}_${song.artists}",
                            getImageBoundsTransform(),
                        )
                        .fillMaxWidth(0.8f)
                        .aspectRatio(1f)
                        .clip(MaterialTheme.shapes.large),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = song.title,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = flexFontRounded()),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    Modifier.rushSharedBounds(
                            "song_title_${song.title}_${song.artists}",
                            getTextBoundsTransform(),
                        )
                        .basicMarquee(),
            )

            Text(
                text = song.artists,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = flexFontRounded()),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    Modifier.rushSharedBounds(
                            "song_artist_${song.title}_${song.artists}",
                            getTextBoundsTransform(),
                        )
                        .basicMarquee(),
            )
        }

        LyricsPane(
            state = state,
            song = song,
            cardContent = cardColors.content,
            lazyListState = lazyListState,
            position = position,
            speed = speed,
            action = action,
            onOpenSearchSheet = onOpenSearchSheet,
            fitInsets =
                WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End),
            fitOverlayClearance = fitOverlayClearance,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
    }
}

@Composable
private fun LyricsPane(
    state: LyricsPageState,
    song: SongUi,
    cardContent: Color,
    lazyListState: LazyListState,
    position: () -> Long,
    speed: Float,
    action: (LyricsPageAction) -> Unit,
    onOpenSearchSheet: () -> Unit,
    fitInsets: WindowInsets,
    fitOverlayClearance: Dp,
    modifier: Modifier = Modifier,
) {
    when {
        !state.sync ->
            PlainLyrics(
                state = state,
                lazyListState = lazyListState,
                cardContent = cardContent,
                action = action,
                modifier = if (state.fitToScreen) modifier else modifier.fadeTopEdge(),
                onOpenSearchSheet = onOpenSearchSheet,
                fitInsets = fitInsets,
                fitOverlayClearance = fitOverlayClearance,
            )
        song.syllableLyrics != null ->
            SyllableSyncedLyrics(
                state = state,
                position = position,
                speed = speed,
                lazyListState = lazyListState,
                cardContent = cardContent,
                action = action,
                modifier = modifier.fadeTopEdge(),
            )
        song.syncedLyrics != null ->
            LineSyncedLyrics(
                state = state,
                position = position,
                speed = speed,
                lazyListState = lazyListState,
                cardContent = cardContent,
                action = action,
                modifier = modifier.fadeTopEdge(),
            )
    }
}
