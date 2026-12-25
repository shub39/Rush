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
package com.shub39.rush.shared.ui.saved.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.core.dataclasses.Song
import com.shub39.rush.shared.ui.component.ArtFromUrl
import com.shub39.rush.shared.ui.navigation.LocalSharedTransitionScope
import com.shub39.rush.shared.ui.navigation.getImageBoundsTransform
import com.shub39.rush.shared.ui.navigation.getTextBoundsTransform
import com.shub39.rush.shared.ui.navigation.rushSharedBounds
import org.jetbrains.compose.resources.painterResource
import rush.shared.ui.generated.resources.Res
import rush.shared.ui.generated.resources.delete

/**
 * The shared transition keys of one song, built once per song instead of being concatenated five
 * times per item on every recomposition of the saved list.
 */
private class SongSharedKeys(title: String, artists: String) {
    val card = "song_card_${title}_$artists"
    val art = "song_art_${title}_$artists"
    val text = "song_title_${title}_$artists"
    val artist = "song_artist_${title}_$artists"
}

@Composable
fun SongCard(song: Song, onClick: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    // Keyed on the two fields the keys are made of: hashing the whole Song would compare its
    // lyrics strings on every recomposition.
    val keys = remember(song.title, song.artists) { SongSharedKeys(song.title, song.artists) }
    val sharedTransitionScope = LocalSharedTransitionScope.current

    // Shared transitions are only instantiated for items that reach the viewport, so the items the
    // list pre-fetches during a fling never allocate a transition scope.
    var visible by remember { mutableStateOf(false) }
    val transitionsEnabled = visible && sharedTransitionScope != null

    ListItem(
        modifier =
            modifier
                .onVisibilityChanged(minFractionVisible = 0.01f) { visible = it }
                .then(
                    if (transitionsEnabled) {
                        Modifier.rushSharedBounds(keys.card, getTextBoundsTransform())
                    } else {
                        Modifier
                    }
                )
                .clickable { onClick() },
        leadingContent = {
            ArtFromUrl(
                imageUrl = song.artUrl,
                modifier =
                    Modifier.then(
                            if (transitionsEnabled) {
                                Modifier.rushSharedBounds(keys.art, getImageBoundsTransform())
                            } else {
                                Modifier
                            }
                        )
                        .size(70.dp)
                        .clip(MaterialTheme.shapes.small),
            )
        },
        content = {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    Modifier.then(
                        if (transitionsEnabled) {
                            Modifier.rushSharedBounds(keys.text)
                        } else {
                            Modifier
                        }
                    ),
            )
        },
        supportingContent = {
            Text(
                text = song.artists,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier =
                    Modifier.then(
                        if (transitionsEnabled) {
                            Modifier.rushSharedBounds(keys.artist)
                        } else {
                            Modifier
                        }
                    ),
            )
        },
        trailingContent = {
            IconButton(onClick = { onDelete() }) {
                Icon(painter = painterResource(Res.drawable.delete), contentDescription = "Delete")
            }
        },
    )
}
