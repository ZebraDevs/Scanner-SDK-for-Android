package com.zebra.scannercontrol.app.viewmodels;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.models.SplashScreenUiState;

import java.util.ArrayList;
import java.util.Arrays;

public class SplashScreenViewModel extends ViewModel {
    private static final int ANDROID_12_API = 31;
    private static final int ANDROID_13_API = 33;

    @NonNull
    public String[] getRequiredPermissionsForSdk(int sdkInt,
                                                 @NonNull String[] blePermissions,
                                                 @NonNull String[] android12BlePermissions,
                                                 @NonNull String[] android13BlePermissions) {
        if (sdkInt >= ANDROID_13_API) {
            return android13BlePermissions;
        }
        if (sdkInt >= ANDROID_12_API) {
            return android12BlePermissions;
        }
        return blePermissions;
    }

    @NonNull
    public SplashScreenUiState buildInitialUiState(@NonNull String[] requiredPermissions) {
        ArrayList<String> requiredPermissionsList = new ArrayList<>(Arrays.asList(requiredPermissions));
        return new SplashScreenUiState(requiredPermissionsList, requiredPermissionsList, 0);
    }

    @NonNull
    public SplashScreenUiState evaluatePermissionResult(@NonNull String[] requiredPermissions,
                                                        @NonNull PermissionEvaluator permissionEvaluator) {
        ArrayList<String> permissionsToRequest = new ArrayList<>();
        int deniedPermissionsCount = 0;

        for (String permission : requiredPermissions) {
            if (permissionEvaluator.shouldShowRationale(permission)) {
                permissionsToRequest.add(permission);
            } else if (!permissionEvaluator.hasPermission(permission)) {
                deniedPermissionsCount++;
            }
        }

        return new SplashScreenUiState(
                new ArrayList<>(Arrays.asList(requiredPermissions)),
                permissionsToRequest,
                deniedPermissionsCount);
    }

    public interface PermissionEvaluator {
        boolean shouldShowRationale(@NonNull String permission);
        boolean hasPermission(@NonNull String permission);
    }
}

