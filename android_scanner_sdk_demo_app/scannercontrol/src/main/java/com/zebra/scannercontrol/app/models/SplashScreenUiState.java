package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class SplashScreenUiState {
    @NonNull
    private final ArrayList<String> requiredPermissions;
    @NonNull
    private final ArrayList<String> permissionsToRequest;
    private final int deniedPermissionsCount;

    public SplashScreenUiState(@NonNull List<String> requiredPermissions,
                               @NonNull List<String> permissionsToRequest,
                               int deniedPermissionsCount) {
        this.requiredPermissions = new ArrayList<>(requiredPermissions);
        this.permissionsToRequest = new ArrayList<>(permissionsToRequest);
        this.deniedPermissionsCount = deniedPermissionsCount;
    }

    @NonNull
    public ArrayList<String> getRequiredPermissions() {
        return new ArrayList<>(requiredPermissions);
    }

    @NonNull
    public ArrayList<String> getPermissionsToRequest() {
        return new ArrayList<>(permissionsToRequest);
    }

    public int getDeniedPermissionsCount() {
        return deniedPermissionsCount;
    }

    public boolean shouldRequestPermissionsAgain() {
        return !permissionsToRequest.isEmpty();
    }

    public boolean shouldShowPermissionDialog() {
        return permissionsToRequest.isEmpty() && deniedPermissionsCount > 0;
    }

    public boolean shouldLaunchHome() {
        return permissionsToRequest.isEmpty() && deniedPermissionsCount == 0;
    }
}

