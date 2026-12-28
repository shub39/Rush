# Changelog

## 7.6.0
- Added support for LyricsFile. Word synced lyrics are available again from LRCLIB

## 7.5.8
- Fixed Title sort not working #355

## 7.5.7
- Updated Translations
- Removed Progressive Blur. It will be readded when it is stable to use

## 7.5.6
- Updated translations
- Performance and Stability fixes

## 7.5.5
- Added toggle for Progressive blur on Look And Feel. Disabled by default on A16 and below

## 7.5.4
- Fixed Misc UI issues

## 7.5.3
- Fixed crashes on exporting lyrics

## 7.5.2
- Improved Non-Lyrics UIs with Progressive Blur App Bars (Android 13+)

## 7.5.1
- Updated Translations
- Miscellaneous UI fixes
- Fixed Desktop Builds by @Irgendeinwer
- Improved search sheet UX by @a-mandala

## 7.5.0
- Fixed mismatches between landscape and portrait versions of screens
- Fixed Share Cards appearing minimized
- Improved animations and navigation
- Improved landscape experience
- Updated Translations

## 7.4.0
- Updated Compose Material3 APIs and dependencies
- Replaced alpha animation with AnimatedVisibility for lyrics controls
- Fixed SettingsSlider state sync with external value changes
- Extended fade modifiers and UI refinements

## 7.3.0
- Added Fit to Screen mode for Plain Lyrics @a-mandala
- Improved Hypnotic Lyrics Background with more animated colors
- Updated Translations

## 7.2.1
- Rush Mode now starts automatically on app launch and remembers its last state
- Improved song detection and lyric matching
- Fixed a false "search again" prompt after a successful search
- Fixed the copy error button copying a placeholder instead of the actual error
- Miscellaneous Updates and Fixes

## 7.1.3
- Removed share card limit 
- Miscellaneous Updates and Fixes
- Updated App Icon

## 7.1.0
- Removed unnecessary calls to Genius API
- Removed dead APIs
- Miscellaneous Updates and Fixes
- Updated Translations

## 7.0.7
- Fixed crashes in lower android versions
- Removed Onboarding and Changelog Sheets
- Miscellaneous Updates and Fixes

## 7.0.5
- Updated Translations
- Miscellaneous Updates and Fixes

## 7.0.3
- Fixed Audio dependent Lyrics Backgrounds not applying

## 7.0.2
- Revamped Navigation, Animations Several UI components
- Added better support for expanded screens
- Fixed inconsistent share cards based on device
- Updated Lyrics customization defaults
- Updated Share card customization defaults

## 6.7.1
- Revamped save page toolbar

## 6.6.1
- Updated Translations

## 6.6.0
- Updated Translations
- Improved song detection and fetching
- Miscellaneous UI improvements

## 6.5.3
- Updated Translations
- Fixed lyrics not loading #296
- Fixed crashes on Lyrics correct dialog
- Fixed duplicate results in Lyrics correct dialog

## 6.5.2
- Updated Translations
- Improved Lyrics correct dialog.

## 6.5.1
- Fixed lyrics search issues
- Miscellaneous UI fixes

## 6.5.0
- Updated Translations
- Added new Card Style - Brat
- Improved existing card styles
- Removed underused customization options
- Miscellaneous UI fixes

## 6.4.2
- Updated Translations
- Performance improvements
- Fixed UI hiding issues in Lyrics Page

## 6.4.1
- Updated Translations
- Fixed slow lyrics search faster

## 6.4.0
- Added option to hide controls in Lyrics page after 5 seconds
- Enable it from Lyrics Customizations
- Miscellaneous UI Fixes

## 6.3.3
- Improved usability in Landscape and Desktop screen sizes
- Miscellaneous UI Fixes

## 6.3.2
- Updated Translations
- Fixed crashes while remaking Messy Card

## 6.3.1
- Fixed crashes in Synced Lyrics page

## 6.3.0
- Updated Translations

