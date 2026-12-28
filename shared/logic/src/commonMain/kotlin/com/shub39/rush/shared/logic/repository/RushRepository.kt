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
package com.shub39.rush.shared.logic.repository

import com.shub39.rush.logic.IS_PRIVATE_TOKEN_AVAILABLE
import com.shub39.rush.shared.core.Result
import com.shub39.rush.shared.core.RushLogger
import com.shub39.rush.shared.core.SourceError
import com.shub39.rush.shared.core.dataclasses.SearchResult
import com.shub39.rush.shared.core.dataclasses.Song
import com.shub39.rush.shared.core.interfaces.CorrectionSearchResult
import com.shub39.rush.shared.core.interfaces.SongRepository
import com.shub39.rush.shared.core.util.LyricsfileParser
import com.shub39.rush.shared.logic.database.SongDao
import com.shub39.rush.shared.logic.mappers.toSong
import com.shub39.rush.shared.logic.mappers.toSongEntity
import com.shub39.rush.shared.logic.network.GeniusApi
import com.shub39.rush.shared.logic.network.LrcLibApi
import com.shub39.rush.shared.logic.network.dto.lrclib.LrcGetDto
import kotlin.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single

@Single(binds = [SongRepository::class])
class RushRepository(
    private val localDao: SongDao,
    private val geniusApi: GeniusApi,
    private val lrcLibApi: LrcLibApi,
) : SongRepository {
    companion {
        private const val TAG = "RushRepository"
    }

    override suspend fun fetchSong(result: SearchResult): Result<Song, SourceError> {
        try {
            val lrcLibLyrics =
                withContext(Dispatchers.IO) {
                    lrcLibApi.getLrcLyrics(trackName = result.title, artistName = result.artist)
                }
            val geniusLyrics =
                if (IS_PRIVATE_TOKEN_AVAILABLE) {
                    withContext(Dispatchers.IO) {
                        when (val result = geniusApi.getGeniusLyrics(result.id)) {
                            is Result.Success -> result.data
                            is Result.Error -> null
                        }
                    }
                } else null

            return Result.Success<Song, SourceError>(
                    Song(
                        id = result.id,
                        title = result.title,
                        artists = result.artist,
                        lyrics = lrcLibLyrics?.plainLyrics ?: "",
                        album = result.album,
                        sourceUrl = result.url,
                        artUrl = result.artUrl,
                        geniusLyrics = geniusLyrics,
                        syncedLyrics = lrcLibLyrics?.syncedLyrics,
                        ttmlLyrics = null,
                        dateAdded = Clock.System.now().epochSeconds,
                        lyricsFile = lrcLibLyrics?.wordSyncedLyricsFile(),
                    )
                )
                .also { localDao.insertSong(it.data.toSongEntity()) }
        } catch (e: Exception) {
            RushLogger.e(TAG, "Unexpected exception", e)
            return Result.Error(SourceError.Data.UNKNOWN, "Unexpected exception: $e")
        }
    }

    override suspend fun searchGenius(query: String): Result<List<SearchResult>, SourceError> {
        val result = withContext(Dispatchers.IO) { geniusApi.geniusSearch(query) }

        when (result) {
            is Result.Success -> {
                val results = result.data.response.hits.filter { it.type == "song" }
                val searchResults =
                    results
                        .filter { it.type == "song" }
                        .map { hit ->
                            SearchResult(
                                title = hit.result.title,
                                artist = hit.result.artistNames,
                                album = null,
                                artUrl = hit.result.songArtImageURL,
                                url = hit.result.url,
                                id = hit.result.id,
                            )
                        }

                return Result.Success(searchResults)
            }

            is Result.Error -> {
                return Result.Error(error = result.error, message = result.message)
            }
        }
    }

    override suspend fun updateGenius(id: Long): Result<String, SourceError> {
        if (!IS_PRIVATE_TOKEN_AVAILABLE) return Result.Error(SourceError.Network.REQUEST_FAILED)

        val geniusLyrics = withContext(Dispatchers.IO) { geniusApi.getGeniusLyrics(id) }
        return when (geniusLyrics) {
            is Result.Success -> {
                localDao.updateGeniusLyrics(id, geniusLyrics.data)
                Result.Success(geniusLyrics.data)
            }
            is Result.Error -> Result.Error(SourceError.Data.UNKNOWN)
        }
    }

    override suspend fun searchCorrections(
        track: String,
        artist: String,
    ): Result<List<CorrectionSearchResult>, SourceError> {
        val lrcResults = withContext(Dispatchers.IO) { lrcLibApi.searchLrcLyrics(track, artist) }

        var searchResults = listOf<CorrectionSearchResult>()

        when (lrcResults) {
            is Result.Success -> {
                lrcResults.data
                    .filter { it.instrumental == false }
                    .forEach { dto ->
                        val plainLyrics = dto.plainLyrics ?: ""
                        val wordSynced = dto.wordSyncedLyricsFile()

                        val result =
                            when {
                                wordSynced != null ->
                                    CorrectionSearchResult.WordSyncedLyricsSearchResult(
                                        title = track,
                                        artist = artist,
                                        plainLyrics = plainLyrics,
                                        wordSyncedLyrics = wordSynced,
                                    )
                                dto.syncedLyrics != null ->
                                    CorrectionSearchResult.LineSyncedLyricsSearchResult(
                                        title = track,
                                        artist = artist,
                                        plainLyrics = plainLyrics,
                                        lineSyncedLyrics = dto.syncedLyrics,
                                    )
                                else ->
                                    CorrectionSearchResult.PlainLyricsSearchResult(
                                        title = track,
                                        artist = artist,
                                        plainLyrics = plainLyrics,
                                    )
                            }

                        searchResults = searchResults.plus(result)
                    }

                return Result.Success(searchResults.distinct())
            }

            is Result.Error -> {
                return Result.Error(error = lrcResults.error, message = lrcResults.message)
            }
        }
    }

    override suspend fun insertSong(song: Song) {
        localDao.insertSong(song.toSongEntity())
    }

    override suspend fun getSongs(): Flow<List<Song>> {
        return localDao.getAllSongs().map { entities -> entities.map { it.toSong() } }
    }

    override suspend fun getAllSongs(): List<Song> {
        return localDao.getAllSongs().first().map { it.toSong() }
    }

    override suspend fun getSongsPage(limit: Int, offset: Int): List<Song> {
        return localDao.getSongsPage(limit = limit, offset = offset).map { it.toSong() }
    }

    override suspend fun getSong(id: Long): Song {
        return localDao.getSongById(id).toSong()
    }

    override suspend fun getSong(query: String): List<Song> {
        return localDao.searchSong(query).map { it.toSong() }
    }

    override suspend fun deleteSong(id: Long) {
        localDao.deleteSong(id)
    }

    override suspend fun correctLyrics(id: Long, searchResult: CorrectionSearchResult) {
        when (searchResult) {
            is LineSyncedLyricsSearchResult -> {
                localDao.updateSyncedLyricsById(id, searchResult.lineSyncedLyrics)
                localDao.updatePlainLyricsById(id, searchResult.plainLyrics)
            }

            is PlainLyricsSearchResult ->
                localDao.updatePlainLyricsById(id, searchResult.plainLyrics)

            is SyllableSyncedLyricsSearchResult ->
                localDao.updateTTMLLyricsById(id, searchResult.syllableSyncedLyrics)

            is WordSyncedLyricsSearchResult -> {
                localDao.updateLyricsFileById(id, searchResult.wordSyncedLyrics)
                localDao.updatePlainLyricsById(id, searchResult.plainLyrics)
            }
        }
    }

    override suspend fun deleteAllSongs() {
        localDao.deleteAllSongs()
    }
}

/** The raw Lyricsfile document, but only when it really carries word timings. */
private fun LrcGetDto.wordSyncedLyricsFile(): String? =
    lyricsfile?.takeIf { hasWordSync == true && LyricsfileParser.isValidLyricsfile(it) }
