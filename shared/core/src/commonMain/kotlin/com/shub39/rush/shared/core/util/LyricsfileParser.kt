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
package com.shub39.rush.shared.core.util

import com.shub39.rush.shared.core.dataclasses.ParsedLine
import com.shub39.rush.shared.core.dataclasses.ParsedWord

/**
 * Parser for Lyricsfile 1.0 documents, the YAML format LRCLIB serves in its `lyricsfile` field.
 * Lines are mapped onto the same [ParsedLine] model the TTML parser produces so both share one
 * renderer. Documents that are malformed, use an unknown version, or carry no word timings yield
 * null.
 */
object LyricsfileParser {
    private const val SUPPORTED_VERSION = "1.0"

    fun isValidLyricsfile(raw: String): Boolean = parseLyricsfile(raw) != null

    fun parseLyricsfile(raw: String): List<ParsedLine>? {
        val document = MiniYaml.parse(raw) as? YamlValue.Mapping ?: return null

        val version = document.entries["version"] as? YamlValue.Text ?: return null
        if (version.value != SUPPORTED_VERSION) return null

        val metadata = document.entries["metadata"] as? YamlValue.Mapping ?: return null
        val instrumental = (metadata.entries["instrumental"] as? YamlValue.Flag)?.value ?: false
        if (instrumental) return null

        val lines = document.entries["lines"] as? YamlValue.Sequence ?: return null
        val parsedLines = lines.items.mapNotNull { it.toParsedLine() }.sortedBy { it.startTime }
        if (parsedLines.none { it.words.isNotEmpty() }) return null

        return parsedLines.withTimelineGaps()
    }

    private fun YamlValue.toParsedLine(): ParsedLine? {
        val mapping = this as? YamlValue.Mapping ?: return null

        val text = (mapping.entries["text"] as? YamlValue.Text)?.value ?: return null
        val startMs = (mapping.entries["start_ms"] as? YamlValue.Integer)?.value ?: return null
        if (startMs < 0) return null

        val endMs =
            (mapping.entries["end_ms"] as? YamlValue.Integer)?.value?.takeIf { it >= startMs }
        val words =
            (mapping.entries["words"] as? YamlValue.Sequence)?.let { parseWords(it, text, endMs) }
                ?: emptyList()

        return ParsedLine(text = text, startTime = startMs / 1000.0, words = words)
    }

    private fun parseWords(
        sequence: YamlValue.Sequence,
        lineText: String,
        lineEndMs: Long?,
    ): List<ParsedWord> {
        val segments = sequence.items.mapNotNull { it.toRawWord() }
        val grouped = groupSegments(segments)
        // Segment text carries the spacing, so only regroup when it reconstructs the line text.
        val words =
            if (segments.joinToString("") { it.text }.trim() == lineText.trim()) grouped
            else segments.filter { it.text.isNotBlank() }.map { it.copy(text = it.text.trim()) }

        return words.mapIndexed { index, word ->
            val endMs =
                word.endMs ?: words.getOrNull(index + 1)?.startMs ?: lineEndMs ?: word.startMs
            ParsedWord(
                text = word.text,
                startTime = word.startMs / 1000.0,
                endTime = maxOf(endMs, word.startMs) / 1000.0,
            )
        }
    }

    /**
     * Merges segments into words, breaking on the whitespace the format keeps in segment text, so
     * segments like `Hel`, `lo ` and `world` become the words `Hello` and `world`.
     */
    private fun groupSegments(segments: List<RawWord>): List<RawWord> {
        val words = mutableListOf<RawWord>()
        val text = StringBuilder()
        var startMs: Long? = null
        var endMs: Long? = null

        fun flush() {
            val wordStart = startMs ?: return
            val wordText = text.toString().trim()
            text.clear()
            startMs = null
            val wordEnd = endMs
            endMs = null
            if (wordText.isNotEmpty()) words.add(RawWord(wordText, wordStart, wordEnd))
        }

        for (segment in segments) {
            if (segment.text.isBlank()) {
                flush()
                continue
            }
            if (startMs == null) startMs = segment.startMs
            text.append(segment.text)
            val segmentEnd = segment.endMs
            if (segmentEnd != null) endMs = maxOf(endMs ?: segmentEnd, segmentEnd)
            if (segment.text.last().isWhitespace()) flush()
        }
        flush()
        return words
    }

    private fun YamlValue.toRawWord(): RawWord? {
        val mapping = this as? YamlValue.Mapping ?: return null

        val text = (mapping.entries["text"] as? YamlValue.Text)?.value ?: return null
        val startMs = (mapping.entries["start_ms"] as? YamlValue.Integer)?.value ?: return null
        if (startMs < 0) return null

        val endMs =
            (mapping.entries["end_ms"] as? YamlValue.Integer)?.value?.takeIf { it >= startMs }
        return RawWord(text = text, startMs = startMs, endMs = endMs)
    }

    private data class RawWord(val text: String, val startMs: Long, val endMs: Long?)
}
