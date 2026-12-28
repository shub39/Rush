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

internal sealed interface YamlValue {
    data class Mapping(val entries: Map<String, YamlValue>) : YamlValue

    data class Sequence(val items: List<YamlValue>) : YamlValue

    data class Text(val value: String) : YamlValue

    data class Integer(val value: Long) : YamlValue

    data class Flag(val value: Boolean) : YamlValue

    data object Empty : YamlValue
}

/**
 * Reader for the YAML subset the Lyricsfile specification permits: block mappings, block sequences,
 * scalars and block scalars. Anchors, aliases, flow collections and custom tags are not supported.
 * Malformed input yields null rather than an exception.
 */
internal object MiniYaml {
    private const val MAX_CHARS = 1_000_000
    private const val MAX_LINES = 50_000

    fun parse(document: String): YamlValue? {
        if (document.length > MAX_CHARS) return null
        val lines = parseYamlLines(document) ?: return null
        if (lines.isEmpty() || lines.size > MAX_LINES) return null
        val reader = BlockReader(lines)
        val value = reader.readDocument()
        return if (reader.atEnd) value else null
    }
}

private data class YamlLine(val indent: Int, val content: String) {
    val isSequenceItem: Boolean
        get() = content == "-" || content.startsWith("- ")

    val isComment: Boolean
        get() = content.startsWith("#")
}

private fun parseYamlLines(document: String): List<YamlLine>? {
    val lines = mutableListOf<YamlLine>()
    val normalized = document.replace("\r\n", "\n").replace('\r', '\n')
    for (raw in normalized.split('\n')) {
        val line = raw.trimEnd()
        if (line.isEmpty()) continue
        if (line[0] == '\t') return null
        val indent = line.takeWhile { it == ' ' }.length
        // Comments are kept so block scalars can read them as literal content.
        lines.add(YamlLine(indent, line.substring(indent)))
    }
    return lines
}

private class BlockReader(private val lines: List<YamlLine>) {
    private var index = 0

    val atEnd: Boolean
        get() = peek() == null

    /** Next structural line; comment lines are skipped unless a block scalar consumes them. */
    private fun peek(): YamlLine? {
        while (index < lines.size && lines[index].isComment) index++
        return lines.getOrNull(index)
    }

    fun readDocument(): YamlValue? {
        val first = peek() ?: return null
        return if (first.isSequenceItem) readSequence(first.indent) else readMapping(first.indent)
    }

    private fun readSequence(indent: Int): YamlValue.Sequence? {
        val items = mutableListOf<YamlValue>()
        while (true) {
            val line = peek() ?: break
            if (line.indent != indent || !line.isSequenceItem) break
            index++

            val afterDash = line.content.substring(1)
            val gap = afterDash.takeWhile { it == ' ' }.length
            val rest = afterDash.substring(gap)

            val next = peek()
            val item =
                if (rest.isEmpty()) {
                    if (next != null && next.indent > indent) readValue("", indent)
                    else YamlValue.Empty
                } else {
                    val keyValue = splitKeyValue(rest)
                    if (keyValue != null) readMapping(indent + 1 + gap, keyValue)
                    else parseScalar(rest)
                } ?: return null

            items.add(item)
        }
        return YamlValue.Sequence(items)
    }

    private fun readMapping(indent: Int, first: Pair<String, String>? = null): YamlValue.Mapping? {
        val entries = LinkedHashMap<String, YamlValue>()
        if (first != null) {
            entries[first.first] = readValue(first.second, indent) ?: return null
        }

        while (true) {
            val line = peek() ?: break
            if (line.indent != indent || line.isSequenceItem) break
            index++

            val keyValue = splitKeyValue(line.content) ?: return null
            if (entries.containsKey(keyValue.first)) return null
            entries[keyValue.first] = readValue(keyValue.second, indent) ?: return null
        }
        return YamlValue.Mapping(entries)
    }

    private fun readValue(raw: String, parentIndent: Int): YamlValue? {
        if (raw.startsWith('|') || raw.startsWith('>')) return readBlockScalar(parentIndent)
        val quoted = raw.startsWith('"') || raw.startsWith('\'')
        val value = if (quoted) raw else stripComment(raw)
        if (value.isNotEmpty()) return parseScalar(value)

        val next = peek() ?: return YamlValue.Empty
        return when {
            next.isSequenceItem && next.indent >= parentIndent -> readSequence(next.indent)
            next.indent > parentIndent -> readMapping(next.indent)
            else -> YamlValue.Empty
        }
    }

