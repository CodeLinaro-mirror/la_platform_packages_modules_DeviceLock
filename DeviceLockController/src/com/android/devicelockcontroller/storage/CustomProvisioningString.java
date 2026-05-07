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
package com.android.devicelockcontroller.storage;

import java.util.ArrayList;
import java.util.List;

import com.android.devicelockcontroller.proto.ConfigurationCustomProvisioningString;
import com.android.devicelockcontroller.proto.ConfigurationInfo;

public class CustomProvisioningString {
    private static final String TAG = "CustomProvisioningString";

    private final String mStandardApexResourceId;
    private final String mCustomApexResourceId;

    public CustomProvisioningString(String standardApexResourceId, String customApexResourceId) {
        this.mStandardApexResourceId = standardApexResourceId;
        this.mCustomApexResourceId = customApexResourceId;
    }

    public String getStandardApexResourceId() {
        return this.mStandardApexResourceId;
    }

    public String getCustomApexResourceId() {
        return this.mCustomApexResourceId;
    }

 	/**
     * Serializes a list of {@link CustomProvisioningString} objects into a list of strings.
     * Each string in the returned list is a concatenation of the standard and custom APEX resource
     * IDs, separated by a hyphen.
     *
     * @param customStrings The list of {@link CustomProvisioningString} objects to serialize.
     * @return A list of serialized strings.
     */
    public static List<String> serializeCustomStrings(
            List<CustomProvisioningString> customStrings) {
        List<String> serializedCustomStringsList = new ArrayList<>();
        for (CustomProvisioningString customString : customStrings) {
            String serializedCustomString = String.format("%s-%s",
                    customString.getStandardApexResourceId(),
                    customString.getCustomApexResourceId());
            serializedCustomStringsList.add(serializedCustomString);
        }
        return serializedCustomStringsList;
    }

    /**
     * Deserializes a list of strings back into a list of {@link CustomProvisioningString} objects.
     * Input string are expected to be formatted as "standardApexResourceId-customApexResourceId".
     *
     * @param customStringsList The list of strings to deserialize.
     * @return A list of deserialized {@link CustomProvisioningString} objects.
     */
    public static List<CustomProvisioningString> deserializeCustomStrings(
            List<String> customStringsList) {
        List<CustomProvisioningString> provisioningList = new ArrayList<>();
        for (String customString : customStringsList) {
            String[] parts = customString.split("-");
            String standardStringPart = parts[0];
            String customStringPart = parts[1];
            CustomProvisioningString generatedCustomString = new CustomProvisioningString(
                    standardStringPart,
                    customStringPart
            );
            provisioningList.add(generatedCustomString);
        }
        return provisioningList;
    }
}
