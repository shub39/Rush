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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.window.core.layout.WindowSizeClass
import com.shub39.rush.shared.core.dataclasses.ExtractedColors
import com.shub39.rush.shared.core.dataclasses.Lyric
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
import com.shub39.rush.shared.ui.lyrics.section.LyricsCustomisationsPageContent
import com.shub39.rush.shared.ui.lyrics.section.LyricsPageContent
import com.shub39.rush.shared.ui.saved.SavedPage
import com.shub39.rush.shared.ui.saved.SavedPageState
import com.shub39.rush.shared.ui.session.SessionState
import com.shub39.rush.shared.ui.share.SharePageContent
import com.shub39.rush.shared.ui.share.SharePageState
import com.shub39.rush.shared.ui.share.component.SharePageEdit

/**
 * A demo song with everything the marketing frames need.
 *
 * [remoteArtUrl] is turned into a local `file:` URI by [ArtworkCache] before rendering, so a render
 * never depends on the network being up. [cardColor] is the album colour that the app would
 * normally extract from the artwork; it is hard coded so that a re-render never changes the tint of
 * a frame.
 */
data class SampleSong(
    val key: String,
    val title: String,
    val artists: String,
    val album: String,
    val remoteArtUrl: String?,
    val cardColor: Int,
    val lyrics: List<String>,
    val syncedLyrics: List<Lyric> = emptyList(),
    val artUrl: String? = remoteArtUrl,
)

/** Hand written fixtures: no Koin, no view models, no playback session. */
object SampleData {

    private const val WEEKND_AFTER_HOURS =
        "https://is1-ssl.mzstatic.com/image/thumb/Music125/v4/2b/b9/fe/" +
            "2bb9fef5-d7f3-8345-25a9-db0e79fde4e4/20UMGIM11048.rgb.jpg/600x600bb.jpg"

    private const val DEFTONES_SATURDAY_NIGHT_WRIST =
        "https://is1-ssl.mzstatic.com/image/thumb/Music/14/fb/a8/mzi.fyjrjjzn.jpg/600x600bb.jpg"

    // STARFUCKER is not on the iTunes catalogue; a Slayyyter single stands in for it.
    private const val SLAY_YYTER_ART =
        "https://is1-ssl.mzstatic.com/image/thumb/Music221/v4/b5/44/54/" +
            "b54454c3-e33a-40aa-de26-f85a98f432da/196873408217.jpg/600x600bb.jpg"

    private const val BLADEE_SPIDERR =
        "https://is1-ssl.mzstatic.com/image/thumb/Music112/v4/9d/3a/7b/" +
            "9d3a7b6d-d3b1-cb4f-75b4-34c99d9aa3a4/8720766426693.png/600x600bb.jpg"

    private const val OWUSU_SMILING_WITH_NO_TEETH =
        "https://is1-ssl.mzstatic.com/image/thumb/Music126/v4/22/c2/c5/" +
            "22c2c540-f361-fc78-7fcd-d9da6bedd3a5/197190802900.jpg/600x600bb.jpg"

    private const val WIZARD_DOPETHRONE =
        "https://is1-ssl.mzstatic.com/image/thumb/Music115/v4/fe/4b/76/" +
            "fe4b76d0-7545-d93b-8ffc-5c2dc0702298/889176384448.jpg/600x600bb.jpg"

    private const val ACID_BATH_KITE_STRING =
        "https://is1-ssl.mzstatic.com/image/thumb/Music124/v4/45/5e/33/" +
            "455e3399-5760-30ad-fabb-eeb3851a2dfd/888880845054.jpg/600x600bb.jpg"

    private const val PORTRAYAL_OF_GUILT_ART =
        "https://is1-ssl.mzstatic.com/image/thumb/Music123/v4/7f/4c/64/" +
            "7f4c6490-3370-057b-ab78-e2c96392b218/37619.jpg/600x600bb.jpg"

