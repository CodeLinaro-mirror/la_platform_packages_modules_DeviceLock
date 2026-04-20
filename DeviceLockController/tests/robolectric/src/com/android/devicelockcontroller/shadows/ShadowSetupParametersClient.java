/*
 * Copyright (C) 2025 The Android Open Source Project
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
package com.android.devicelockcontroller.shadows;

import com.android.devicelockcontroller.storage.CustomProvisioningString;
import com.android.devicelockcontroller.storage.SetupParametersClient;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.annotation.Resetter;

import java.util.ArrayList;
import java.util.List;

/** Shadow implementation for {@link SetupParametersClient}. */
@Implements(SetupParametersClient.class)
public class ShadowSetupParametersClient {

    private static List<CustomProvisioningString> sCustomStrings = new ArrayList<>();

    /**
     * Sets the list of custom provisioning strings to be returned by {@link #getCustomStrings()}.
     *
     * @param customStrings The list of custom strings to set.
     */
    public static void setCustomStrings(List<CustomProvisioningString> customStrings) {
        sCustomStrings = new ArrayList<>(customStrings);
    }

    /** Clears the list of custom provisioning strings. */
    public static void clearCustomStrings() {
        sCustomStrings.clear();
    }

    /**
     * Returns a {@link ListenableFuture} containing the list of custom provisioning strings.
     *
     * @return A future with the list of custom strings.
     */
    @Implementation
    public ListenableFuture<List<CustomProvisioningString>> getCustomStrings() {
        return Futures.immediateFuture(new ArrayList<>(sCustomStrings));
    }

    /** Resets the shadow state between tests. */
    @Resetter
    public static void reset() {
        sCustomStrings.clear();
    }
}
