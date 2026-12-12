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
package com.shub39.rush.screenshots

import androidx.compose.ui.graphics.toArgb
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Contents of `sample_songs.json`, the fixture library the marketing frames are rendered from.
 *
 * The fixtures are real songs exported from the app's own library: title, artists, album, artwork
 * URL, plain lyrics and LRC lyrics are copied verbatim, so a frame shows exactly what the app shows
 * for that song. Only [SampleSongResource.cardColor] is added on top, because the app extracts it
 * from the artwork at runtime and a screenshot must not depend on that extraction.
 *
 * @param savedOrder keys of the songs shown on the saved page, in the order the app would list them
 *   by the time they were added.
 * @param songs the fixtures, matched by [SampleSongResource.key].
 */
@Serializable
internal data class SampleSongsFile(
    val songs: List<SampleSongResource>,
    val savedOrder: List<String> = emptyList(),
)

/** One fixture song, as described by `sample_songs.json`. */
@Serializable
internal data class SampleSongResource(
    /** Stable identifier, referenced by `frames.json`. */
    val key: String,
    val title: String,
    val artists: String,
    val album: String,
    /** Album art on the lyrics provider's CDN, resolved by [ArtworkCache] before a render. */
    val artUrl: String? = null,
    /** The colour the app would extract from [artUrl], `#rrggbb`, so a render is stable. */
    val cardColor: String,
    /** Plain lyrics, one line per entry, blank lines between the stanzas. */
    val lyrics: String,
    /** Time coded lyrics in LRC format, null when the song has none. */
    val syncedLyrics: String? = null,
)

private val sampleSongsJson = Json { ignoreUnknownKeys = true }

/** Path of the song fixture resource, relative to the module's `resources` directory. */
internal const val SAMPLE_SONGS_RESOURCE = "/sample_songs.json"

/** Parses the fixture library, keeping the order of the JSON array. */
internal fun parseSampleSongs(json: String): SampleSongsFile =
    sampleSongsJson.decodeFromString(json)

/** Reads a classpath resource, failing loudly when the resource was not packaged. */
internal fun readResource(name: String): String =
    checkNotNull(SampleSongResource::class.java.getResourceAsStream(name)) {
            "Missing resource $name"
        }
        .bufferedReader()
        .use { it.readText() }

/** Maps the JSON fixture onto the model the frames render. */
internal fun SampleSongResource.toSampleSong(): SampleSong =
    SampleSong(
        key = key,
        title = title,
        artists = artists,
        album = album,
        remoteArtUrl = artUrl,
        cardColor = cardColor.toColour().toArgb(),
        lyrics = lyrics.trim(),
        syncedLyrics = syncedLyrics?.trim()?.takeIf { it.isNotEmpty() },
    )
