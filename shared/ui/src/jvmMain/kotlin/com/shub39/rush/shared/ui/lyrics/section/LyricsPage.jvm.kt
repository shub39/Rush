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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.PlaybackInfo

@Composable
actual fun LyricsPage(
    modifier: Modifier,
    onNavigateToCustomisations: () -> Unit,
    onShare: () -> Unit,
    action: (LyricsPageAction) -> Unit,
    state: LyricsPageState,
    playbackInfo: State<PlaybackInfo>,
    notificationAccess: Boolean,
    isCustomisationsOpened: Boolean,
    onOpenSearchSheet: () -> Unit,
) {
    LyricsPageContent(
        modifier = modifier,
        onNavigateToCustomisations = onNavigateToCustomisations,
        onShare = onShare,
        action = action,
        state = state,
        playbackInfo = playbackInfo,
        waveData = remember { mutableStateOf(null) },
        notificationAccess = notificationAccess,
        isCustomisationsOpened = isCustomisationsOpened,
        onOpenSearchSheet = onOpenSearchSheet,
    )
}
