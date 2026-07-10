/*
 * Copyright (C) 2024 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.wallpaper.customization.ui.util

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.android.customization.model.font.FontManager
import com.android.customization.model.iconpack.IconPackManager
import com.android.customization.model.theme.OverlayManagerCompat
import com.android.customization.picker.mode.shared.util.DarkModeLifecycleUtil
import com.android.themepicker.R
import com.android.wallpaper.model.Screen
import com.android.wallpaper.model.Screen.HOME_SCREEN
import com.android.wallpaper.model.Screen.LOCK_SCREEN
import com.android.wallpaper.picker.customization.ui.util.CustomizationOptionUtil
import com.android.wallpaper.picker.customization.ui.util.DefaultCustomizationOptionUtil
import dagger.hilt.android.scopes.ActivityScoped
import javax.inject.Inject

@ActivityScoped
class ThemePickerCustomizationOptionUtil
@Inject
constructor(private val defaultCustomizationOptionUtil: DefaultCustomizationOptionUtil) :
    CustomizationOptionUtil {

    // Instantiate DarkModeLifecycleUtil for it to observe lifecycle and update DarkModeRepository
    @Inject lateinit var darkModeLifecycleUtil: DarkModeLifecycleUtil

    enum class ThemePickerLockCustomizationOption : CustomizationOptionUtil.CustomizationOption {
        CLOCK,
        SHORTCUTS,
        ICON,
        FONT,
        PHOTO_WIDGET,
        SHOW_NOTIFICATIONS,
        MORE_LOCK_SCREEN_SETTINGS,
    }

    enum class ThemePickerHomeCustomizationOption : CustomizationOptionUtil.CustomizationOption {
        COLORS,
        APP_SHAPE_GRID,
        THEMED_ICONS,
        PHOTO_WIDGET,
    }

    override fun getOptionEntries(
        screen: Screen,
        optionContainer: LinearLayout,
        layoutInflater: LayoutInflater,
    ): List<Pair<CustomizationOptionUtil.CustomizationOption, View>> {
        val defaultOptionEntries =
            defaultCustomizationOptionUtil.getOptionEntries(screen, optionContainer, layoutInflater)
        return when (screen) {
            LOCK_SCREEN -> {
                val context = optionContainer.context
                buildList {
                    addAll(defaultOptionEntries)
                    add(
                        ThemePickerLockCustomizationOption.CLOCK to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_clock,
                                optionContainer,
                                false,
                            )
                    )
                    add(
                        ThemePickerLockCustomizationOption.SHORTCUTS to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_keyguard_quick_affordance,
                                optionContainer,
                                false,
                            )
                    )
                    if (isIconPackAvailable(context)) {
                        add(
                            ThemePickerLockCustomizationOption.ICON to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_icon_pack,
                                    optionContainer,
                                    false,
                                )
                        )
                    }
                    if (isFontAvailable(context)) {
                        add(
                            ThemePickerLockCustomizationOption.FONT to
                                layoutInflater.inflate(
                                    R.layout.customization_option_entry_font,
                                    optionContainer,
                                    false,
                                )
                        )
                    }
                    // Always show; launch fails gracefully if PhotoWidget is not installed.
                    add(
                        ThemePickerLockCustomizationOption.PHOTO_WIDGET to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_photo_widget,
                                optionContainer,
                                false,
                            )
                    )
                    add(
                        ThemePickerLockCustomizationOption.SHOW_NOTIFICATIONS to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_show_notifications,
                                optionContainer,
                                false,
                            )
                    )
                    add(
                        ThemePickerLockCustomizationOption.MORE_LOCK_SCREEN_SETTINGS to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_more_lock_settings,
                                optionContainer,
                                false,
                            )
                    )
                }
            }
            HOME_SCREEN ->
                buildList {
                    addAll(defaultOptionEntries)
                    add(
                        ThemePickerHomeCustomizationOption.COLORS to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_colors,
                                optionContainer,
                                false,
                            )
                    )
                    add(
                        ThemePickerHomeCustomizationOption.APP_SHAPE_GRID to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_app_shape_grid,
                                optionContainer,
                                false,
                            )
                    )
                    add(
                        ThemePickerHomeCustomizationOption.THEMED_ICONS to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_themed_icons,
                                optionContainer,
                                false,
                            )
                    )
                    add(
                        ThemePickerHomeCustomizationOption.PHOTO_WIDGET to
                            layoutInflater.inflate(
                                R.layout.customization_option_entry_photo_widget,
                                optionContainer,
                                false,
                            )
                    )
                }
        }
    }

    override fun initFloatingSheet(
        bottomSheetContainer: FrameLayout,
        layoutInflater: LayoutInflater,
    ): Map<CustomizationOptionUtil.CustomizationOption, View> {
        val map =
            defaultCustomizationOptionUtil.initFloatingSheet(bottomSheetContainer, layoutInflater)
        return buildMap {
            putAll(map)
            put(
                ThemePickerLockCustomizationOption.CLOCK,
                inflateFloatingSheet(
                        ThemePickerLockCustomizationOption.CLOCK,
                        bottomSheetContainer,
                        layoutInflater,
                    )
                    .also { bottomSheetContainer.addView(it) },
            )
            put(
                ThemePickerLockCustomizationOption.SHORTCUTS,
                inflateFloatingSheet(
                        ThemePickerLockCustomizationOption.SHORTCUTS,
                        bottomSheetContainer,
                        layoutInflater,
                    )
                    .also { bottomSheetContainer.addView(it) },
            )
            put(
                ThemePickerHomeCustomizationOption.COLORS,
                inflateFloatingSheet(
                        ThemePickerHomeCustomizationOption.COLORS,
                        bottomSheetContainer,
                        layoutInflater,
                    )
                    .also { bottomSheetContainer.addView(it) },
            )
            put(
                ThemePickerHomeCustomizationOption.APP_SHAPE_GRID,
                inflateFloatingSheet(
                        ThemePickerHomeCustomizationOption.APP_SHAPE_GRID,
                        bottomSheetContainer,
                        layoutInflater,
                    )
                    .also { bottomSheetContainer.addView(it) },
            )
        }
    }

    override fun createClockPreviewAndAddToParent(
        parentView: ViewGroup,
        layoutInflater: LayoutInflater,
    ): View? {
        val clockHostView = layoutInflater.inflate(R.layout.clock_host_view, parentView, false)
        parentView.addView(clockHostView)
        return clockHostView
    }

    private fun inflateFloatingSheet(
        option: CustomizationOptionUtil.CustomizationOption,
        bottomSheetContainer: FrameLayout,
        layoutInflater: LayoutInflater,
    ): View =
        when (option) {
            ThemePickerLockCustomizationOption.CLOCK -> R.layout.floating_sheet_clock
            ThemePickerLockCustomizationOption.SHORTCUTS -> R.layout.floating_sheet_shortcut
            ThemePickerHomeCustomizationOption.COLORS -> R.layout.floating_sheet_colors
            ThemePickerHomeCustomizationOption.APP_SHAPE_GRID -> R.layout.floating_sheet_shape_grid
            else ->
                throw IllegalStateException(
                    "Customization option $option does not have a bottom sheet view"
                )
        }.let { layoutInflater.inflate(it, bottomSheetContainer, false) }

    private fun isIconPackAvailable(context: Context): Boolean {
        return IconPackManager.getInstance(context, OverlayManagerCompat(context)).isAvailable
    }

    private fun isFontAvailable(context: Context): Boolean {
        return FontManager.getInstance(context, OverlayManagerCompat(context)).isAvailable
    }
}
