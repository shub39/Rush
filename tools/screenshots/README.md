# Store screenshots

Renders the Play Store / README screenshots in
`fastlane/metadata/android/en-US/images/phoneScreenshots/` straight from the real Compose UI,
headlessly on the JVM. No emulator, no device, no manual retouching.

```bash
./gradlew :tools:screenshots:run
```

The command rewrites `1.png` … `11.png` in place. **The PNGs are generated — never edit them by
hand.** Change the frame (`frames.json`), the demo data (`SampleData.kt`) or the chrome
(`MarketingFrame.kt`) and re-render instead.

## How it works

Each screenshot is a marketing frame: a palette-tinted background, a bold headline and a rounded
panel holding a real app screen (`LyricsPageContent`, `SharePageContent`,
`LyricsCustomisationsPageContent`, `SavedPage`). The screens are stateless composables, so they are
driven from the hand written fixtures in `SampleData.kt` — no Koin graph, no view models, no
playback session.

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
| `song`                         | no       | Key of a demo song in `SampleData.songs`. Omit for song-less screens.                                |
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

## Album art

Covers are downloaded on first render from the URLs in `SampleData.kt` and cached under
`build/screenshot-artwork/`. A render never fails because of artwork: if a download fails (or you
pass `--offline` with a cold cache) the cover falls back to the app's `library_music` placeholder.
Extracted colours are hard coded per song, so the tint of a frame never depends on the downloaded
bitmap.

## Not automated in CI

There is deliberately no workflow for this. Rendering needs the Compose Desktop toolchain and
network access for artwork, and the output is reviewed before it ships, so the task is run
locally and the PNGs are committed by hand.
