package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;

public class AboutUiState {
    private final String appName;
    private final String versionName;
    private final String sdkVersion;

    public AboutUiState(@NonNull String appName, @NonNull String versionName, @NonNull String sdkVersion) {
        this.appName = appName;
        this.versionName = versionName;
        this.sdkVersion = sdkVersion;
    }

    @NonNull
    public String getAppName() {
        return appName;
    }

    @NonNull
    public String getVersionName() {
        return versionName;
    }

    @NonNull
    public String getSdkVersion() {
        return sdkVersion;
    }
}

