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
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shub39.rush.shared.core.dataclasses.Lyric
import com.shub39.rush.shared.core.dataclasses.LyricsPrefs
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.ui.RushPreviewWrapper
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState
import com.shub39.rush.shared.ui.lyrics.TextPrefs
import com.shub39.rush.shared.ui.lyrics.calculateLineProgress
import com.shub39.rush.shared.ui.lyrics.getCurrentLyricIndex
import com.shub39.rush.shared.ui.lyrics.getNextLyricTime
import com.shub39.rush.shared.ui.lyrics.toTransformOrigin
import com.shub39.rush.shared.ui.toAlignment
import com.shub39.rush.shared.ui.toArrangement
import com.shub39.rush.shared.ui.toTextAlignment
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

@Composable
fun LineSyncedLyrics(
    state: LyricsPageState,
    position: () -> Long,
    speed: Float,
    lazyListState: LazyListState,
    cardContent: Color,
    action: (LyricsPageAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val song = (state.lyricsState as? LyricsState.Loaded)?.song ?: return
    val syncedLyrics = song.syncedLyrics ?: return

    // O(log n) and cheap: caching it in a `remember` keyed on the position would re-create the slot
    // entry ten times a second and never hit anyway.
    val currentPlayingIndex = getCurrentLyricIndex(position(), syncedLyrics).coerceAtLeast(0)

    val romanizedSynced =
        remember(state.romanizationEnabled, song) {
            if (state.romanizationEnabled) song.romanizedSyncedLyrics else emptyMap()
        }

    BaseSyncedLyrics(
        state = state,
        position = position,
        speed = speed,
        lazyListState = lazyListState,
        items = syncedLyrics,
        currentPlayingIndex = currentPlayingIndex,
        itemKey = { index, lyric -> "${index}_${lyric.time}" },
        modifier = modifier,
    ) { index, lyric, blur ->
        // Read once per item composition, not per animation frame.
        val currentTime = position()
        val isCurrent = index == currentPlayingIndex
        val nextTime = getNextLyricTime(index, syncedLyrics)

        val animatedProgress =
            animateFloatAsState(
                targetValue =
                    calculateLineProgress(
                        currentTime = currentTime,
                        startTime = lyric.time / 1000.0,
                        nextTime = nextTime?.toDouble()?.div(1000.0),
                    ),
                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "animatedProgress",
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
                        lyric.time <= currentTime -> cardContent
                        else -> cardContent.copy(0.3f)
                    },
                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "textColor",
            )

        val glowAlpha =
            animateDpAsState(
                targetValue = if (!state.blurSyncedLyrics || !isCurrent) 0.dp else 2.dp,
                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "glowAlpha",
            )

        SyncedLyric(
            textPrefs = state.textPrefs,
            blur = blur,
            action = action,
            lyric = lyric,
            romanizedText = romanizedSynced[lyric.time],
            underTextAlpha = underTextAlpha,
            glowAlpha = glowAlpha,
            textColor = textColor,
            scale = scale,
            animatedProgress = animatedProgress,
        )
    }
}

/**
 * A single line of line-synced lyrics.
 *
 * Every animated value arrives as a [State] and is read where it is consumed: [scale] and
 * [animatedProgress] are only read in the draw phase, so a running line animation no longer
 * recomposes this composable on every frame.
 */
