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
package com.shub39.rush.shared.ui.lyrics.component

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The content and container colours shared by the lyrics card and its overlays.
 *
 * A small immutable class rather than a [Pair]: a pair built at the call site allocates on every
 * recomposition, and `Pair` is not stable, so the cards that take it could not be skipped.
 */
@Immutable data class CardColorPair(val content: Color, val background: Color)
