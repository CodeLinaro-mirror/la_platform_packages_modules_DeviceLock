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

package com.android.devicelockcontroller.storage;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.Arrays;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
public final class CustomProvisioningStringTest {

    @Test
    public void testGetters() {
        CustomProvisioningString customString =
				new CustomProvisioningString("standard1", "custom1");

        assertThat(customString.getStandardApexResourceId()).isEqualTo("standard1");
        assertThat(customString.getCustomApexResourceId()).isEqualTo("custom1");
    }

    @Test
    public void serializeCustomStrings_returnsSerializedStrings() {
        List<CustomProvisioningString> customStrings = Arrays.asList(
                new CustomProvisioningString("standard1", "custom1"),
                new CustomProvisioningString("standard2", "custom2")
        );

        List<String> serializedStrings =
				CustomProvisioningString.serializeCustomStrings(customStrings);

        assertThat(serializedStrings)
				.containsExactly("standard1-custom1", "standard2-custom2")
				.inOrder();
    }

    @Test
    public void deserializeCustomStrings_returnsDeserializedStrings() {
        List<String> serializedStrings = Arrays.asList("standard1-custom1", "standard2-custom2");

        List<CustomProvisioningString> deserializedStrings =
				CustomProvisioningString.deserializeCustomStrings(serializedStrings);

        assertThat(deserializedStrings).hasSize(2);
        assertThat(deserializedStrings.get(0).getStandardApexResourceId()).isEqualTo("standard1");
        assertThat(deserializedStrings.get(0).getCustomApexResourceId()).isEqualTo("custom1");
        assertThat(deserializedStrings.get(1).getStandardApexResourceId()).isEqualTo("standard2");
        assertThat(deserializedStrings.get(1).getCustomApexResourceId()).isEqualTo("custom2");
    }
}
