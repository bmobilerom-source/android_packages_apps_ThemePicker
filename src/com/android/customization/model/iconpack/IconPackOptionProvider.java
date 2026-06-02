/*
 * Copyright (C) 2019 The Android Open Source Project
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
package com.android.customization.model.iconpack;

import static com.android.customization.model.ResourceConstants.ANDROID_PACKAGE;
import static com.android.customization.model.ResourceConstants.ICONS_FOR_PREVIEW;
import static com.android.customization.model.ResourceConstants.OVERLAY_CATEGORY_ICON_ANDROID;
import static com.android.customization.model.ResourceConstants.OVERLAY_CATEGORY_ICON_SETTINGS;
import static com.android.customization.model.ResourceConstants.OVERLAY_CATEGORY_ICON_SYSUI;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.res.Resources;
import android.content.res.Resources.NotFoundException;
import android.graphics.drawable.Drawable;
import android.os.UserHandle;
import android.util.Log;

import com.android.customization.model.ResourceConstants;
import com.android.customization.model.theme.OverlayManagerCompat;
import com.android.themepicker.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IconPackOptionProvider {

    private static final String TAG = "IconPackOptionProvider";

    private Context mContext;
    private PackageManager mPm;
    private final List<String> mOverlayPackages;
    private final List<IconPackOption> mOptions = new ArrayList<>();
    private final List<String> mSysUiIconsOverlayPackages = new ArrayList<>();
    private final List<String> mSettingsIconsOverlayPackages = new ArrayList<>();

    public IconPackOptionProvider(Context context, OverlayManagerCompat manager) {
        mContext = context;
        mPm = context.getPackageManager();
        String[] targetPackages = ResourceConstants.getPackagesToOverlay(context);
        mSysUiIconsOverlayPackages.addAll(manager.getOverlayPackagesForCategory(
                OVERLAY_CATEGORY_ICON_SYSUI, UserHandle.myUserId(), targetPackages));
        mSettingsIconsOverlayPackages.addAll(manager.getOverlayPackagesForCategory(
                OVERLAY_CATEGORY_ICON_SETTINGS, UserHandle.myUserId(), targetPackages));
        mOverlayPackages = new ArrayList<>();
        mOverlayPackages.addAll(manager.getOverlayPackagesForCategory(OVERLAY_CATEGORY_ICON_ANDROID,
                UserHandle.myUserId(), ResourceConstants.getPackagesToOverlay(mContext)));
    }

    public List<IconPackOption> getOptions() {
        if (mOptions.isEmpty()) loadOptions();
        return mOptions;
    }

    private void loadOptions() {
        addDefault();

        Map<String, IconPackOption> optionsByPrefix = new HashMap<>();
        for (String overlayPackage : mOverlayPackages) {
            IconPackOption option = addOrUpdateOption(optionsByPrefix, overlayPackage,
                    OVERLAY_CATEGORY_ICON_ANDROID);
            try{
                for (String iconName : ICONS_FOR_PREVIEW) {
                    option.addIcon(loadIconPreviewDrawable(iconName, overlayPackage));
                }
            } catch (NotFoundException | NameNotFoundException e) {
                Log.w(TAG, String.format("Couldn't load icon overlay details for %s, will skip it",
                        overlayPackage), e);
            }
        }

        for (String overlayPackage : mSysUiIconsOverlayPackages) {
            addOrUpdateOption(optionsByPrefix, overlayPackage, OVERLAY_CATEGORY_ICON_SYSUI);
        }

        for (String overlayPackage : mSettingsIconsOverlayPackages) {
            addOrUpdateOption(optionsByPrefix, overlayPackage, OVERLAY_CATEGORY_ICON_SETTINGS);
        }

        for (IconPackOption option : optionsByPrefix.values()) {
            if (!option.isValid(mContext)) {
                continue;
            }
            if (option.getOverlayPackages().get(OVERLAY_CATEGORY_ICON_ANDROID) != null
                    && option.getOverlayPackages().get(OVERLAY_CATEGORY_ICON_ANDROID)
                            .contains("iconify")
                    && option.getIcons().isEmpty()) {
                addDefaultPreviewIcons(option);
            }
            mOptions.add(option);
        }
    }

    private IconPackOption addOrUpdateOption(Map<String, IconPackOption> optionsByPrefix,
            String overlayPackage, String category) {
        String prefix = overlayPackage.substring(0, overlayPackage.lastIndexOf("."));
        IconPackOption option = null;
        try {
            if (!optionsByPrefix.containsKey(prefix)) {
                String label = resolveOverlayLabel(overlayPackage);
                if (label == null) {
                    label = mPm.getApplicationInfo(overlayPackage, 0).loadLabel(mPm).toString();
                }
                option = new IconPackOption(label);
                optionsByPrefix.put(prefix, option);
            } else {
                option = optionsByPrefix.get(prefix);
            }
            option.addOverlayPackage(category, overlayPackage);
        } catch (NameNotFoundException e) {
            Log.e(TAG, String.format("Package %s not found", overlayPackage), e);
        }
        return option;
    }

    private String resolveOverlayLabel(String overlayPackage) {
        if (overlayPackage.contains("iconify.ipas")) {
            try {
                final int ipasIndex = overlayPackage.indexOf(".ipas");
                final int androidIndex = overlayPackage.indexOf(".android", ipasIndex);
                if (ipasIndex >= 0 && androidIndex > ipasIndex) {
                    final String num = overlayPackage.substring(ipasIndex + 5, androidIndex);
                    final String resName = "iconify_icon_pack_ipas" + num;
                    final int resId = mContext.getResources().getIdentifier(
                            resName, "string", mContext.getPackageName());
                    if (resId != 0) {
                        return mContext.getString(resId);
                    }
                }
            } catch (Exception e) {
                Log.w(TAG, "Failed to resolve Iconify label for " + overlayPackage, e);
            }
        }
        if (overlayPackage.contains("icon.sis.iconify")) {
            final int resId = mContext.getResources().getIdentifier(
                    "iconify_icon_shape_sis", "string", mContext.getPackageName());
            if (resId != 0) {
                return mContext.getString(resId);
            }
        }
        return null;
    }

    private Drawable loadIconPreviewDrawable(String drawableName, String packageName)
            throws NameNotFoundException, NotFoundException {
        final Resources resources = ANDROID_PACKAGE.equals(packageName)
                ? Resources.getSystem()
                : mPm.getResourcesForApplication(packageName);
        return resources.getDrawable(
                resources.getIdentifier(drawableName, "drawable", packageName), null);
    }

    private void addDefault() {
        IconPackOption option = new IconPackOption(mContext.getString(R.string.default_theme_title), true);
        addDefaultPreviewIcons(option);
        option.addOverlayPackage(OVERLAY_CATEGORY_ICON_ANDROID, null);
        option.addOverlayPackage(OVERLAY_CATEGORY_ICON_SYSUI, null);
        option.addOverlayPackage(OVERLAY_CATEGORY_ICON_SETTINGS, null);
        mOptions.add(option);
    }

    private void addDefaultPreviewIcons(IconPackOption option) {
        try {
            for (String iconName : ICONS_FOR_PREVIEW) {
                option.addIcon(loadIconPreviewDrawable(iconName, ANDROID_PACKAGE));
            }
        } catch (NameNotFoundException | NotFoundException e) {
            Log.w(TAG, "Didn't find SystemUi package icons, will skip option", e);
        }
    }

}
