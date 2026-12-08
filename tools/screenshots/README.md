# Store screenshots

Renders the Play Store / README screenshots in
`fastlane/metadata/android/en-US/images/phoneScreenshots/` straight from the real Compose UI,
headlessly on the JVM. No emulator, no device, no manual retouching.

```bash
./gradlew :tools:screenshots:run
```

The command rewrites `1.png` … `11.png` in place. **The PNGs are generated — never edit them by
hand.** Change the frame (`frames.json`), the demo songs (`sample_songs.json`) or the chrome
(`MarketingFrame.kt`) and re-render instead.

## How it works

Each screenshot is a marketing frame: a palette-tinted background, a bold headline and a rounded
panel holding a real app screen (`LyricsPageContent`, `SharePageContent`,
`LyricsCustomisationsPageContent`, `SavedPage`). The screens are stateless composables, so they are
driven from the fixtures in `sample_songs.json` — no Koin graph, no view models, no playback
session.

Rendering uses `androidx.compose.ui.ImageComposeScene` from Compose Desktop (`:shared:ui` already
compiles for the JVM). Phone frames are 1620x2880, wide frames are 3840x2160.

## `frames.json`

Every frame is data. `src/jvmMain/resources/frames.json` is ordered: first entry becomes `1.png`.

| Field                          | Required | Meaning                                                                                              |
|:-------------------------------|:---------|:-----------------------------------------------------------------------------------------------------|
| `file`                         | yes      | Output file name inside the output directory.                                                        |
| `headline`                     | yes      | Bold copy in the top-left corner.                                                                    |
| `screen`                       | yes      | `LYRICS_PLAIN`, `LYRICS_SELECTED`, `LYRICS_SYNCED`, `SHARE`, `SHARE_EDIT`, `CUSTOMISATION`, `SAVED`. |
| `layout`                       | yes      | `PHONE` (portrait, 1620x2880) or `WIDE` (landscape, 3840x2160).                                      |
| `song`                         | no       | Key of a demo song in `sample_songs.json`. Omit for song-less screens.                                |
| `cardTheme`                    | no       | `CardTheme` name for the share screen, e.g. `MESSY`, `BRAT`, `SPOTIFY`.                              |
| `cardColor` / `cardContent`    | no       | `#rrggbb` override for the extracted album colours.                                                  |
| `lyricsBackground`             | no       | `LyricsBackground` name for the lyrics screen.                                                       |
| `background` / `headlineColor` | yes      | Frame colours, `#rrggbb`.                                                                            |

Adding a frame is: append an entry, re-render, commit the PNG. Adding a *new* screen is: add a
`ScreenKind` value and a branch in `FrameScreen`, then reference it from JSON.

## Flags

```bash
./gradlew :tools:screenshots:run --args="--only 4,10"        # subset, for iteration
./gradlew :tools:screenshots:run --args="--out /tmp/frames"  # different output directory
./gradlew :tools:screenshots:run --args="--config my.json"   # alternative frame list
./gradlew :tools:screenshots:run --args="--offline"          # never touch the network
./gradlew :tools:screenshots:run --args="--refresh-art"      # re-download album art
```

## `sample_songs.json`

The fixtures are real songs from the app's own library export, so a frame shows lyrics, artists,
album and cover exactly as the app would. `SampleData` loads the file from the classpath and maps
each entry onto a `Song`, then through the app's own `toSongUi()` — the plain and synced lyrics go
through the same `breakLyrics()`/`parseLyrics()` as a fetched song.

| Field          | Required | Meaning                                                                   |
|:---------------|:---------|:--------------------------------------------------------------------------|
| `key`          | yes      | Identifier referenced by `frames.json`.                                   |
| `title`        | yes      | Song title.                                                               |
| `artists`      | yes      | Artist line, as stored in the library.                                    |
| `album`        | yes      | Album name, shown on the share card.                                      |
| `artUrl`       | no       | Cover on the lyrics provider's CDN, downloaded before rendering.          |
| `cardColor`    | yes      | `#rrggbb` colour the app would extract from the cover.                    |
| `lyrics`       | yes      | Plain lyrics, one line per line, blank lines between stanzas.             |
| `syncedLyrics` | no       | LRC lyrics (`[mm:ss.xx] line`). Drives the synced frame's playback point. |
| `savedOrder`   | no       | Keys shown on the saved page, newest first.                               |

`cardColor` is sampled from the cover and stored, so the tint of a frame never depends on a colour
extraction at render time.

## Album art

Covers are downloaded on first render from the `artUrl` of each song in `sample_songs.json` and
cached under `build/screenshot-artwork/`. A render never fails because of artwork: if a download
fails (or you pass `--offline` with a cold cache) the cover falls back to the app's `library_music`
placeholder.

## Not automated in CI

There is deliberately no workflow for this. Rendering needs the Compose Desktop toolchain and
network access for artwork, and the output is reviewed before it ships, so the task is run
locally and the PNGs are committed by hand.
