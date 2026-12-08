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

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** The app screen drawn inside a marketing frame. */
@Serializable
enum class ScreenKind {
    LYRICS_PLAIN,
    LYRICS_SELECTED,
    LYRICS_SYNCED,
    SHARE,
    SHARE_EDIT,
    CUSTOMISATION,
    SAVED,
}

/** Aspect ratio of the frame. Phone frames are 1620x2880, wide frames 3840x2160. */
@Serializable
enum class FrameLayout {
    PHONE,
    WIDE,
}

/**
 * One marketing screenshot, as described by `frames.json`.
 *
 * Everything that the copywriter may want to change lives here and not in Kotlin: the file name,
 * the headline, which screen is shown, which demo song it uses and the palette of the frame.
 *
 * @param file the PNG file name inside the output directory, e.g. `1.png`.
 * @param headline the bold copy in the top left corner.
 * @param screen which app screen is rendered inside the panel.
 * @param layout phone (portrait) or wide (landscape) frame.
 * @param song key of the demo song in [SampleData], null for screens that do not need one.
 * @param cardTheme optional `CardTheme` name for the share screen.
 * @param cardColor optional override for the extracted album colour of the frame.
 * @param cardContent optional override for the colour drawn on top of [cardColor].
 * @param lyricsBackground optional `LyricsBackground` name for the lyrics screen.
 * @param background frame background, `#rrggbb`.
 * @param headlineColor colour of the headline, `#rrggbb`.
 */
@Serializable
data class FrameConfig(
    val file: String,
    val headline: String,
    val screen: ScreenKind,
    val layout: FrameLayout,
    val song: String? = null,
    val cardTheme: String? = null,
    val cardColor: String? = null,
    val cardContent: String? = null,
    val lyricsBackground: String? = null,
    val background: String,
    val headlineColor: String,
)

/** Parses `#rgb`, `#rrggbb` and `#aarrggbb` colours. */
fun String.toColour(): Color {
    val hex = removePrefix("#")
    val argb =
        when (hex.length) {
            6 -> 0xFF000000L or hex.toLong(16)
            8 -> hex.toLong(16)
            else -> error("Unsupported colour '$this', expected #rrggbb or #aarrggbb")
        }
    return Color(argb.toInt())
}

private val framesJson = Json { ignoreUnknownKeys = true }

/** Parses the frame list, keeping the order of the JSON array. */
fun parseFrames(json: String): List<FrameConfig> = framesJson.decodeFromString(json)

/** `1.png` -> `1`, used by the `--only` flag. */
fun FrameConfig.number(): Int = file.removeSuffix(".png").toIntOrNull() ?: -1
