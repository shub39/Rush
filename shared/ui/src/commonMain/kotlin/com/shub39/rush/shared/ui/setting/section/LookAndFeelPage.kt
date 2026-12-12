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
package com.shub39.rush.shared.ui.setting.section

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.core.enums.AppTheme
import com.shub39.rush.shared.core.enums.Fonts
import com.shub39.rush.shared.ui.ContentMaxWidth
import com.shub39.rush.shared.ui.component.ColorPickerDialog
import com.shub39.rush.shared.ui.component.ExpressiveSwitch
import com.shub39.rush.shared.ui.component.ExpressiveTopBar
import com.shub39.rush.shared.ui.component.LazierColumn
import com.shub39.rush.shared.ui.component.ListSelect
import com.shub39.rush.shared.ui.component.PageFill
import com.shub39.rush.shared.ui.detachedItemShape
import com.shub39.rush.shared.ui.endItemShape
import com.shub39.rush.shared.ui.leadingItemShape
import com.shub39.rush.shared.ui.listItemColors
import com.shub39.rush.shared.ui.middleItemShape
import com.shub39.rush.shared.ui.progressiveBlurPossible
import com.shub39.rush.shared.ui.setting.MaterialYouToggle
import com.shub39.rush.shared.ui.setting.PaletteStylePicker
import com.shub39.rush.shared.ui.setting.SettingsPageAction
import com.shub39.rush.shared.ui.setting.SettingsPageState
import com.shub39.rush.shared.ui.theme.flexFontEmphasis
import com.shub39.rush.shared.ui.toFontRes
import com.shub39.rush.shared.ui.toFullName
import com.shub39.rush.shared.ui.toStringRes
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import rush.shared.ui.generated.resources.*

