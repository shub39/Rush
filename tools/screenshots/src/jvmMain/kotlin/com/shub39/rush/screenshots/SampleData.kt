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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.window.core.layout.WindowSizeClass
import com.shub39.rush.shared.core.dataclasses.ExtractedColors
import com.shub39.rush.shared.core.dataclasses.LyricsPrefs
import com.shub39.rush.shared.core.dataclasses.Song
import com.shub39.rush.shared.core.dataclasses.SongDetails
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.core.enums.AlbumArtShape
import com.shub39.rush.shared.core.enums.CardColors
import com.shub39.rush.shared.core.enums.CardTheme
import com.shub39.rush.shared.core.enums.CornerRadius
import com.shub39.rush.shared.core.enums.LyricsAlignment
import com.shub39.rush.shared.core.enums.LyricsBackground
import com.shub39.rush.shared.core.enums.Sources
import com.shub39.rush.shared.ui.LocalInSplitPane
import com.shub39.rush.shared.ui.LocalWindowSizeClass
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState
import com.shub39.rush.shared.ui.lyrics.PlaybackInfo
import com.shub39.rush.shared.ui.lyrics.parseLyrics
import com.shub39.rush.shared.ui.lyrics.section.LyricsCustomisationsPageContent
import com.shub39.rush.shared.ui.lyrics.section.LyricsPageContent
import com.shub39.rush.shared.ui.lyrics.toSongUi
import com.shub39.rush.shared.ui.saved.SavedPage
import com.shub39.rush.shared.ui.saved.SavedPageState
import com.shub39.rush.shared.ui.session.SessionState
import com.shub39.rush.shared.ui.share.SharePageContent
import com.shub39.rush.shared.ui.share.SharePageState
import com.shub39.rush.shared.ui.share.component.SharePageEdit

/**
 * A demo song with everything the marketing frames need.
 *
 * The fixtures are real songs taken from the app's library and stored in `sample_songs.json`, see
 * [SampleSongResource]. [remoteArtUrl] is turned into a local `file:` URI by [ArtworkCache] before
 * rendering, so a render never depends on the network being up. [cardColor] is the album colour
 * that the app would normally extract from the artwork; it is stored in the resource so that a
 * re-render never changes the tint of a frame.
 */
data class SampleSong(
    val key: String,
    val title: String,
    val artists: String,
    val album: String,
    val remoteArtUrl: String?,
    val cardColor: Int,
    /** Plain lyrics with blank lines between the stanzas, exactly as [Song.lyrics] stores them. */
    val lyrics: String,
    /** Time coded lyrics in LRC format, null when the song has none. */
    val syncedLyrics: String? = null,
    val artUrl: String? = remoteArtUrl,
) {

    /** First line of the song, the one the share cards quote. */
    val firstLine: String
        get() = lyrics.lineSequence().firstOrNull { it.isNotBlank() } ?: title

    /** The [Song] row behind this fixture, so frames go through the same mappers as the app. */
    fun toSong(id: Long = key.hashCode().toLong(), dateAdded: Long = 0L): Song =
        Song(
            id = id,
            title = title,
            artists = artists,
            lyrics = lyrics,
            album = album,
            sourceUrl = "",
            artUrl = artUrl,
            geniusLyrics = null,
            syncedLyrics = syncedLyrics,
            ttmlLyrics = null,
            dateAdded = dateAdded,
        )
}

/** Fixtures from `sample_songs.json`: no Koin, no view models, no playback session. */
object SampleData {

    private val file: SampleSongsFile by lazy {
        parseSampleSongs(readResource(SAMPLE_SONGS_RESOURCE))
    }

    val songs: Map<String, SampleSong> by lazy {
        file.songs.associate { it.key to it.toSampleSong() }
    }

    /** Order of the songs on the saved page demo. */
    private val savedOrder: List<String> by lazy { file.savedOrder.ifEmpty { songs.keys.toList() } }

    fun song(key: String): SampleSong =
        songs[key] ?: error("Unknown demo song '$key', see sample_songs.json")

    fun songUi(song: SampleSong): SongUi = song.toSong().toSongUi()

