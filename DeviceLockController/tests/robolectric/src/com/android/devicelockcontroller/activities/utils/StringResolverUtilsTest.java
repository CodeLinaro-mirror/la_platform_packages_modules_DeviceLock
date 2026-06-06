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

package com.android.devicelockcontroller.activities.utils;

import static com.google.common.truth.Truth.assertThat;

import androidx.test.core.app.ApplicationProvider;

import com.android.devicelockcontroller.R;
import com.android.devicelockcontroller.TestDeviceLockControllerApplication;
import com.android.devicelockcontroller.activities.util.StringResolverUtils;
import com.android.devicelockcontroller.shadows.ShadowSetupParametersClient;
import com.android.devicelockcontroller.storage.CustomProvisioningString;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@Config(shadows = {ShadowSetupParametersClient.class})
@RunWith(RobolectricTestRunner.class)
public final class StringResolverUtilsTest {

    private TestDeviceLockControllerApplication mTestApp;

    @Before
    public void setUp() throws Exception {
        mTestApp = ApplicationProvider.getApplicationContext();

        // Reset shadow state
        ShadowSetupParametersClient.reset();
        // Reset StringResolverUtils to ensure it picks up changes from the shadow
        resetStringResolverSingleton();
    }

    private void resetStringResolverSingleton() throws Exception {
        Field instance = StringResolverUtils.class.getDeclaredField("sInstance");
        instance.setAccessible(true);
        instance.set(null, null);
    }

    @Test
    public void getString_returnsCustomString_whenMappingExists() {
        String standardResourceName = mTestApp.getResources().getResourceEntryName(
                R.string.device_provided_by_provider);
        int expectedCustomStringResourceId = R.string.device_prepaid_by_provider;
        String customStringResourceName = mTestApp.getResources().getResourceEntryName(
                expectedCustomStringResourceId);
        List<CustomProvisioningString> customStrings = new ArrayList<>();
        customStrings.add(
                new CustomProvisioningString(standardResourceName, customStringResourceName));
        ShadowSetupParametersClient.setCustomStrings(customStrings);

        StringResolverUtils stringResolver = StringResolverUtils.getInstance(mTestApp);
        int resolvedId = stringResolver.getString(R.string.device_provided_by_provider);

        assertThat(resolvedId).isEqualTo(expectedCustomStringResourceId);
    }

    @Test
    public void getString_returnsStandardString_whenMappingDoesNotExist() {
        // No custom strings set up
        StringResolverUtils stringResolver = StringResolverUtils.getInstance(mTestApp);

        int resolvedId = stringResolver.getString(R.string.device_provided_by_provider);

        assertThat(resolvedId).isEqualTo(R.string.device_provided_by_provider);
    }

    @Test
    public void getString_returnsStandardString_whenCustomResourceNotFound() {
        String standardResourceName = mTestApp.getResources().getResourceEntryName(
                R.string.device_provided_by_provider);
        String customStringResourceName = "non_existent_custom_string_name";
        List<CustomProvisioningString> customStrings = new ArrayList<>();
        customStrings.add(
                new CustomProvisioningString(standardResourceName, customStringResourceName));
        ShadowSetupParametersClient.setCustomStrings(customStrings);

        StringResolverUtils stringResolver = StringResolverUtils.getInstance(mTestApp);
        int resolvedId = stringResolver.getString(R.string.device_provided_by_provider);

        assertThat(resolvedId).isEqualTo(R.string.device_provided_by_provider);
    }

    @Test
    public void getString_returnsStandardString_whenStandardResourceNotFound() {
        StringResolverUtils stringResolver = StringResolverUtils.getInstance(mTestApp);

        // Try an ID that is likely not to exist or manually hardcode an invalid ID
        int invalidId = -1;
        int resolvedId = stringResolver.getString(invalidId);

        assertThat(resolvedId).isEqualTo(invalidId);
    }

    @Test
    public void getString_returnsStandardString_whenCustomResourceIsEmpty() {
        String standardResourceName = mTestApp.getResources().getResourceEntryName(
                R.string.device_provided_by_provider);
        List<CustomProvisioningString> customStrings = new ArrayList<>();
        customStrings.add(
                new CustomProvisioningString(standardResourceName, ""));
        ShadowSetupParametersClient.setCustomStrings(customStrings);

        StringResolverUtils stringResolver = StringResolverUtils.getInstance(mTestApp);
        int resolvedId = stringResolver.getString(R.string.device_provided_by_provider);

        assertThat(resolvedId).isEqualTo(R.string.device_provided_by_provider);
    }
}
