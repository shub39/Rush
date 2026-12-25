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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.ui.audioDependentBackgrounds
import com.shub39.rush.shared.ui.conditional
import com.shub39.rush.shared.ui.glowBackground
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import org.jetbrains.compose.resources.painterResource
import rush.shared.ui.generated.resources.Res
import rush.shared.ui.generated.resources.pause
import rush.shared.ui.generated.resources.play
import rush.shared.ui.generated.resources.skip_next
import rush.shared.ui.generated.resources.skip_previous

@Composable
fun PlaybackControls(
    state: LyricsPageState,
    action: (LyricsPageAction) -> Unit,
    cardBackground: Color,
    cardContent: Color,
    speed: Float,
    glowMultiplier: State<Float>,
) {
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
                    IconButtonShapes(shape = CircleShape, pressedShape = RoundedCornerShape(16.dp)),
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
                    IconButtonShapes(shape = CircleShape, pressedShape = RoundedCornerShape(16.dp)),
                onClick = { action(LyricsPageAction.OnPauseOrResume) },
                modifier =
                    Modifier.conditional(state.lyricsBackground in audioDependentBackgrounds) {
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
                        painterResource(if (speed == 0f) Res.drawable.play else Res.drawable.pause),
                    contentDescription = "Pause or Resume",
                )
            }

            IconButton(
                onClick = { action(LyricsPageAction.OnPlayNext) },
                shapes =
                    IconButtonShapes(shape = CircleShape, pressedShape = RoundedCornerShape(16.dp)),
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