    /** Album colours are literal (never extracted) so that a render is stable. */
    fun extractedColors(frame: FrameConfig, song: SampleSong?): ExtractedColors {
        val card = frame.cardColor?.toColour()?.toArgb() ?: song?.cardColor
        val content = frame.cardContent?.toColour()?.toArgb() ?: WHITE
        val background = card ?: DEFAULT_CARD
        return ExtractedColors(
            cardBackgroundDominant = background,
            cardContentDominant = content,
            cardBackgroundMuted = background,
            cardContentMuted = content,
        )
    }

    fun lyricsPageState(
        frame: FrameConfig,
        song: SampleSong,
        selectedLines: Set<Int> = emptySet(),
        synced: Boolean = false,
    ): LyricsPageState {
        val ui = songUi(song)
        return LyricsPageState(
            session =
                SessionState(
                    song = ui,
                    source = Sources.LRCLIB,
                    sync = synced,
                    syncedAvailable = song.syncedLyrics != null,
                    selectedLines =
                        selectedLines
                            .sorted()
                            .filter { it in ui.lyrics.indices }
                            .associateWith { ui.lyrics[it].value },
                    extractedColors = extractedColors(frame, song),
                ),
            lyricsState = LyricsState.Loaded(ui),
            prefs =
                LyricsPrefs(
                    cardColors = CardColors.VIBRANT,
                    lyricsBackground = frame.lyricsBackground.toLyricsBackground(),
                    alignment = LyricsAlignment.START,
                    blurSyncedLyrics = true,
                    // The store screenshots are taken with a slightly larger lyrics size.
                    fontSize = LYRICS_FONT_SIZE,
                    lineHeight = LYRICS_LINE_HEIGHT,
                ),
        )
    }

    fun sharePageState(frame: FrameConfig, song: SampleSong): SharePageState =
        SharePageState(
            songDetails =
                SongDetails(
                    title = song.title,
                    artist = song.artists,
                    album = song.album,
                    artUrl = song.artUrl.orEmpty(),
                ),
            selectedLines = mapOf(0 to song.firstLine),
            extractedColors = extractedColors(frame, song),
            cardColors = CardColors.VIBRANT,
            cardTheme = frame.cardTheme.toCardTheme(),
            cardRoundness = CornerRadius.ROUNDED,
            albumArtShape = AlbumArtShape.COOKIE_12,
        )

    fun savedPageState(): SavedPageState {
        val songs =
            savedOrder.mapIndexed { index, key ->
                // The saved page lists the songs by the time they were added, newest first.
                song(key)
                    .toSong(id = index.toLong(), dateAdded = (savedOrder.size - index).toLong())
            }
        return SavedPageState(
            songsByTime = songs,
            songsAsc = songs.sortedBy { it.title.lowercase() },
            songsDesc = songs.sortedByDescending { it.title.lowercase() },
        )
    }

    private const val WHITE: Int = 0xFFFFFFFF.toInt()
    private const val DEFAULT_CARD: Int = 0x282828
    private const val LYRICS_FONT_SIZE: Float = 40f
    private const val LYRICS_LINE_HEIGHT: Float = 45f
}

private fun String?.toLyricsBackground(): LyricsBackground =
    LyricsBackground.entries.firstOrNull { it.name.equals(this, ignoreCase = true) }
        ?: LyricsBackground.SOLID_COLOR

private fun String?.toCardTheme(): CardTheme =
    CardTheme.entries.firstOrNull { it.name.equals(this, ignoreCase = true) } ?: CardTheme.SPOTIFY

/** Provides the [WindowSizeClass] a pane of this size would get in the real app. */
@Composable
private fun PaneSizeClass(width: Int, height: Int, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalWindowSizeClass provides WindowSizeClass(minWidthDp = width, minHeightDp = height),
        content = content,
    )
}

/**
 * Position the synced frame is paused at.
 *
 * The fixtures keep the real timings of the song, so the position is taken from the lyrics rather
 * than being a constant: [SYNC_LINE] lines in, which is where the frame reads best.
 */
private fun SampleSong?.syncPositionMs(): Long =
    this?.syncedLyrics?.let(::parseLyrics)?.getOrNull(SYNC_LINE)?.time ?: DEFAULT_SYNC_POSITION_MS