@Composable
fun LookAndFeelPage(
    modifier: Modifier = Modifier,
    isProUser: Boolean,
    onNavigateToPaywall: () -> Unit,
    state: SettingsPageState,
    onAction: (SettingsPageAction) -> Unit,
    onNavigateBack: () -> Unit,
) =
    PageFill(modifier = modifier) {
        var colorPickerDialog by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                ExpressiveTopBar(
                    title = {
                        Text(
                            text = stringResource(Res.string.look_and_feel),
                            fontFamily = flexFontEmphasis(),
                        )
                    },
                    navigationIcon = {
                        FilledTonalIconButton(onClick = onNavigateBack) {
                            Icon(
                                painter = painterResource(Res.drawable.arrow_back),
                                contentDescription = "Navigate Back",
                            )
                        }
                    },
                )
            },
            modifier = Modifier.widthIn(max = ContentMaxWidth),
            containerColor = MaterialTheme.colorScheme.surface,
        ) { padding ->
            LazierColumn(modifier = Modifier.fillMaxSize(), contentPadding = padding) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.animateContentSize(),
                    ) {
                        // appTheme picker
                        Column(modifier = Modifier.clip(leadingItemShape())) {
                            ListItem(
                                leadingContent = {
                                    Icon(
                                        painter =
                                            painterResource(
                                                when (state.theme.appTheme) {
                                                    AppTheme.SYSTEM -> {
                                                        if (isSystemInDarkTheme())
                                                            Res.drawable.dark_mode
                                                        else Res.drawable.light_mode
                                                    }

                                                    AppTheme.DARK -> Res.drawable.dark_mode
                                                    AppTheme.LIGHT -> Res.drawable.light_mode
                                                }
                                            ),
                                        contentDescription = null,
                                    )
                                },
                                content = {
                                    Text(text = stringResource(Res.string.select_app_theme))
                                },
                                colors = listItemColors(),
                            )

                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                                modifier =
                                    Modifier.fillParentMaxWidth()
                                        .background(listItemColors().containerColor)
                                        .padding(start = 52.dp, end = 16.dp, bottom = 8.dp),
                            ) {
                                ListSelect(
                                    title = null,
                                    options = AppTheme.entries.toList(),
                                    selected = state.theme.appTheme,
                                    onSelectedChange = {
                                        onAction(SettingsPageAction.OnThemeSwitch(it))
                                    },
                                    labelProvider = {
                                        Text(
                                            text = stringResource(it.toStringRes()),
                                            maxLines = 1,
                                            modifier = Modifier.basicMarquee(),
                                        )
                                    },
                                )
                            }
                        }

                        // progressive blur toggle, only where the platform can draw it
                        if (progressiveBlurPossible()) {
                            ListItem(
                                content = {
                                    Text(text = stringResource(Res.string.progressive_blur))
                                },
                                supportingContent = {
                                    Text(text = stringResource(Res.string.progressive_blur_desc))
                                },
                                trailingContent = {
                                    ExpressiveSwitch(
                                        checked = state.theme.isProgressiveBlurEnabled,
                                        onCheckedChange = {
                                            onAction(SettingsPageAction.OnProgressiveBlurChange(it))
                                        },
                                    )
                                },
                                colors = listItemColors(),
                                modifier = Modifier.clip(middleItemShape()),
                            )
                        }

                        // material theme
                        MaterialYouToggle(
                            checked = state.theme.materialTheme,
                            onCheckedChange = {
                                onAction(SettingsPageAction.OnMaterialThemeToggle(it))
                            },
                            modifier =
                                Modifier.clip(
                                    when {
                                        isProUser -> middleItemShape()
                                        else -> endItemShape()
                                    }
                                ),
                        )

                        if (!isProUser) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillParentMaxWidth().height(60.dp),
                            ) {
                                LinearWavyProgressIndicator(
                                    progress = { 0.90f },
                                    modifier = Modifier.fillParentMaxWidth(),
                                )

                                Button(onClick = onNavigateToPaywall) {
                                    Text(text = "Unlock more with Pro")
                                }
                            }
                        }

                        // font picker
                        Column(
                            modifier =
                                Modifier.clip(
                                    when {
                                        isProUser ->
                                            if (state.theme.materialTheme) endItemShape()
                                            else middleItemShape()
                                        state.theme.materialTheme -> detachedItemShape()
                                        else -> leadingItemShape()
                                    }
                                )
                        ) {
                            ListItem(
                                content = { Text(text = stringResource(Res.string.font)) },
                                leadingContent = {
                                    Icon(
                                        painter = painterResource(Res.drawable.font),
                                        contentDescription = null,
                                    )
                                },
                                colors = listItemColors(),
                            )

                            FlowRow(
                                modifier =
                                    Modifier.fillParentMaxWidth()
                                        .background(listItemColors().containerColor)
                                        .padding(start = 52.dp, end = 16.dp, bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                ListSelect(
                                    title = null,
                                    options = Fonts.entries.toList(),
                                    enabled = isProUser,
                                    selected = state.theme.font,
                                    onSelectedChange = {
                                        onAction(SettingsPageAction.OnFontChange(it))
                                    },
                                    labelProvider = {
                                        Text(
                                            text = it.toFullName(),
                                            maxLines = 1,
                                            modifier = Modifier.basicMarquee(),
                                            fontFamily =
                                                it.toFontRes()?.let { FontFamily(Font(it)) }
                                                    ?: FontFamily.Default,
                                        )
                                    },
                                )
                            }
                        }

                        if (!state.theme.materialTheme) {
                            // amoled switch
                            ListItem(
                                content = { Text(text = stringResource(Res.string.amoled)) },
                                supportingContent = {
                                    Text(text = stringResource(Res.string.amoled_desc))
                                },
                                trailingContent = {
                                    ExpressiveSwitch(
                                        checked = state.theme.withAmoled,
                                        enabled = isProUser,
                                        onCheckedChange = {
                                            onAction(SettingsPageAction.OnAmoledSwitch(it))
                                        },
                                    )
                                },
                                colors = listItemColors(),
                                modifier = Modifier.clip(middleItemShape()),
                            )

                            // seed color picker
                            ListItem(
                                content = { Text(text = stringResource(Res.string.seed_color)) },
                                supportingContent = {
                                    Text(text = stringResource(Res.string.seed_color_desc))
                                },
                                trailingContent = {
                                    IconButton(
                                        onClick = { colorPickerDialog = true },
                                        enabled = isProUser,
                                        colors =
                                            IconButtonDefaults.iconButtonColors(
                                                containerColor = Color(state.theme.seedColor),
                                                contentColor =
                                                    contentColorFor(Color(state.theme.seedColor)),
                                            ),
                                    ) {
                                        Icon(
                                            painter = painterResource(Res.drawable.edit),
                                            contentDescription = "Select Color",
                                        )
                                    }
                                },
                                colors = listItemColors(),
                                modifier = Modifier.clip(middleItemShape()),
                            )

                            // palette style picker
                            PaletteStylePicker(
                                theme = state.theme,
                                onChange = { onAction(SettingsPageAction.OnPaletteChange(it)) },
                                enabled = isProUser,
                            )
                        }
                    }
                }
            }
        }

        if (colorPickerDialog) {
            ColorPickerDialog(
                initialColor = Color(state.theme.seedColor),
                onSelect = { onAction(SettingsPageAction.OnSeedColorChange(it.toArgb())) },
                onDismiss = { colorPickerDialog = false },
            )
        }
    }