    val songs: Map<String, SampleSong> =
        listOf(
                SampleSong(
                    key = "snowchild",
                    title = "Snowchild",
                    artists = "The Weeknd",
                    album = "After Hours",
                    remoteArtUrl = WEEKND_AFTER_HOURS,
                    cardColor = 0x601018,
                    lyrics =
                        listOf(
                            "I used to pray when I was 16",
                            "If I didn't make it, then I'd probably make my wrist bleed",
                            "Not to mislead, turn my nightmares into big dreams",
                            "Whole squad mobbing even though we only six deep",
                            "I was never blessed with any patience",
                            "Goin' on tour is my vacation",
                            "Every month, another accusation",
                            "Only thing I'm phobic of is failing",
                        ),
                ),
                SampleSong(
                    key = "killswitch",
                    title = "Killswitch",
                    artists = "Bladee",
                    album = "Spiderr",
                    remoteArtUrl = BLADEE_SPIDERR,
                    cardColor = 0x356DCC,
                    lyrics =
                        listOf(
                            "Then get round to finish it",
                            "Dyslexic, illiterate",
                            "Stop acting belligerent",
                            "I'm literally innocent, consider it",
                            "I accept my hand, let me be sick",
                            "If that's what it takes, it might help with the thesis",
                            "Trust is a burden, keep my distance",
                        ),
                ),
                SampleSong(
                    key = "kimdracula",
                    title = "Kimdracula",
                    artists = "Deftones",
                    album = "Saturday Night Wrist",
                    remoteArtUrl = DEFTONES_SATURDAY_NIGHT_WRIST,
                    cardColor = 0x102018,
                    lyrics =
                        listOf(
                            "I, I really wish",
                            "These snakes were your arms",
                            "I, I really wish",
                            "You could make up your mind",
                            "No, no secret, no, no secret",
                            "Don't blink tonight",
                            "The earth will see our eyes",
                        ),
                    syncedLyrics =
                        listOf(
                            Lyric(0, "I, I really wish"),
                            Lyric(6_000, "These snakes were your arms"),
                            Lyric(12_000, "I, I really wish"),
                            Lyric(18_000, "Don't blink tonight"),
                            Lyric(24_000, "The earth will see our eyes"),
                            Lyric(30_000, "Don't blink tonight"),
                            Lyric(36_000, "You could make up your mind"),
                            Lyric(42_000, "Way, way"),
                        ),
                ),
                SampleSong(
                    key = "beatUpChanel",
                    title = "BEAT UP CHANEL$",
                    artists = "Slayyyter",
                    album = "STARFUCKER",
                    remoteArtUrl = SLAY_YYTER_ART,
                    cardColor = 0xA81809,
                    lyrics =
                        listOf(
                            "i wanna dye my hair every pretty shade of pastel",
                            "beat up chanel, i could be your new bitch",
                            "you said you loved me, but you're full of shit",
                        ),
                ),
                SampleSong(
                    key = "otherBlackDog",
                    title = "The Other Black Dog",
                    artists = "Genesis Owusu",
                    album = "Smiling With No Teeth",
                    remoteArtUrl = OWUSU_SMILING_WITH_NO_TEETH,
                    cardColor = 0xE0031D,
                    lyrics =
                        listOf(
                            "A tale of black dogs with golden leashes,",
                            "Dead in a ditch, so the story goes",
                            "I've been running with the wrong crowd again",
                        ),
                ),
                SampleSong(
                    key = "crank",
                    title = "CRANK",
                    artists = "Slayyyter",
                    album = "STARFUCKER",
                    remoteArtUrl = SLAY_YYTER_ART,
                    cardColor = 0xA81809,
                    lyrics = listOf("Crank, crank, crank"),
                ),
                SampleSong(
                    key = "untitled",
                    title = "Untitled",
                    artists = "Portrayal of Guilt",
                    album = "Portrayal of Guilt",
                    remoteArtUrl = PORTRAYAL_OF_GUILT_ART,
                    cardColor = 0x2B2B2B,
                    lyrics = listOf("Untitled"),
                ),
                SampleSong(
                    key = "funeralopolis",
                    title = "Funeralopolis",
                    artists = "Electric Wizard",
                    album = "Dopethrone",
                    remoteArtUrl = WIZARD_DOPETHRONE,
                    cardColor = 0x3A2A12,
                    lyrics = listOf("Funeralopolis"),
                ),
                SampleSong(
                    key = "screamOfTheButterfly",
                    title = "Scream of the Butterfly",
                    artists = "Acid Bath",
                    album = "When the Kite String Pops",
                    remoteArtUrl = ACID_BATH_KITE_STRING,
                    cardColor = 0x2A2A2E,
                    lyrics = listOf("Scream of the Butterfly"),
                ),
            )
            .associateBy { it.key }