    private fun readBlockScalar(parentIndent: Int): YamlValue {
        val content = StringBuilder()
        while (true) {
            val line = lines.getOrNull(index) ?: break
            if (line.indent <= parentIndent) break
            index++
            if (content.isNotEmpty()) content.append('\n')
            content.append(line.content)
        }
        return YamlValue.Text(content.toString())
    }
}

private fun splitKeyValue(content: String): Pair<String, String>? {
    var inSingleQuote = false
    var inDoubleQuote = false

    for (position in content.indices) {
        val char = content[position]
        when {
            char == '\'' && !inDoubleQuote -> inSingleQuote = !inSingleQuote
            char == '"' && !inSingleQuote -> inDoubleQuote = !inDoubleQuote
            char == ':' && !inSingleQuote && !inDoubleQuote -> {
                val following = content.getOrNull(position + 1)
                if (following == null || following == ' ') {
                    val key = unquoteKey(content.substring(0, position).trim())
                    return key to content.substring(position + 1).trim()
                }
            }
        }
    }
    return null
}

private fun unquoteKey(key: String): String =
    if (
        key.length >= 2 && key.first() == key.last() && (key.first() == '\'' || key.first() == '"')
    ) {
        key.substring(1, key.length - 1)
    } else {
        key
    }

private fun parseScalar(raw: String): YamlValue? {
    val text = raw.trim()
    if (text.isEmpty()) return YamlValue.Empty
    if (text[0] == '\'') return parseSingleQuoted(text)
    if (text[0] == '"') return parseDoubleQuoted(text)

    val plain = stripComment(text)
    if (plain.isEmpty()) return YamlValue.Empty

    return when (plain) {
        "null",
        "~" -> YamlValue.Empty
        "true",
        "True",
        "TRUE" -> YamlValue.Flag(true)
        "false",
        "False",
        "FALSE" -> YamlValue.Flag(false)
        else -> plain.toLongOrNull()?.let { YamlValue.Integer(it) } ?: YamlValue.Text(plain)
    }
}

private fun parseSingleQuoted(text: String): YamlValue? {
    val content = StringBuilder()
    var position = 1
    while (position < text.length) {
        val char = text[position]
        if (char == '\'') {
            if (text.getOrNull(position + 1) == '\'') {
                content.append('\'')
                position += 2
                continue
            }
            return trailingCommentIsValid(text.substring(position + 1))?.let {
                YamlValue.Text(content.toString())
            }
        }
        content.append(char)
        position++
    }
    return null
}

private fun parseDoubleQuoted(text: String): YamlValue? {
    val content = StringBuilder()
    var position = 1
    while (position < text.length) {
        val char = text[position]
        when {
            char == '\\' -> {
                position = appendEscape(content, text, position + 1) ?: return null
            }
            char == '"' -> {
                return trailingCommentIsValid(text.substring(position + 1))?.let {
                    YamlValue.Text(content.toString())
                }
            }
            else -> {
                content.append(char)
                position++
            }
        }
    }
    return null
}

/** Decodes the YAML escape starting at [start], returning the position after it. */
private fun appendEscape(content: StringBuilder, text: String, start: Int): Int? {
    val escaped = text.getOrNull(start) ?: return null

    val simple =
        when (escaped) {
            '0' -> '\u0000'
            'a' -> '\u0007'
            'b' -> '\b'
            't', '\t' -> '\t'
            'n' -> '\n'
            'v' -> '\u000B'
            'f' -> '\u000C'
            'r' -> '\r'
            'e' -> '\u001B'
            ' ' -> ' '
            '"' -> '"'
            '/' -> '/'
            '\\' -> '\\'
            else -> null
        }
    if (simple != null) {
        content.append(simple)
        return start + 1
    }

    val digits =
        when (escaped) {
            'x' -> 2
            'u' -> 4
            'U' -> 8
            else -> return null
        }
    val end = start + 1 + digits
    if (end > text.length) return null

    val code =
        text.substring(start + 1, end)
            .takeIf { hex -> hex.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' } }
            ?.toInt(16)
            ?.takeIf { it <= 0x10FFFF } ?: return null

    if (code <= 0xFFFF) {
        content.append(Char(code))
    } else {
        val offset = code - 0x10000
        content.append(Char(0xD800 + (offset shr 10)))
        content.append(Char(0xDC00 + (offset and 0x3FF)))
    }
    return end
}

private fun trailingCommentIsValid(remainder: String): Boolean? {
    val trimmed = remainder.trim()
    return if (trimmed.isEmpty() || trimmed.startsWith('#')) true else null
}

private fun stripComment(text: String): String {
    for (position in text.indices) {
        if (text[position] == '#' && (position == 0 || text[position - 1] == ' ')) {
            return text.substring(0, position).trimEnd()
        }
    }
    return text
}