## 6.2.10
- Improved Romanization accuracy. Thanks to @rbelem
- Updated Translations
- Fixed Search Sheet UI overlapping
- Added angles and more variations to messy card. 
- Added Refresh button to regenerate Messy Card
- Miscellaneous UI fixes

## 6.2.01
- Fixed UI bug in share cards

## 6.2.0
- Fixed Expressive Syllables causing crashes
- Fixed UI inconsistencies

## 6.1.15
- (Android 12+) Fixed Material Theme not respecting System Colors
- Updated Translations
- Fixed Hebrew Translations not applying
- Miscellaneous UI improvements

## 6.1.14
- Updated Translations
- (Android 13+) Added Language Picker in Settings

## 6.1.13
- Fixed local search results not loading Lyrics

## 6.1.11
- Added Fullscreen mode for share cards. Thanks to @BobbyEsp (#242)
- Added ability to scroll while viewing Synced Lyrics. Auto-Scroll will resume in 3 seconds
- Optimised App size
- Fixed miscellaneous UI issues
- Updated Translations

## 6.0.0
- Added lyrics romanizations. Thanks to @rbelem.
- Supported languages: Japanese, Korean, Chinese, Hindi, Punjabi and other Cyrillic Languages
- Enable Romanization from Lyrics Customizations
- Updated Translations

## 5.9.1
- Improved Expressive Syllables, Enable it from Lyrics Customizations 
- Translation Updates
- Redesigned Messy Share Card with Flex Fonts
- Added Animated Previews for Synced Lyrics
- Fixed SearchSheet UX issues with keyboard

## 5.9.0
- [Experimental] Added Expressive Syllable highlighting, Enable it from Lyrics Customizations 
- Translation Updates
- Misc UI Improvements in bottom sheets

## 5.8.2
- Fixed misleading Syllable Synced Lyrics for some tracks
- Removed word by word highlight from line synced lyrics
- Updated Translations

## 5.8.1
- Miscellaneous updates and fixes

## 5.8.0
- Added Expressive motion scheme to animations
- Updated Translations

## 5.7.3
- Improved App Navigation Experience

## 5.7.2
- Fixed Material Theme not Working #230

## 5.7.1
- Fixed auto lyrics fetching issues
- Fixed miscellaneous song sync bugs
- Updated Lyrics Customisation UI
- Updated Share Cards UI

## 5.7.0
- Added support for TTML (Syllable Synced) Lyrics
- Improved Synced Lyrics Animation
- Added in app Changelogs

## 5.6.0
- Fixed LRCLIB api not responding sometimes (hopefully)
- Misc updates and fixes
- Added flex fonts for headlines, displays and sharecards

## 5.5.2
- Fixed synced lyrics not loading
- Moved to jdk 21 (fdroid builds)

## 5.5.1
- Fixed text wrap on larger DPI (#220)
- Added default font option (#212)

## 5.5.0
- Translation updates
- Redid all icons. [reason](https://x.com/riggaroo/status/1971485475866341530)
- Fixed Synced lyrics anchoring to the bottom (#199)
- Added Scale to the current synced lyric
- Added google sans font (#206)
- Added Controls for media (#204)
- Added Action bar in landscape mode (#210)
- All screens are now usable in landscape mode and larger devices.

## 5.4.2
- Trimmed unneeded network calls

## 5.4.0
- Fixed local search results not appearing #201
- Prefill title and artist in correct dialog #198
- Prettified settings and saved page ui 
- fixed misc bugs
- removed about libraries

## 5.3.0
- **Improved autosearch**, a button will be displayed when exact match is not found 
- Added Rush Logo to cards and a toggle for that
- misc bug fixes, updated deps, metadata and fixed deprecations

## 5.2.0
- Optimised share cards
- Optimised Backup ui and fix crashes
- made padding between lines scale with lineheight
- polished onboarding
- Added new Lyrics background - curves
- Made errors copyable

## 5.1.1
- Fixed saved page lagging for huge lists
- Fixed inconsistent ui in onboarding

## 5.1.0
- Added new Audio sensitive lyrics backgrounds Gradient and Wave (#182)
- Added pulsating buttons on audio sensitive backgrounds
- Misc Background Improvements