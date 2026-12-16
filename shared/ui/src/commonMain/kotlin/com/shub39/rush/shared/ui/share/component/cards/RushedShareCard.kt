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
package com.shub39.rush.shared.ui.share.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import com.shub39.rush.shared.core.dataclasses.SongDetails
import com.shub39.rush.shared.ui.RushPreviewWrapper
import com.shub39.rush.shared.ui.component.ArtFromUrl
import com.shub39.rush.shared.ui.fromPx
import com.shub39.rush.shared.ui.pxToDp
import com.shub39.rush.shared.ui.theme.flexFontRounded
import io.github.vinceglb.filekit.PlatformFile
import org.jetbrains.compose.resources.Font
import rush.shared.ui.generated.resources.Res
import rush.shared.ui.generated.resources.google_sans_flex

@Composable
fun RushedShareCard(
    modifier: Modifier,
    song: SongDetails,
    sortedLines: Map<Int, String>,
    cardColors: CardColors,
    cardCorners: RoundedCornerShape,
    selectedImage: PlatformFile?,
    albumArtShape: Shape = CircleShape,
) {
    val font = FontFamily(Font(Res.font.google_sans_flex))

    Box(modifier = modifier.clip(cardCorners)) {
        ArtFromUrl(
            imageUrl = selectedImage?.toString() ?: song.artUrl,
            modifier = Modifier.matchParentSize().blur(pxToDp(10)),
        )

        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .background(cardColors.containerColor.copy(0.5f))
                    .matchParentSize()
        )

        Column(
            modifier = Modifier.fillMaxWidth().padding(pxToDp(48)).align(Alignment.BottomStart)
        ) {
            // A handful of lines rendered into a fixed box that never scrolls: a plain Column
            // avoids the virtualisation, prefetch and item-animator machinery entirely. One
            // remember also stops it re-allocating the list on every recomposition.
            val lines = remember(sortedLines) { sortedLines.values.toList() }
            Column(verticalArrangement = Arrangement.spacedBy(pxToDp(16))) {
                lines.forEach { line ->
                    Card(colors = cardColors, shape = cardCorners) {
                        Text(
                            text = line,
                            color = cardColors.contentColor,
                            style =
                                MaterialTheme.typography.bodyMedium
                                    .copy(fontFamily = font)
                                    .fromPx(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 42,
                                        letterSpacing = 0,
                                        lineHeight = 48,
                                    ),
                            modifier = Modifier.padding(pxToDp(16)),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.padding(pxToDp(20)))

            Row(verticalAlignment = Alignment.CenterVertically) {
                ArtFromUrl(
                    imageUrl = song.artUrl,
                    modifier = Modifier.clip(albumArtShape).size(pxToDp(100)),
                )

                Spacer(modifier = Modifier.padding(pxToDp(8)))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        color = cardColors.contentColor,
                        maxLines = 1,
                        style =
                            MaterialTheme.typography.titleMedium
                                .copy(fontFamily = flexFontRounded())
                                .fromPx(fontSize = 32, letterSpacing = 0, lineHeight = 32),
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = song.artist,
                        style =
                            MaterialTheme.typography.bodySmall
                                .copy(fontFamily = font)
                                .fromPx(fontSize = 28, letterSpacing = 0, lineHeight = 24),
                        color = cardColors.contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@PreviewWrapper(RushPreviewWrapper::class)
@Preview
@Composable
private fun Preview() {
    RushedShareCard(
        modifier = Modifier.width(pxToDp(720)).heightIn(max = pxToDp(1280)),
        song = SongDetails(title = "Test Song", artist = "Eminem", null, ""),
        sortedLines =
            (0..5)
                .associateWith { "This is a simple line $it" }
                .plus(
                    6 to
                        "Hello this is a very very very very very the quick browm fox jumps over the lazy dog"
                ),
        cardColors =
            CardDefaults.cardColors(
                contentColor = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.primary,
            ),
        cardCorners = RoundedCornerShape(pxToDp(48)),
        selectedImage = null,
    )
}
