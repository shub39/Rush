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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shub39.rush.shared.core.dataclasses.ParsedLine
import com.shub39.rush.shared.core.dataclasses.ParsedWord
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.TextPrefs
import com.shub39.rush.shared.ui.lyrics.toTransformOrigin
import com.shub39.rush.shared.ui.theme.flexFontEmphasis
import com.shub39.rush.shared.ui.toAlignment
import com.shub39.rush.shared.ui.toArrangement
import com.shub39.rush.shared.ui.toTextAlignment

@Composable
fun SyllableLine(
    textPrefs: TextPrefs,
    blur: State<Dp>,
    action: (LyricsPageAction) -> Unit,
    line: ParsedLine,
    romanizedText: String?,
    textColor: State<Color>,
    scale: State<Float>,
    currentTime: Long,
    animatedProgress: State<Float>,
    underTextAlpha: State<Float>,
    isCurrent: Boolean,
    expressiveSyllables: Boolean,
    modifier: Modifier = Modifier,
) {
    val hapticFeedback = LocalHapticFeedback.current

    val baseTextStyle =
        MaterialTheme.typography.bodyLarge.copy(
            fontSize = textPrefs.fontSize.sp,
            letterSpacing = textPrefs.letterSpacing.sp,
            lineHeight = textPrefs.lineHeight.sp,
            textAlign = textPrefs.lyricsAlignment.toTextAlignment(),
            fontWeight = FontWeight.Bold
        )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = textPrefs.lyricsAlignment.toArrangement(),
    ) {
        Box(
            modifier =
                Modifier.graphicsLayer {
                        val currentScale = scale.value
                        scaleX = currentScale
                        scaleY = currentScale
                        transformOrigin = textPrefs.lyricsAlignment.toTransformOrigin()
                    }
                    .blur(radius = blur.value, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable {
                        action(LyricsPageAction.OnSeek((line.startTime * 1000).toLong()))
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
            contentAlignment = Alignment.Center,
        ) {
            if (line.words.isNotEmpty()) {
                val color = textColor.value
                val alpha = underTextAlpha.value
                val currentScale = scale.value

                Column(
                    horizontalAlignment = textPrefs.lyricsAlignment.toAlignment(),
                    modifier = Modifier.padding(vertical = 6.dp),
                ) {
                    FlowRow(horizontalArrangement = textPrefs.lyricsAlignment.toArrangement()) {
                        line.words.forEach { word ->
                            SyllableWord(
                                word = word,
                                currentTime = currentTime,
                                baseTextStyle = baseTextStyle,
                                expressiveSyllables = expressiveSyllables,
                                textColor = color,
                                underTextAlpha = alpha,
                                scale = currentScale,
                            )
                        }
                    }

                    if (!romanizedText.isNullOrBlank()) {
                        Text(
                            text = romanizedText,
                            fontWeight = FontWeight.Normal,
                            color = color.copy(alpha = 0.7f),
                            fontSize = (textPrefs.fontSize * 0.75f).sp,
                            letterSpacing = (textPrefs.letterSpacing * 0.75f).sp,
                            lineHeight = (textPrefs.lineHeight * 0.75f).sp,
                            textAlign = textPrefs.lyricsAlignment.toTextAlignment(),
                            modifier = Modifier.padding(4.dp),
                        )
                    }
                }
            } else if (line.text.isNotEmpty()) {
                val currentColor = textColor.value
                Column(horizontalAlignment = textPrefs.lyricsAlignment.toAlignment()) {
                    Text(
                        text = line.text,
                        fontWeight = FontWeight.Bold,
                        color =
                            if (isCurrent) currentColor
                            else currentColor.copy(alpha = underTextAlpha.value),
                        fontSize = textPrefs.fontSize.sp,
                        letterSpacing = textPrefs.letterSpacing.sp,
                        lineHeight = textPrefs.lineHeight.sp,
                        textAlign = textPrefs.lyricsAlignment.toTextAlignment(),
                        modifier = Modifier.padding(16.dp),
                    )

                    if (!romanizedText.isNullOrBlank()) {
                        Text(
                            text = romanizedText,
                            fontWeight = FontWeight.Normal,
                            color = currentColor.copy(alpha = 0.7f),
                            fontSize = (textPrefs.fontSize * 0.75f).sp,
                            letterSpacing = (textPrefs.letterSpacing * 0.75f).sp,
                            lineHeight = (textPrefs.lineHeight * 0.75f).sp,
                            textAlign = textPrefs.lyricsAlignment.toTextAlignment(),
                            modifier = Modifier.padding(4.dp),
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

@Composable
private fun SyllableWord(
    word: ParsedWord,
    currentTime: Long,
    baseTextStyle: TextStyle,
    expressiveSyllables: Boolean,
    textColor: Color,
    underTextAlpha: Float,
    scale: Float,
) {
    val wordStartTimeMs = remember(word) { (word.startTime * 1000).toLong() }
    val wordEndTimeMs = remember(word) { (word.endTime * 1000).toLong() }
    val duration = remember(word) { (wordEndTimeMs - wordStartTimeMs).coerceAtLeast(1) }

    val maxWordWeight =
        remember(duration) {
            when (duration) {
                in 0..500 -> 300
                in 501..1000 -> 500
                in 1001..1500 -> 700
                else -> 900
            }
        }

    val maxWordWidth =
        remember(duration) {
            when (duration) {
                in 0..500 -> 100f
                in 501..1000 -> 105f
                in 1001..1500 -> 110f
                in 1501..2000 -> 115f
                else -> 120f
            }
        }

    val wordProgress =
        remember(currentTime, wordStartTimeMs, wordEndTimeMs) {
            when {
                currentTime < wordStartTimeMs -> 0f
                currentTime > wordEndTimeMs -> 1f
                else -> (currentTime - wordStartTimeMs).toFloat() / duration
            }
        }

    val animatedProgress =
        animateFloatAsState(
            targetValue = wordProgress,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "wordProgress",
        )

    val isHighlighted = currentTime >= wordStartTimeMs
    val wordScale =
        animateFloatAsState(
            targetValue = if (isHighlighted || scale != 1f) 1f else 0.95f,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "wordScale",
        )
    val glowAlpha =
        animateFloatAsState(
            targetValue = if (isHighlighted) 2f else 0f,
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "glowAlpha",
        )

    val font1 = flexFontEmphasis(fontWeight = 300, fontWidth = 100f)
    val textStyle1 =
        remember(baseTextStyle, expressiveSyllables) {
            if (expressiveSyllables) {
                baseTextStyle.copy(fontFamily = font1)
            } else baseTextStyle
        }
    val font2 = flexFontEmphasis(fontWeight = maxWordWeight, fontWidth = maxWordWidth)
    val textStyle2 =
        remember(textStyle1, maxWordWidth, maxWordWeight, expressiveSyllables) {
            if (expressiveSyllables) {
                textStyle1.copy(fontFamily = font2)
            } else textStyle1
        }

    Box(
        modifier =
            Modifier.padding(horizontal = 4.dp).graphicsLayer {
                val currentScale = wordScale.value
                scaleX = currentScale
                scaleY = currentScale
            }
    ) {
        Text(text = word.text, style = textStyle2, modifier = Modifier.alpha(0f))

        Box(
            modifier =
                Modifier.matchParentSize()
                    .blur(
                        radius = glowAlpha.value.dp,
                        edgeTreatment = BlurredEdgeTreatment.Unbounded,
                    )
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithCache {
                        val feather = 16.dp.toPx()

                        onDrawWithContent {
                            drawContent()

                            val progress = animatedProgress.value
                            if (progress > 0f) {
                                val x = (size.width + feather) * progress
                                drawRect(
                                    brush =
                                        Brush.horizontalGradient(
                                            0f to Color.Transparent,
                                            ((x - feather) / size.width).coerceIn(0f, 1f) to
                                                Color.Transparent,
                                            (x / size.width).coerceIn(0f, 1f) to Color.Black,
                                            1f to Color.Black,
                                        ),
                                    blendMode = BlendMode.DstIn,
                                )
                            }
                        }
                    }
        ) {
            Text(
                text = word.text,
                style = textStyle1,
                color = textColor.copy(alpha = underTextAlpha),
            )
        }

        Box(
            modifier =
                Modifier.matchParentSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithCache {
                        val feather = 16.dp.toPx()

                        onDrawWithContent {
                            val progress = animatedProgress.value
                            if (progress > 0f) {
                                drawContent()
                                if (progress < 1f) {
                                    val x = (size.width + feather) * progress
                                    drawRect(
                                        brush =
                                            Brush.horizontalGradient(
                                                0f to Color.Black,
                                                ((x - feather) / size.width).coerceIn(0f, 1f) to
                                                    Color.Black,
                                                (x / size.width).coerceIn(0f, 1f) to
                                                    Color.Transparent,
                                                1f to Color.Transparent,
                                            ),
                                        blendMode = BlendMode.DstIn,
                                    )
                                }
                            }
                        }
                    }
        ) {
            Text(text = word.text, style = textStyle2, color = textColor)
        }
    }
}
