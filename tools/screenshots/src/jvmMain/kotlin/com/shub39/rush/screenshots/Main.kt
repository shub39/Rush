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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.toArgb
import androidx.window.core.layout.WindowSizeClass
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.shub39.rush.shared.core.dataclasses.Theme
import com.shub39.rush.shared.core.enums.AppTheme
import com.shub39.rush.shared.ui.LocalWindowSizeClass
import com.shub39.rush.shared.ui.theme.RushTheme
import java.io.File
import kotlinx.coroutines.runBlocking

/**
 * Entry point of `./gradlew :tools:screenshots:run`.
 *
 * Parses the flags, resolves the album art, warms Coil and renders every frame listed in
 * `frames.json` into the fastlane screenshot directory.
 */
fun main(args: Array<String>) {
    System.setProperty("java.awt.headless", "true")

    val options = RenderOptions.parse(args)
    val repoRoot = findRepoRoot()
    val allFrames = parseFrames(options.config?.readText() ?: readResource(FRAMES_RESOURCE))

    val frames = allFrames.filter { options.only.isEmpty() || it.number() in options.only }
    require(frames.isNotEmpty()) { "No frame matched ${options.only}" }

    val outputDirectory = options.output ?: File(repoRoot, DEFAULT_OUTPUT_DIR)
    outputDirectory.mkdirs()

    val startedAt = System.currentTimeMillis()

    println("Resolving artwork for ${frames.mapNotNull { it.song }.distinct().size} song(s)")
    val artwork =
        ArtworkCache(
                directory = File(repoRoot, ARTWORK_CACHE_DIR),
                offline = options.offline,
                refresh = options.refreshArtwork,
            )
            .let { cache ->
                frames
                    .mapNotNull { it.song }
                    .distinct()
                    .associateWith { key -> cache.resolve(SampleData.song(key).remoteArtUrl) }
            }

    warmCoil(artwork.values.filterNotNull())

    frames.forEach { frame ->
        val target = File(outputDirectory, frame.file)
        val artUrl = frame.song?.let(artwork::get)
        val frameStartedAt = System.currentTimeMillis()

        renderFrame(metrics = FrameMetrics.of(frame.layout), target = target) {
            FrameComposition(frame = frame, artUrl = artUrl)
        }

        println(
            "  ${frame.file}  ${frame.layout.name.lowercase()} ${frame.headline}  " +
                "(${System.currentTimeMillis() - frameStartedAt} ms)"
        )
    }

    println(
        "Rendered ${frames.size} frame(s) into ${outputDirectory.relativeTo(repoRoot)} " +
            "in ${System.currentTimeMillis() - startedAt} ms"
    )
}

/** The theme and window size class a frame's screen is rendered with. */
@Composable
private fun FrameComposition(frame: FrameConfig, artUrl: String?) {
    val song = frame.song?.let { SampleData.song(it) }?.copy(artUrl = artUrl)

    // The seed color drives every Material surface inside the panel; the background of the frame
    // is the same hue, which is how the current screenshots were made.
    RushTheme(
        theme = Theme(seedColor = frame.background.toColour().toArgb(), appTheme = AppTheme.DARK)
    ) {
        CompositionLocalProvider(LocalWindowSizeClass provides frame.layout.sizeClass()) {
            MarketingFrame(
                metrics = FrameMetrics.of(frame.layout),
                background = frame.background.toColour(),
                headlineColor = frame.headlineColor.toColour(),
                headline = frame.headline,
            ) {
                FrameScreen(frame = frame, song = song)
            }
        }
    }
}

/** Phone frames are laid out like a phone, wide frames like a desktop window. */
private fun FrameLayout.sizeClass(): WindowSizeClass =
    when (this) {
        FrameLayout.PHONE -> WindowSizeClass(minWidthDp = 412, minHeightDp = 915)
        FrameLayout.WIDE -> WindowSizeClass(minWidthDp = 1200, minHeightDp = 620)
    }

/**
 * Puts every cover into Coil's memory cache before the first frame is rendered, so `ArtFromUrl`
 * never shows its shimmer in a screenshot.
 */
private fun warmCoil(artUris: List<String>) {
    if (artUris.isEmpty()) return

    val context = PlatformContext.INSTANCE
    val loader = ImageLoader.Builder(context).build()
    SingletonImageLoader.setSafe { loader }

    runBlocking {
        artUris.forEach { uri ->
            val result = loader.execute(ImageRequest.Builder(context).data(uri).build())
            if (result !is SuccessResult) println("  ! could not cache artwork $uri")
        }
    }
}

private fun readResource(name: String): String =
    checkNotNull(SampleData::class.java.getResourceAsStream(name)) { "Missing resource $name" }
        .bufferedReader()
        .use { it.readText() }

/**
 * The Gradle `run` task starts in the module directory, so the repository root is the closest
 * parent that contains `settings.gradle.kts`.
 */
private fun findRepoRoot(): File {
    var current: File? = File(System.getProperty("user.dir")).absoluteFile
    while (current != null) {
        if (File(current, "settings.gradle.kts").isFile) return current
        current = current.parentFile
    }
    error("Could not find the repository root from ${System.getProperty("user.dir")}")
}

/** Command line flags of the renderer. */
private class RenderOptions(
    val output: File?,
    val config: File?,
    val only: Set<Int>,
    val offline: Boolean,
    val refreshArtwork: Boolean,
) {
    companion object {
        fun parse(args: Array<String>): RenderOptions {
            var output: File? = null
            var config: File? = null
            var only: Set<Int> = emptySet()
            var offline = false
            var refreshArtwork = false

            var index = 0
            while (index < args.size) {
                when (val arg = args[index]) {
                    "--out" -> {
                        index++
                        output =
                            File(requireNotNull(args.getOrNull(index)) { "--out needs a path" })
                    }
                    "--config" -> {
                        index++
                        config =
                            File(requireNotNull(args.getOrNull(index)) { "--config needs a path" })
                    }
                    "--only" -> {
                        index++
                        only =
                            requireNotNull(args.getOrNull(index)) { "--only needs a frame list" }
                                .split(',')
                                .mapNotNull { it.trim().toIntOrNull() }
                                .toSet()
                    }
                    "--offline" -> offline = true
                    "--refresh-art" -> refreshArtwork = true
                    else -> error("Unknown argument '$arg'")
                }
                index++
            }

            return RenderOptions(output, config, only, offline, refreshArtwork)
        }
    }
}

private const val FRAMES_RESOURCE = "/frames.json"
private const val DEFAULT_OUTPUT_DIR = "fastlane/metadata/android/en-US/images/phoneScreenshots"
private const val ARTWORK_CACHE_DIR = "tools/screenshots/build/screenshot-artwork"