    /** Order of the songs on the saved page demo. */
    private val savedOrder =
        listOf(
            "beatUpChanel",
            "crank",
            "untitled",
            "funeralopolis",
            "killswitch",
            "screamOfTheButterfly",
            "snowchild",
            "kimdracula",
            "otherBlackDog",
        )

    fun song(key: String): SampleSong = songs[key] ?: error("Unknown demo song '$key'")

    fun songUi(song: SampleSong): SongUi =
        SongUi(
            id = song.key.hashCode().toLong(),
            title = song.title,
            artists = song.artists,
            album = song.album,
            sourceUrl = "",
            artUrl = song.artUrl,
            lyrics = song.lyrics.toLyricEntries(),
            syncedLyrics = song.syncedLyrics.takeIf { it.isNotEmpty() },
            geniusLyrics = null,
            ttmlLyrics = null,
        )

    /** Album colours are literal (never extracted) so that a render is stable. */
    fun extractedColors(frame: FrameConfig, song: SampleSong?): ExtractedColors {
        val card = frame.cardColor?.let { it.toColour().toArgb() } ?: song?.cardColor
        val content = frame.cardContent?.let { it.toColour().toArgb() } ?: WHITE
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
                    syncedAvailable = song.syncedLyrics.isNotEmpty(),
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
            selectedLines = mapOf(0 to song.lyrics.first()),
            extractedColors = extractedColors(frame, song),
            cardColors = CardColors.VIBRANT,
            cardTheme = frame.cardTheme.toCardTheme(),
            cardRoundness = CornerRadius.ROUNDED,
            albumArtShape = AlbumArtShape.COOKIE_12,
        )

    fun savedPageState(): SavedPageState {
        val songs =
            savedOrder.mapIndexed { index, key ->
                val song = song(key)
                Song(
                    id = index.toLong(),
                    title = song.title,
                    artists = song.artists,
                    lyrics = song.lyrics.joinToString("\n"),
                    album = song.album,
                    sourceUrl = "",
                    artUrl = song.artUrl,
                    geniusLyrics = null,
                    syncedLyrics = null,
                    ttmlLyrics = null,
                    dateAdded = index.toLong(),
                )
            }
        return SavedPageState(
            songsByTime = songs,
            songsAsc = songs.sortedBy { it.title.lowercase() },
            songsDesc = songs.sortedByDescending { it.title.lowercase() },
        )
    }

    private val WHITE: Int = 0xFFFFFFFF.toInt()
    private const val DEFAULT_CARD: Int = 0x282828
    private const val LYRICS_FONT_SIZE: Float = 35f
    private const val LYRICS_LINE_HEIGHT: Float = 39f
}

private fun List<String>.toLyricEntries(): List<Map.Entry<Int, String>> =
    withIndex().associate { (index, line) -> index to line }.entries.toList()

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

/** Renders the app screen of [frame] inside the marketing frame panel. */
@Composable
fun FrameScreen(frame: FrameConfig, song: SampleSong?) {
    val playback = PlaybackInfo(position = SYNC_POSITION_MS, speed = 0f)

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
        playbackInfo = playback,
        waveData = null,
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

private const val SYNC_POSITION_MS = 26_000L
private const val CUSTOMISATION_SPLIT = 0.62f
