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

import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

/**
 * Album art for the demo songs, downloaded once and cached in the module's build directory.
 *
 * The screenshots commit artwork that comes from a third party CDN, so the download is kept out of
 * the render itself: [resolve] returns a local `file:` URI that Coil can decode synchronously, and
 * any failure only logs a warning. A frame then falls back to the `library_music` placeholder that
 * the app already shows for a missing cover, so a render never fails because of the network.
 *
 * @param directory cache directory, normally `tools/screenshots/build/screenshot-artwork`.
 * @param offline never touch the network, use whatever is already cached.
 * @param refresh download again even when a cached copy exists.
 */
class ArtworkCache(
    private val directory: File,
    private val offline: Boolean = false,
    private val refresh: Boolean = false,
) {

    init {
        directory.mkdirs()
    }

    /** Returns a `file:` URI for [url], or null when no artwork is available. */
    fun resolve(url: String?): String? {
        if (url.isNullOrBlank()) return null

        val cached = File(directory, sha256(url) + extensionOf(url))
        if (cached.isFile && cached.length() > 0L && !refresh)
            return cached.toPath().toUri().toString()

        if (offline) {
            warn("offline, no cached artwork for $url")
            return null
        }

        return try {
            download(url, cached)
            cached.toPath().toUri().toString()
        } catch (e: Exception) {
            warn("could not fetch artwork $url (${e.message})")
            null
        }
    }

    private fun download(url: String, target: File) {
        val connection =
            (URI.create(url).toURL().openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MILLIS
                readTimeout = READ_TIMEOUT_MILLIS
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", USER_AGENT)
            }

        try {
            val status = connection.responseCode
            check(status in 200..299) { "HTTP $status" }
            val bytes = connection.inputStream.use { it.readBytes() }
            check(bytes.isImage()) { "response is not a JPEG or PNG" }

            val temp = File(target.parentFile, "${target.name}.tmp")
            try {
                temp.writeBytes(bytes)
                Files.move(
                    temp.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE,
                )
            } finally {
                temp.delete()
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun ByteArray.isImage(): Boolean =
        size > 12 &&
            ((this[0] == 0xFF.toByte() && this[1] == 0xD8.toByte()) ||
                (this[0] == 0x89.toByte() && this[1] == 0x50.toByte()))

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") {
            "%02x".format(it)
        }

    private fun extensionOf(url: String): String {
        val name = url.substringAfterLast('/').substringBefore('?').lowercase()
        return when {
            name.endsWith(".png") -> ".png"
            name.endsWith(".jpg") || name.endsWith(".jpeg") -> ".jpg"
            else -> ".img"
        }
    }

    private fun warn(message: String) {
        println("  ! $message")
    }
}

private const val USER_AGENT = "RushScreenshots/1.0 (+https://github.com/shub39/Rush)"
private const val CONNECT_TIMEOUT_MILLIS = 20_000
private const val READ_TIMEOUT_MILLIS = 40_000
