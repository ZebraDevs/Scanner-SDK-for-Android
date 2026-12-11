package com.zebra.scannercontrol.app.viewmodels;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.NotificationsUiState;

public class NotificationsViewModel extends AndroidViewModel {

    public NotificationsViewModel(@NonNull android.app.Application application) {
        super(application);
    }

    @NonNull
    public NotificationsUiState getSavedSettings() {
        return new NotificationsUiState(
                AppStateManager.getInstance().getAppSettings().isNotificationAvailableEnabled(),
                AppStateManager.getInstance().getAppSettings().isNotificationActiveEnabled(),
                AppStateManager.getInstance().getAppSettings().isNotificationBarcodeEnabled(),
                AppStateManager.getInstance().getAppSettings().isNotificationImageEnabled(),
                AppStateManager.getInstance().getAppSettings().isNotificationVideoEnabled());
    }

    public void saveSettings(@NonNull NotificationsUiState uiState) {
        SharedPreferences.Editor settingsEditor =
                getApplication().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE).edit();
        settingsEditor.putBoolean(Constants.PREF_NOTIFY_AVAILABLE, uiState.isAvailableScanner());
        settingsEditor.putBoolean(Constants.PREF_NOTIFY_ACTIVE, uiState.isActiveScanner());
        settingsEditor.putBoolean(Constants.PREF_NOTIFY_BARCODE, uiState.isBarcodeEvent());
        settingsEditor.putBoolean(Constants.PREF_NOTIFY_IMAGE, uiState.isImageEvent());
        settingsEditor.putBoolean(Constants.PREF_NOTIFY_VIDEO, uiState.isVideoEvent());
        settingsEditor.apply();
    }
}