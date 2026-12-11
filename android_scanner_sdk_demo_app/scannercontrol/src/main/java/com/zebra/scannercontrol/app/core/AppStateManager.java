package com.zebra.scannercontrol.app.core;

import android.app.Application;
import android.os.Handler;

import com.zebra.scannercontrol.SDKHandler;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * AppStateManager - Coordinates scanner and app settings state repositories.
 * Provides unified access to all application state (MVVM-friendly).
 * Singleton pattern for backward compatibility with static usage.
 */
public class AppStateManager extends Application {

    private static volatile AppStateManager instance;
    public static volatile SDKHandler sdkHandler;
    public static volatile Handler globalMsgHandler;
    public static volatile ScannerAppEngine scannerAppEngine;

    public static final String DEVICE_NAME = "device_name";
    public static final String TOAST = "toast";
    public static final int SCANNER_ID_NONE = ScannerStateRepository.SCANNER_ID_NONE;

    private final ScannerStateRepository scannerState;
    private final AppSettingsRepository appSettings;
    private final List<ScannerAppEngine.IScannerAppEngineDevListDelegate> devListDelegates;

    public AppStateManager() {
        this.scannerState = new ScannerStateRepository();
        this.appSettings = new AppSettingsRepository();
        this.devListDelegates = new CopyOnWriteArrayList<>();
    }

    public static synchronized AppStateManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("AppStateManager is not initialized. Ensure the application is started before requesting the singleton instance.");
        }
        return instance;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        LifecycleCallbacksInSca.init(this);
    }

    /**
     * Get scanner state repository for direct access in ViewModels.
     */
    public ScannerStateRepository getScannerState() {
        return scannerState;
    }

    /**
     * Get app settings repository for direct access in ViewModels.
     */
    public AppSettingsRepository getAppSettings() {
        return appSettings;
    }

    /**
     * Get device list delegates.
     */
    public List<ScannerAppEngine.IScannerAppEngineDevListDelegate> getDevListDelegates() {
        return devListDelegates;
    }

    public boolean getAnyScannerConnectedStatus() {
        return scannerState.isAnyScannerConnected();
    }

    public void setAnyScannerConnectedStatus(boolean connected) {
        scannerState.setAnyScannerConnected(connected);
    }

    public boolean getScannerDisconnectedIntention() {
        return scannerState.isScannerIntentionallyDisconnected();
    }

    public void setScannerDisconnectedIntention(boolean disconnected) {
        scannerState.setScannerIntentionallyDisconnected(disconnected);
    }

    /**
     * Reset all state (used when resetting application).
     */
    public synchronized void resetAllState() {
        scannerState.reset();
        appSettings.reset();
        devListDelegates.clear();
    }
}
