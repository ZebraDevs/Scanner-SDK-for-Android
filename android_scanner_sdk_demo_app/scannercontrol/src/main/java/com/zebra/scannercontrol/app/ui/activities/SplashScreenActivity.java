package com.zebra.scannercontrol.app.ui.activities;

import static com.zebra.scannercontrol.app.helpers.Constants.PERMISSION_BLUETOOTH_ADVERTISE;
import static com.zebra.scannercontrol.app.helpers.Constants.PERMISSION_BLUETOOTH_CONNECT;
import static com.zebra.scannercontrol.app.helpers.Constants.PERMISSION_BLUETOOTH_SCAN;
import static com.zebra.scannercontrol.app.helpers.Constants.PERMISSION_POST_NOTIFICATIONS;
import static com.zebra.scannercontrol.app.helpers.Constants.SPLASH_DISPLAY_LENGTH_MS;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.work.WorkManager;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.databinding.ActivitySplashScreenBinding;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.SplashScreenUiState;
import com.zebra.scannercontrol.app.service.VirtualTetherAlarmService;
import com.zebra.scannercontrol.app.viewmodels.SplashScreenViewModel;

import java.util.ArrayList;


@SuppressLint("CustomSplashScreen")
public class SplashScreenActivity extends AppCompatActivity {

    private static final String[] BLE_PERMISSIONS = new String[]{
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
    };

    private static final String[] ANDROID_13_BLE_PERMISSIONS = new String[]{
            PERMISSION_BLUETOOTH_SCAN,
            PERMISSION_BLUETOOTH_CONNECT,
            PERMISSION_BLUETOOTH_ADVERTISE,
            PERMISSION_POST_NOTIFICATIONS
    };

    private static final String[] ANDROID_12_BLE_PERMISSIONS = new String[]{
            PERMISSION_BLUETOOTH_SCAN,
            PERMISSION_BLUETOOTH_CONNECT,
            PERMISSION_BLUETOOTH_ADVERTISE
    };

    private final Handler splashHandler = new Handler(Looper.getMainLooper());
    private final Runnable launchHomeRunnable = this::launchHomeActivity;

    private ArrayList<String> permissionsList;
    private AlertDialog alertDialog;
    private SplashScreenViewModel viewModel;
    private ActivitySplashScreenBinding binding;

    private final ActivityResultLauncher<String[]> permissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> handlePermissionResult(getRequiredPermissions()));

    /**
     * Initializes the splash screen and starts the permission request flow.
     */
    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        binding = ActivitySplashScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(SplashScreenViewModel.class);
        UIEnhancer.configureOrientation(this);
        // If the app is manually closed by the user, the VirtualTetherAlarmService has been stopped by this call.
        stopVirtualAlarmService();

        SplashScreenUiState uiState = viewModel.buildInitialUiState(getRequiredPermissions());
        permissionsList = uiState.getPermissionsToRequest();
        askForPermissions(permissionsList);
    }

    /**
     * Delays briefly before launching the home screen.
     */
    public void initSplash() {
        splashHandler.removeCallbacks(launchHomeRunnable);
        splashHandler.postDelayed(launchHomeRunnable, SPLASH_DISPLAY_LENGTH_MS);
    }

    private void launchHomeActivity() {
        Intent mainIntent = new Intent(this, HomeActivity.class);
        startActivity(mainIntent);
        finish();
    }

    /**
     * Returns the permission set required for the current Android version.
     */
    private String[] getRequiredPermissions() {
        return viewModel.getRequiredPermissionsForSdk(
                Build.VERSION.SDK_INT,
                BLE_PERMISSIONS,
                ANDROID_12_BLE_PERMISSIONS,
                ANDROID_13_BLE_PERMISSIONS);
    }

    /**
     * Evaluates the permission results and routes to the next required action.
     */
    private void handlePermissionResult(@NonNull String[] requiredPermissions) {
        SplashScreenUiState uiState = viewModel.evaluatePermissionResult(requiredPermissions,
                new SplashScreenViewModel.PermissionEvaluator() {
                    @Override
                    public boolean shouldShowRationale(@NonNull String permission) {
                        return shouldShowPermissionRationale(permission);
                    }

                    @Override
                    public boolean hasPermission(@NonNull String permission) {
                        return SplashScreenActivity.this.hasPermission(SplashScreenActivity.this, permission);
                    }
                });

        permissionsList = uiState.getPermissionsToRequest();

        if (uiState.shouldRequestPermissionsAgain()) {
            // Some permissions are denied and can be asked again.
            askForPermissions(permissionsList);
        } else if (uiState.shouldShowPermissionDialog()) {
            // Show alert dialog.
            showPermissionDialog();
        } else if (uiState.shouldLaunchHome()) {
            // All permissions granted.
            initSplash();
        }
    }

    /**
     * Returns whether the app should explain why a permission is needed.
     */
    private boolean shouldShowPermissionRationale(String permission) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && shouldShowRequestPermissionRationale(permission);
    }

    /**
     * Requests the remaining runtime permissions through the launcher.
     * @param permissionsList list of permissions to request
     */
    private void askForPermissions(@NonNull ArrayList<String> permissionsList) {
        String[] newPermissionStr = permissionsList.toArray(new String[0]);
        if (newPermissionStr.length > 0) {
            permissionsLauncher.launch(newPermissionStr);
        } else {
            showPermissionDialog();
        }
    }


    /**
     * Shows a dialog that sends the user to app settings after denial.
     */
    private void showPermissionDialog() {
        if (alertDialog == null) {
            alertDialog = new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.settings_title))
                    .setCancelable(false)
                    .setMessage(getString(R.string.settings_message))
                    .setPositiveButton(R.string.settings_action, (dialog, which) -> {
                        openAppSettings();
                        dialog.dismiss();
                    })
                    .create();
        }

        if (!alertDialog.isShowing()) {
            alertDialog.show();
        }
    }

    /**
     * Opens the application details screen in system settings.
     */
    public void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }

    /**
     * Returns whether the given permission is currently granted.
     * @param context context used to check permission state
     * @param permissionStr permission to verify
     * @return true when the permission is granted
     */
    private boolean hasPermission(Context context, String permissionStr) {
        return ContextCompat.checkSelfPermission(context, permissionStr) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Stops the VirtualTetherAlarmService when the app restarts.
     */
    private void stopVirtualAlarmService() {
        VirtualTetherAlarmService.stop(this);
    }

    @Override
    protected void onDestroy() {
        splashHandler.removeCallbacks(launchHomeRunnable);
        if (alertDialog != null && alertDialog.isShowing()) {
            alertDialog.dismiss();
        }
        super.onDestroy();
    }

}
