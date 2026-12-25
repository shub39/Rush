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
package com.shub39.rush.shared.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.contains
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import androidx.window.core.layout.WindowSizeClass
import com.shub39.rush.shared.ui.PaneWindowSizeClass
import com.shub39.rush.shared.ui.WindowSize.Companion.isWidthCompact

/** Displays main and edit entries side by side or stacked. */
data class EditScreenScene<T : Any>(
    override val key: Any,
    override val previousEntries: List<NavEntry<T>>,
    val mainEntry: NavEntry<T>,
    val editEntry: NavEntry<T>,
    val isExpanded: Boolean,
) : Scene<T> {
    override val entries: List<NavEntry<T>> = listOf(mainEntry, editEntry)

    override val content: @Composable (() -> Unit) = {
        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                PaneWindowSizeClass(modifier = Modifier.weight(0.6f)) { mainEntry.Content() }
                PaneWindowSizeClass(modifier = Modifier.weight(0.4f)) { editEntry.Content() }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                PaneWindowSizeClass(modifier = Modifier.weight(0.6f)) { mainEntry.Content() }
                PaneWindowSizeClass(modifier = Modifier.weight(0.4f)) { editEntry.Content() }
            }
        }
    }

    companion object {
        /** Marks an entry as the edit pane. */
        fun editPane() = metadata { put(EditKey, true) }

        /** Marks an entry as the main pane. */
        fun mainPane() = metadata { put(MainKey, true) }
    }

    object EditKey : NavMetadataKey<Boolean>

    object MainKey : NavMetadataKey<Boolean>
}

/** Returns an [EditScreenScene] when both main and edit entries are present. */
class EditScreenSceneStrategy<T : Any>(val windowSizeClass: WindowSizeClass) : SceneStrategy<T> {

    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val editEntry =
            entries.lastOrNull()?.takeIf { it.metadata.contains(EditScreenScene.EditKey) }
                ?: return null

        val mainEntry =
            entries.findLast { it.metadata.contains(EditScreenScene.MainKey) } ?: return null

        val sceneKey = Pair(editEntry.contentKey, mainEntry.contentKey)

        return EditScreenScene(
            key = sceneKey,
            previousEntries = entries.dropLast(1),
            mainEntry = mainEntry,
            editEntry = editEntry,
            isExpanded = !windowSizeClass.isWidthCompact(),
        )
    }
}
