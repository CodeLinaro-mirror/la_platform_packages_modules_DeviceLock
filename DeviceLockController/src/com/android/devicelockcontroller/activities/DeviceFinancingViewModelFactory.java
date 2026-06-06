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
package com.android.devicelockcontroller.activities;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.android.devicelockcontroller.activities.util.StringResolverUtils;

/**
 * A {@link ViewModelProvider.Factory} for creating {@link ViewModel} instances used in device
 * financing activities.
 *
 * <p>This factory is necessary because our ViewModels, such as {@link
 * DeviceFinancingProvisionInfoViewModel}, require dependencies (like {@link StringResolverUtils})
 * that are not available through a default no-argument constructor. The {@link ViewModelProvider}
 * uses this factory to instantiate ViewModels, allowing us to inject the necessary dependencies,
 * ensuring that the ViewModel is properly initialized with an application-scoped context for {@link
 * StringResolverUtils}.
 */
public class DeviceFinancingViewModelFactory implements ViewModelProvider.Factory {

    private final StringResolverUtils mStringResolver;

    public DeviceFinancingViewModelFactory(@NonNull Context context) {
        Context appContext = context.getApplicationContext();
        mStringResolver = StringResolverUtils.getInstance(appContext);
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(DeviceFinancingProvisionInfoViewModel.class)) {
            return (T) new DeviceFinancingProvisionInfoViewModel(mStringResolver);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
