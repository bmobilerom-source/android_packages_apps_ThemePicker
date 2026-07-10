/*
 * Copyright (C) 2026 The BMobile Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 */

package com.android.customization.picker.photowidget.ui.section

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import com.android.customization.picker.photowidget.PhotoWidgetIntentUtil
import com.android.customization.picker.photowidget.ui.view.PhotoWidgetSectionView
import com.android.themepicker.R
import com.android.wallpaper.model.CustomizationSectionController

/** Opens PhotoWidget (com.fibelatti.photowidget) from Wallpaper & style. */
class PhotoWidgetSectionController : CustomizationSectionController<PhotoWidgetSectionView> {

    override fun isAvailable(context: Context): Boolean {
        // Always show the row; launch handles a missing package.
        return true
    }

    @SuppressLint("InflateParams")
    override fun createView(context: Context): PhotoWidgetSectionView {
        return LayoutInflater.from(context)
            .inflate(R.layout.photo_widget_section_view, null)
            .apply {
                setOnClickListener { PhotoWidgetIntentUtil.launch(context) }
            } as PhotoWidgetSectionView
    }
}
