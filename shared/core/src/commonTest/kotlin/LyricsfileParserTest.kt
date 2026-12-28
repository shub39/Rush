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
import com.shub39.rush.shared.core.util.LyricsfileParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LyricsfileParserTest {
    private val specExample =
        """
        version: '1.0'

        metadata:
          title: 'Example Song'
          artist: 'Example Artist'
          language: 'en'
          instrumental: false

        lines:
          - text: 'Hello world'
            start_ms: 1200
            end_ms: 2800
            words:
              - text: 'Hello '
                start_ms: 1200
                end_ms: 1900
              - text: 'world'
                start_ms: 1900
                end_ms: 2800

        plain: |
          Hello world
        """
            .trimIndent()

    @Test
    fun parsesSpecificationExample() {
        assertTrue(LyricsfileParser.isValidLyricsfile(specExample))

        val lines = assertNotNull(LyricsfileParser.parseLyricsfile(specExample))
        assertEquals(1, lines.size)

        val line = lines.first()
        assertEquals("Hello world", line.text)
        assertEquals(1.2, line.startTime)
        assertEquals(2, line.words.size)

        assertEquals("Hello", line.words[0].text)
        assertEquals(1.2, line.words[0].startTime)
        assertEquals(1.9, line.words[0].endTime)

        assertEquals("world", line.words[1].text)
        assertEquals(1.9, line.words[1].startTime)
        assertEquals(2.8, line.words[1].endTime)
    }

    @Test
    fun acceptsWindowsLineEndings() {
        val lines = LyricsfileParser.parseLyricsfile(specExample.replace("\n", "\r\n"))

        assertNotNull(lines)
        assertEquals("Hello world", lines.first().text)
    }

    @Test
    fun fallsBackWhenEndTimesAreMissing() {
        val lines =
            assertNotNull(
                LyricsfileParser.parseLyricsfile(
                    """
                    version: '1.0'
                    metadata:
                      title: 't'
                      artist: 'a'
                    lines:
                      - text: 'a b'
                        start_ms: 1000
                        words:
                          - text: 'a '
                            start_ms: 1000
                          - text: 'b'
                            start_ms: 1500
                    """
                        .trimIndent()
                )
            )

        val words = lines.first().words
        assertEquals(1.5, words[0].endTime)
        assertEquals(1.5, words[1].endTime)
    }

    @Test
    fun fillsLongSilencesWithBlankLines() {
        val lines =
            assertNotNull(
                LyricsfileParser.parseLyricsfile(
                    """
                    version: '1.0'
                    metadata:
                      title: 't'
                      artist: 'a'
                    lines:
                      - text: 'one'
                        start_ms: 1000
                        words:
                          - text: 'one'
                            start_ms: 1000
                            end_ms: 2000
                      - text: 'two'
                        start_ms: 20000
                        words:
                          - text: 'two'
                            start_ms: 20000
                            end_ms: 21000
                    """
                        .trimIndent()
                )
            )

        assertEquals(3, lines.size)
        assertEquals("", lines[1].text)
        assertEquals(2.0, lines[1].startTime)
        assertEquals("two", lines[2].text)
    }

    @Test
    fun sortsLinesByStartTime() {
        val lines =
            assertNotNull(
                LyricsfileParser.parseLyricsfile(
                    """
                    version: '1.0'
                    metadata:
                      title: 't'
                      artist: 'a'
                    lines:
                      - text: 'second'
                        start_ms: 5000
                        words:
                          - text: 'second'
                            start_ms: 5000
                            end_ms: 6000
                      - text: 'first'
                        start_ms: 1000
                        words:
                          - text: 'first'
                            start_ms: 1000
                            end_ms: 2000
                    """
                        .trimIndent()
                )
            )

        assertEquals(listOf("first", "second"), lines.map { it.text })
    }

    @Test
    fun regroupsSegmentsIntoSeparatedWords() {
        val lines =
            assertNotNull(
                LyricsfileParser.parseLyricsfile(
                    """
                    version: '1.0'
                    metadata:
                      title: 't'
                      artist: 'a'
                    lines:
                      - text: 'Hello world'
                        start_ms: 1000
                        words:
                          - text: 'Hel'
                            start_ms: 1000
                            end_ms: 1200
                          - text: 'lo '
                            start_ms: 1200
                            end_ms: 1500
                          - text: 'world'
                            start_ms: 1500
                            end_ms: 2000
                    """
                        .trimIndent()
                )
            )

        val words = lines.first().words
        assertEquals(listOf("Hello", "world"), words.map { it.text })
        assertEquals(1.0, words[0].startTime)
        assertEquals(1.5, words[0].endTime)
        assertEquals(1.5, words[1].startTime)
        assertEquals(2.0, words[1].endTime)
    }

    @Test
    fun keepsSegmentsApartWhenSpacingIsOmitted() {
        val lines =
            assertNotNull(
                LyricsfileParser.parseLyricsfile(
                    """
                    version: '1.0'
                    metadata:
                      title: 't'
                      artist: 'a'
                    lines:
                      - text: 'Hello world'
                        start_ms: 1000
                        words:
                          - text: 'Hello'
                            start_ms: 1000
                            end_ms: 1500
                          - text: 'world'
                            start_ms: 1500
                            end_ms: 2000
                    """
                        .trimIndent()
                )
            )

        assertEquals(listOf("Hello", "world"), lines.first().words.map { it.text })
    }

    @Test
    fun measuresGapsFromTheLatestWordEnd() {
        val lines =
            assertNotNull(
                LyricsfileParser.parseLyricsfile(
                    """
                    version: '1.0'
                    metadata:
                      title: 't'
                      artist: 'a'
                    lines:
                      - text: 'a b'
                        start_ms: 1000
                        words:
                          - text: 'a '
                            start_ms: 1000
                            end_ms: 5000
                          - text: 'b'
                            start_ms: 2000
                            end_ms: 3000
                      - text: 'c'
                        start_ms: 12000
                        words:
                          - text: 'c'
                            start_ms: 12000
                            end_ms: 13000
                    """
                        .trimIndent()
                )
            )

        assertEquals("", lines[1].text)
        assertEquals(5.0, lines[1].startTime)
    }

    @Test
    fun insertsNoGapForLinesWithoutWordTimings() {
        val lines =
            assertNotNull(
                LyricsfileParser.parseLyricsfile(
                    """
                    version: '1.0'
                    metadata:
                      title: 't'
                      artist: 'a'
                    lines:
                      - text: 'first'
                        start_ms: 1000
                        words:
                          - text: 'first'
                            start_ms: 1000
                            end_ms: 2000
                      - text: 'spoken'
                        start_ms: 3000
                      - text: 'third'
                        start_ms: 30000
                        words:
                          - text: 'third'
                            start_ms: 30000
                            end_ms: 31000
                    """
                        .trimIndent()
                )
            )

        assertEquals(listOf("first", "spoken", "third"), lines.map { it.text })
    }

    @Test
    fun skipsWordsWithoutStartTime() {
        val lines =
            assertNotNull(
                LyricsfileParser.parseLyricsfile(
                    """
                    version: '1.0'
                    metadata:
                      title: 't'
                      artist: 'a'
                    lines:
                      - text: 'a b'
                        start_ms: 1000
                        words:
                          - text: 'a'
                            start_ms: 1000
                            end_ms: 1200
                          - text: 'b'
                    """
                        .trimIndent()
                )
            )

        assertEquals(1, lines.first().words.size)
        assertEquals("a", lines.first().words.first().text)
    }

    @Test
    fun rejectsUnknownVersion() {
        assertNull(LyricsfileParser.parseLyricsfile(specExample.replace("'1.0'", "'1.1'")))
    }

    @Test
    fun rejectsDuplicateKeys() {
        val duplicate =
            """
            version: '1.0'
            version: '1.0'
            metadata:
              title: 't'
              artist: 'a'
            """
                .trimIndent()

        assertNull(LyricsfileParser.parseLyricsfile(duplicate))
    }

    @Test
    fun rejectsInstrumentalTracks() {
        assertNull(LyricsfileParser.parseLyricsfile(specExample.replace("false", "true")))
    }

    @Test
    fun rejectsLinesWithoutWordTimings() {
        val lineSyncedOnly =
            """
            version: '1.0'
            metadata:
              title: 't'
              artist: 'a'
            lines:
              - text: 'only text'
                start_ms: 1000
            """
                .trimIndent()

        assertNull(LyricsfileParser.parseLyricsfile(lineSyncedOnly))
    }

    @Test
    fun rejectsBrokenIndentation() {
        val broken =
            """
            version: '1.0'
            metadata:
              title: 't'
               artist: 'a'
            """
                .trimIndent()

        assertNull(LyricsfileParser.parseLyricsfile(broken))
    }

    @Test
    fun rejectsEmptyInput() {
        assertNull(LyricsfileParser.parseLyricsfile(""))
        assertFalse(LyricsfileParser.isValidLyricsfile("not a lyricsfile"))
    }
}
