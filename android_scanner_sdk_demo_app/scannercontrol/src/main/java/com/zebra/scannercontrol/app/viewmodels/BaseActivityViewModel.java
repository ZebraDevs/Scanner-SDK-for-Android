package com.zebra.scannercontrol.app.viewmodels;

import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.core.AppStateManager;

public class BaseActivityViewModel extends ViewModel {

    public int buildNotificationsMask() {
        int notificationsMask = 0;
        if (AppStateManager.getInstance().getAppSettings().isEventAvailableEnabled()) {
            notificationsMask |= DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SCANNER_APPEARANCE.value
                    | DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SCANNER_DISAPPEARANCE.value;
        }
        if (AppStateManager.getInstance().getAppSettings().isEventActiveEnabled()) {
            notificationsMask |= DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SESSION_ESTABLISHMENT.value
                    | DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SESSION_TERMINATION.value;
        }
        if (AppStateManager.getInstance().getAppSettings().isEventBarcodeEnabled()) {
            notificationsMask |= DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_BARCODE.value;
        }
        if (AppStateManager.getInstance().getAppSettings().isEventImageEnabled()) {
            notificationsMask |= DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_IMAGE.value;
        }
        if (AppStateManager.getInstance().getAppSettings().isEventVideoEnabled()) {
            notificationsMask |= DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_VIDEO.value;
        }
        if (AppStateManager.getInstance().getAppSettings().isEventBinaryDataEnabled()) {
            notificationsMask |= DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_BINARY_DATA.value;
        }
        return notificationsMask;
    }

    public boolean shouldHandleVirtualTetherHostAlarm(boolean scannerDisconnectedIntention,
                                                      int currentConnectedScannerId,
                                                      boolean firmwareRebootStatus) {
        return !scannerDisconnectedIntention
                && currentConnectedScannerId != AppStateManager.SCANNER_ID_NONE
                && !firmwareRebootStatus;
    }

    public boolean isCurrentScannerAvailable(int currentScannerId, int scannerId) {
        return currentScannerId == scannerId;
    }
}