/** Renders the app screen of [frame] inside the marketing frame panel. */
@Composable
fun FrameScreen(frame: FrameConfig, song: SampleSong?) {
    // A playing session: the synced lyrics only follow the playback position when the speed is not
    // zero, so a paused frame would leave the highlighted line wherever the list happens to start.
    val playback = PlaybackInfo(position = song.syncPositionMs(), speed = 1f)

    when (frame.screen) {
        ScreenKind.LYRICS_PLAIN ->
            LyricsScreen(frame, song, selected = emptySet(), synced = false, playback = playback)

        ScreenKind.LYRICS_SELECTED ->
            LyricsScreen(
                frame,
                song,
                selected = setOf(1, 2, 3),
                synced = false,
                playback = playback,
            )

        ScreenKind.LYRICS_SYNCED ->
            LyricsScreen(frame, song, selected = emptySet(), synced = true, playback = playback)

        ScreenKind.SHARE -> ShareScreen(frame = frame, song = song, editing = false)

        ScreenKind.SHARE_EDIT ->
            Row(modifier = Modifier.fillMaxSize()) {
                // Mirrors EditScreenScene: a 60/40 split where each pane adapts to its own width.
                Box(modifier = Modifier.weight(0.6f).fillMaxHeight()) {
                    PaneSizeClass(width = 700, height = 620) {
                        ShareScreen(frame = frame, song = song, editing = true)
                    }
                }
                Box(modifier = Modifier.weight(0.4f).fillMaxHeight()) {
                    PaneSizeClass(width = 480, height = 620) {
                        song?.let {
                            SharePageEdit(
                                isProUser = true,
                                onNavigateToPaywall = {},
                                state = SampleData.sharePageState(frame, it),
                                onAction = {},
                            )
                        }
                    }
                }
            }

        ScreenKind.CUSTOMISATION ->
            if (frame.layout == FrameLayout.WIDE) {
                // Two pane: the lyrics on the left, the customisation settings on the right.
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(CUSTOMISATION_SPLIT).fillMaxHeight()) {
                        PaneSizeClass(width = 600, height = 620) {
                            LyricsScreen(frame, song, emptySet(), false, playback)
                        }
                    }
                    Box(modifier = Modifier.weight(1f - CUSTOMISATION_SPLIT).fillMaxHeight()) {
                        CompositionLocalProvider(LocalInSplitPane provides true) {
                            PaneSizeClass(width = 480, height = 620) {
                                CustomisationScreen(frame, song)
                            }
                        }
                    }
                }
            } else {
                CustomisationScreen(frame, song)
            }

        ScreenKind.SAVED ->
            SavedPage(
                state = SampleData.savedPageState(),
                notificationAccess = true,
                onAction = {},
                onNavigateToLyrics = {},
                onNavigateToSettings = {},
                onOpenSearchSheet = {},
                isSettingsOpen = false,
            )
    }
}

@Composable
private fun LyricsScreen(
    frame: FrameConfig,
    song: SampleSong?,
    selected: Set<Int>,
    synced: Boolean,
    playback: PlaybackInfo,
) {
    val sample = song ?: return
    LyricsPageContent(
        state = SampleData.lyricsPageState(frame, sample, selected, synced),
        onNavigateToCustomisations = {},
        onShare = {},
        action = {},
        playbackInfo = remember(playback) { mutableStateOf(playback) },
        waveData = remember { mutableStateOf<List<Byte>?>(null) },
        notificationAccess = true,
        isCustomisationsOpened = false,
        onOpenSearchSheet = {},
    )
}

@Composable
private fun ShareScreen(frame: FrameConfig, song: SampleSong?, editing: Boolean) {
    val sample = song ?: return
    SharePageContent(
        state = SampleData.sharePageState(frame, sample),
        onDismiss = {},
        cardGraphicsLayer = rememberGraphicsLayer(),
        fullScreenGraphicsLayer = rememberGraphicsLayer(),
        selectedImage = null,
        onAction = {},
        onSaveImage = {},
        onLaunchImagePicker = {},
        onShareImage = {},
        onOpenEdit = {},
        isEditing = editing,
    )
}

@Composable
private fun CustomisationScreen(frame: FrameConfig, song: SampleSong?) {
    val sample = song ?: return
    LyricsCustomisationsPageContent(
        isProUser = true,
        onOpenPaywall = {},
        onNavigateBack = {},
        state = SampleData.lyricsPageState(frame, sample),
        onAction = {},
        notificationAccess = true,
        microphonePermission = false,
        requestMicrophonePermission = {},
        waveData = null,
    )
}

private const val SYNC_LINE = 2
private const val DEFAULT_SYNC_POSITION_MS = 26_000L
private const val CUSTOMISATION_SPLIT = 0.62f
