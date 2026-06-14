/*
 * Copyright (C) 2025 The LineageOS Project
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
package com.android.customization.model.color

import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils

/** Boosts Lineage extended / night preset seeds before Monet palette generation. */
object MonetSeedColorTransform {
    private const val EXTENDED_SATURATION_FACTOR = 1.40f
    private const val EXTENDED_LIGHTNESS_FACTOR = 0.82f
    private const val NIGHT_SATURATION_FACTOR = 1.30f
    private const val NIGHT_LIGHTNESS_FACTOR = 0.30f

    private val EXTENDED_BUNDLE_IDS =
        setOf(
            "slate",
            "coral",
            "mint",
            "cobalt",
            "amber",
            "lavender",
            "teal",
            "ruby",
            "sage",
            "plum",
            "sand",
            "ocean",
            "rose",
            "copper",
            "frost",
            "olive",
            "grape",
            "peach",
            "pine",
            "graphite",
        )

    @ColorInt
    fun enhanceForBundle(bundleId: String, @ColorInt color: Int): Int {
        return when {
            bundleId.startsWith("night_") -> enhanceNight(color)
            bundleId in EXTENDED_BUNDLE_IDS -> enhanceExtended(color)
            else -> color
        }
    }

    @ColorInt
    fun enhanceExtended(@ColorInt color: Int): Int =
        transform(color, EXTENDED_SATURATION_FACTOR, EXTENDED_LIGHTNESS_FACTOR, 0.08f)

    @ColorInt
    fun enhanceNight(@ColorInt color: Int): Int =
        transform(color, NIGHT_SATURATION_FACTOR, NIGHT_LIGHTNESS_FACTOR, 0.05f)

    @ColorInt
    private fun transform(
        @ColorInt color: Int,
        saturationFactor: Float,
        lightnessFactor: Float,
        minLightness: Float,
    ): Int {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(color, hsl)
        hsl[1] = (hsl[1] * saturationFactor).coerceIn(0f, 1f)
        hsl[2] = (hsl[2] * lightnessFactor).coerceIn(minLightness, 1f)
        return 0xFF000000.toInt() or (ColorUtils.HSLToColor(hsl) and 0x00FFFFFF)
    }
}
