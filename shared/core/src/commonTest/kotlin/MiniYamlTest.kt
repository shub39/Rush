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
import com.shub39.rush.shared.core.util.MiniYaml
import com.shub39.rush.shared.core.util.YamlValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class MiniYamlTest {
    @Test
    fun decodesEscapesInDoubleQuotedScalars() {
        val document = MiniYaml.parse("title: \"caf\\u00e9 \\u4F60 \\n\"") as? YamlValue.Mapping
        val title = document?.entries?.get("title") as? YamlValue.Text

        assertEquals("caf\u00e9 \u4F60 \n", title?.value)
    }

    @Test
    fun rejectsUnknownEscapes() {
        assertNull(MiniYaml.parse("title: \"bad \\q\""))
    }

    @Test
    fun readsChildrenOfKeysWithCommentOnlyValues() {
        val document =
            assertNotNull(
                MiniYaml.parse(
                        """
                        metadata: # the song
                          title: 't'
                        """
                            .trimIndent()
                    )
                    as? YamlValue.Mapping
            )
        val metadata = document.entries["metadata"] as? YamlValue.Mapping

        assertEquals("t", (metadata?.entries?.get("title") as? YamlValue.Text)?.value)
    }

    @Test
    fun keepsHashLinesInsideBlockScalars() {
        val document =
            assertNotNull(
                MiniYaml.parse(
                        """
                        plain: |
                          #hello
                          world
                        other: 1
                        """
                            .trimIndent()
                    )
                    as? YamlValue.Mapping
            )

        assertEquals("#hello\nworld", (document.entries["plain"] as? YamlValue.Text)?.value)
        assertEquals(1L, (document.entries["other"] as? YamlValue.Integer)?.value)
    }

    @Test
    fun ignoresCommentsOutsideBlockScalars() {
        val document =
            assertNotNull(
                MiniYaml.parse(
                        """
                        # leading comment
                        key: 'value' # trailing comment
                        nested:
                          # inner comment
                          inner: 2
                        """
                            .trimIndent()
                    )
                    as? YamlValue.Mapping
            )
        val nested = assertNotNull(document.entries["nested"] as? YamlValue.Mapping)

        assertEquals("value", (document.entries["key"] as? YamlValue.Text)?.value)
        assertEquals(2L, (nested.entries["inner"] as? YamlValue.Integer)?.value)
    }
}
