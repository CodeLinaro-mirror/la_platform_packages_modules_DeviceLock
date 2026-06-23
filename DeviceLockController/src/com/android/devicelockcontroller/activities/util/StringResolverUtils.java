/*
 * Copyright (C) 2023 The Android Open Source Project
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

package com.android.devicelockcontroller.activities.util;

import android.content.Context;
import android.content.res.Resources;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.android.devicelockcontroller.storage.CustomProvisioningString;
import com.android.devicelockcontroller.storage.SetupParametersClient;
import com.android.devicelockcontroller.util.LogUtil;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

/**
 * Utility class for resolving standard Android string resources to custom ones, if overrides are
 * provided through {@link SetupParametersClient}.
 *
 * <p>Loads and caches the custom string mappings asynchronously, and follows a Singleton pattern.
 */
public final class StringResolverUtils {

    private static final String TAG = "StringResolverUtils";
    private static volatile StringResolverUtils sInstance;
    private final Context mContext;
    private Map<String, String> mCustomStringMap = new HashMap<>();

    @Inject
    public StringResolverUtils(@NonNull Context context) {
        mContext = context;
        reloadCustomStringMapAsync();
    }

    /**
     * Gets the Singleton instance of {@link StringResolverUtils}.
     *
     * @param context The application context.
     * @return The Singleton instance.
     */
    public static StringResolverUtils getInstance(@NonNull Context context) {
        if (sInstance == null) {
            synchronized (StringResolverUtils.class) {
                if (sInstance == null) {
                    LogUtil.i(TAG, "Creating new Singleton instance");
                    sInstance = new StringResolverUtils(context);
                }
            }
        }
        return sInstance;
    }

    public void reloadCustomStringMapAsync() {
        LogUtil.d(TAG, "Loading custom string map asynchronously...");
        ListenableFuture<List<CustomProvisioningString>> getCustomProvisioningStringFuture =
                SetupParametersClient.getInstance().getCustomStrings();
        Futures.addCallback(
                getCustomProvisioningStringFuture,
                new FutureCallback<List<CustomProvisioningString>>() {
                    @Override
                    public void onSuccess(List<CustomProvisioningString> retrievedCustomStrings) {
                        Map<String, String> map = new HashMap<>();
                        if (retrievedCustomStrings != null && !retrievedCustomStrings.isEmpty()) {
                            for (CustomProvisioningString customString : retrievedCustomStrings) {
                                String standardStringResourceName =
                                        customString.getStandardApexResourceId();
                                String customStringResourceName =
                                        customString.getCustomApexResourceId();
                                if (standardStringResourceName != null
                                        && customStringResourceName != null) {
                                    map.put(standardStringResourceName, customStringResourceName);
                                    LogUtil.d(
                                            TAG,
                                            "Added custom string mapping: "
                                                    + standardStringResourceName
                                                    + " -> "
                                                    + customStringResourceName);
                                } else {
                                    LogUtil.w(
                                            TAG,
                                            "Skipping CustomProvisioningString with null IDs: "
                                                    + customString);
                                }
                            }
                        } else {
                            LogUtil.d(TAG, "Custom strings list is null or empty.");
                        }
                        mCustomStringMap = map;
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        LogUtil.e(TAG, "Failed to get CustomProvisioningStrings", t);
                    }
                },
                MoreExecutors.directExecutor());
    }

    /**
     * Resolves a standard string resource ID to a custom string resource ID if an override is
     * available.
     *
     * <p>This method looks up the resource name of the given {@code standardResourceId}. If a
     * custom mapping for this resource name exists (as provided by {@link SetupParametersClient}),
     * the resource ID of the custom string is returned. Otherwise, the original {@code
     * standardResourceId} is returned as a fallback.
     *
     * @param standardResourceId The standard Android string resource ID (e.g., {@code
     *     R.string.some_string}).
     * @return The custom string resource ID if an override exists, otherwise the original {@code
     *     standardResourceId}.
     */
    @StringRes
    public int getString(@StringRes int standardResourceId) {
        Resources resources = mContext.getResources();
        String standardResourceName;
        try {
            standardResourceName = resources.getResourceEntryName(standardResourceId);
            LogUtil.d(TAG, "Provided string: " + standardResourceName);

        } catch (Resources.NotFoundException e) {
            LogUtil.e(TAG, "Standard resource ID not found: " + standardResourceId, e);
            return standardResourceId;
        }

        Map<String, String> customStringMap = mCustomStringMap;
        if (customStringMap.containsKey(standardResourceName)) {
            String customResourceName = customStringMap.get(standardResourceName);
            if (customResourceName != null && !customResourceName.isEmpty()) {
                String packageName = mContext.getPackageName();
                int customResourceId =
                        resources.getIdentifier(customResourceName, "string", packageName);
                if (customResourceId != 0) {
                    return customResourceId;
                } else {
                    LogUtil.w(
                            TAG,
                            "NOT FOUND: "
                                    + customResourceName
                                    + " in package "
                                    + packageName
                                    + " despite being in map.");
                }
            } else {
                LogUtil.w(
                        TAG,
                        "Custom resource name is null or empty in map for " + standardResourceName);
            }
        } else {
            LogUtil.d(TAG, "No custom mapping found for: " + standardResourceName);
        }
        return standardResourceId;
    }
}