@Composable
fun SyncedLyric(
    textPrefs: TextPrefs,
    blur: State<Dp>,
    action: (LyricsPageAction) -> Unit,
    lyric: Lyric,
    romanizedText: String?,
    underTextAlpha: State<Float>,
    glowAlpha: State<Dp>,
    textColor: State<Color>,
    scale: State<Float>,
    animatedProgress: State<Float>,
    modifier: Modifier = Modifier,
) {
    val hapticFeedback = LocalHapticFeedback.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = textPrefs.lyricsAlignment.toArrangement(),
    ) {
        Box(
            modifier =
                Modifier.graphicsLayer {
                        val currentScale = scale.value // Draw phase read
                        scaleX = currentScale
                        scaleY = currentScale
                        transformOrigin = textPrefs.lyricsAlignment.toTransformOrigin()
                    }
                    .blur(radius = blur.value, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable {
                        action(LyricsPageAction.OnSeek(lyric.time))
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
            contentAlignment = Alignment.Center,
        ) {
            if (lyric.text.isNotEmpty()) {
                Column(
                    horizontalAlignment = textPrefs.lyricsAlignment.toAlignment(),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                ) {
                    Box {
                        // The glow layer animates at line boundaries only, so reading it here is
                        // cheaper than an extra offscreen layer.
                        val glowRadius = glowAlpha.value
                        val color = textColor.value

                        Text(
                            text = lyric.text,
                            fontWeight = FontWeight.Bold,
                            color = color.copy(alpha = underTextAlpha.value),
                            fontSize = textPrefs.fontSize.sp,
                            letterSpacing = textPrefs.letterSpacing.sp,
                            lineHeight = textPrefs.lineHeight.sp,
                            textAlign = textPrefs.lyricsAlignment.toTextAlignment(),
                            modifier =
                                Modifier.blur(
                                    radius = glowRadius,
                                    edgeTreatment = BlurredEdgeTreatment.Unbounded,
                                ),
                        )

                        Text(
                            text = lyric.text,
                            fontWeight = FontWeight.Bold,
                            color = color,
                            fontSize = textPrefs.fontSize.sp,
                            letterSpacing = textPrefs.letterSpacing.sp,
                            lineHeight = textPrefs.lineHeight.sp,
                            textAlign = textPrefs.lyricsAlignment.toTextAlignment(),
                        )
                    }

                    // Romanized text below
                    if (!romanizedText.isNullOrBlank()) {
                        Text(
                            text = romanizedText,
                            fontWeight = FontWeight.Normal,
                            color = textColor.value.copy(alpha = 0.7f),
                            fontSize = (textPrefs.fontSize * 0.75f).sp,
                            letterSpacing = textPrefs.letterSpacing.sp,
                            lineHeight = (textPrefs.lineHeight * 0.75f).sp,
                            textAlign = textPrefs.lyricsAlignment.toTextAlignment(),
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            } else {
                DotLoadingProgress(
                    progress = { animatedProgress.value },
                    color = textColor.value,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}

@PreviewWrapper(RushPreviewWrapper::class)
@Preview
@Composable
private fun LineSyncedLyricsPreview() {
    var position by remember { mutableLongStateOf(0L) }
    val lyrics = remember {
        listOf(
            Lyric(0, "Welcome to Rush Lyrics App"),
            Lyric(3000, "This is a per-word highlight animation"),
            Lyric(6000, "It looks much better than a top-down mask"),
            Lyric(9000, "Words highlight sequentially as the song plays"),
            Lyric(12000, "With smooth transitions and blurring"),
            Lyric(15000, "Enjoy your music experience"),
            Lyric(18000, ""),
            Lyric(21000, "Almost there..."),
            Lyric(24000, "Restarting preview loop..."),
        )
    }

    LaunchedEffect(Unit) {
        val startTime = Clock.System.now().toEpochMilliseconds()
        while (true) {
            val elapsed = Clock.System.now().toEpochMilliseconds() - startTime
            position = elapsed % 27000
            delay(16.milliseconds)
        }
    }

    val state =
        LyricsPageState(
            prefs = LyricsPrefs(fontSize = 32f),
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
                            syncedLyrics = lyrics,
                            geniusLyrics = null,
                            ttmlLyrics = null,
                        )
                ),
        )

    Surface {
        Box(modifier = Modifier.fillMaxSize()) {
            LineSyncedLyrics(
                state = state,
                position = { position },
                speed = 1f,
                lazyListState = rememberLazyListState(),
                cardContent = MaterialTheme.colorScheme.onSurface,
                action = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
