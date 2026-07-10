/*
 * Copyright (C) 2026 The BMobile Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */

package com.android.customization.picker.photowidget

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/** Launches PhotoWidget (com.fibelatti.photowidget) when installed. */
object PhotoWidgetIntentUtil {

    const val PHOTO_WIDGET_PACKAGE = "com.fibelatti.photowidget"
    private const val PHOTO_WIDGET_ACTIVITY = "com.fibelatti.photowidget.home.HomeActivity"

    fun isInstalled(context: Context): Boolean {
        return try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(PHOTO_WIDGET_PACKAGE, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun launch(context: Context): Boolean {
        return try {
            val intent =
                Intent().apply {
                    component = ComponentName(PHOTO_WIDGET_PACKAGE, PHOTO_WIDGET_ACTIVITY)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
