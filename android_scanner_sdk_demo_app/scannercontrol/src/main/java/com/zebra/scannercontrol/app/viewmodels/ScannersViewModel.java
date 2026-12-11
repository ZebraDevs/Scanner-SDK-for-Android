package com.zebra.scannercontrol.app.viewmodels;

import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.app.helpers.model.AvailableScanner;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.ScannersUiState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ScannersViewModel - Pure MVVM ViewModel for scanner list management.
 *
 * Pure MVVM Design:
 * - LiveData for reactive scanner list updates
 * - Single source of truth through MutableLiveData
 * - Reactive: Adapter observes and updates UI automatically
 */
public class ScannersViewModel extends ViewModel {
    private static final String TITLE_LAST_CONNECTED_SCANNER = "Last Connected Scanner";
    private static final String TITLE_CURRENTLY_CONNECTED_SCANNER = "Currently Connected Scanner";

    @Nullable
    private ScannersUiState uiState;
    private boolean launchFromFcs;

    // LiveData sources for pure MVVM
    private final MutableLiveData<List<AvailableScanner>> availableScanners = new MutableLiveData<>();
    private final MutableLiveData<List<AvailableScanner>> lastConnectedScanners = new MutableLiveData<>();

    public void loadLaunchState(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        launchFromFcs = intent.getBooleanExtra(Constants.LAUNCH_FROM_FCS, false);
    }

    public boolean isLaunchFromFcs() {
        return launchFromFcs;
    }

    // ========== LiveData Access (for observers) ==========

    /**
     * Get available scanners as LiveData for reactive observation
     */
    @NonNull
    public LiveData<List<AvailableScanner>> getAvailableScanners() {
        return availableScanners;
    }

    /**
     * Get last connected scanners as LiveData for reactive observation
     */
    @NonNull
    public LiveData<List<AvailableScanner>> getLastConnectedScanners() {
        return lastConnectedScanners;
    }

    // ========== LiveData Mutations (reactive) ==========

    /**
     * Update available scanners list - triggers LiveData update -> Adapter observes -> UI updates
     */
    public void updateAvailableScanners(@NonNull List<AvailableScanner> newScanners) {
        availableScanners.setValue(new ArrayList<>(newScanners));
    }

    /**
     * Update last connected scanners list - triggers LiveData update -> Adapter observes -> UI updates
     */
    public void updateLastConnectedScanners(@NonNull List<AvailableScanner> newScanners) {
        lastConnectedScanners.setValue(new ArrayList<>(newScanners));
    }

    @NonNull
    public ScannersUiState getUiState() {
        if (uiState == null) {
            uiState = new ScannersUiState(new ArrayList<>(), new ArrayList<>(), false, true, false, TITLE_LAST_CONNECTED_SCANNER);
        }
        return uiState;
    }

    public void refreshScannerLists(@NonNull List<DCSScannerInfo> actualScanners,
                                    @Nullable DCSScannerInfo lastConnectedScanner,
                                    @Nullable DCSScannerInfo currentConnectedScanner) {
        ArrayList<AvailableScanner> newAvailableScanners = new ArrayList<>();
        ArrayList<AvailableScanner> newLastConnectedScanners = new ArrayList<>();
        boolean enableLastScannerConnection = false;
        String lastConnectedScannerTitle = TITLE_LAST_CONNECTED_SCANNER;

        if (lastConnectedScanner != null) {
            newLastConnectedScanners.add(new AvailableScanner(
                    lastConnectedScanner.getScannerID(),
                    lastConnectedScanner.getScannerName(),
                    lastConnectedScanner.getScannerHWSerialNumber(),
                    false,
                    lastConnectedScanner.isAutoCommunicationSessionReestablishment(),
                    lastConnectedScanner.getConnectionType()));
        }

        for (DCSScannerInfo device : actualScanners) {
            if (device.isActive()) {
                AvailableScanner availableScanner = new AvailableScanner(
                        device.getScannerID(),
                        device.getScannerName(),
                        device.getScannerHWSerialNumber(),
                        true,
                        device.isAutoCommunicationSessionReestablishment(),
                        device.getConnectionType());
                availableScanner.setIsConnectable(true);
                newLastConnectedScanners.clear();
                newLastConnectedScanners.add(availableScanner);
                enableLastScannerConnection = true;
            } else {
                AvailableScanner availableScanner = new AvailableScanner(
                        device.getScannerID(),
                        device.getScannerName(),
                        device.getScannerHWSerialNumber(),
                        false,
                        device.isAutoCommunicationSessionReestablishment(),
                        device.getConnectionType());
                availableScanner.setIsConnectable(true);
                if (!newAvailableScanners.contains(availableScanner)) {
                    newAvailableScanners.add(availableScanner);
                }
            }
        }

        Collections.sort(newAvailableScanners);

        AvailableScanner currentConnectedScannerX = null;
        if (lastConnectedScanner != null) {
            AvailableScanner resolvedLastConnected = null;
            for (AvailableScanner scanner : newAvailableScanners) {
                if (scanner.getScannerId() == lastConnectedScanner.getScannerID()) {
                    resolvedLastConnected = scanner;
                    scanner.setIsConnectable(true);
                    newLastConnectedScanners.clear();
                    newLastConnectedScanners.add(scanner);
                    enableLastScannerConnection = true;
                    break;
                }

                if (currentConnectedScanner != null
                        && currentConnectedScanner.getScannerHWSerialNumber() != null
                        && currentConnectedScanner.getScannerHWSerialNumber().equals(scanner.getScannerAddress())) {
                    currentConnectedScannerX = scanner;
                }
            }
            if (resolvedLastConnected != null) {
                newAvailableScanners.remove(resolvedLastConnected);
            }
        }

        if (currentConnectedScannerX != null) {
            newAvailableScanners.remove(currentConnectedScannerX);
        }

        if (!newLastConnectedScanners.isEmpty() && newLastConnectedScanners.get(0).isConnected()) {
            lastConnectedScannerTitle = TITLE_CURRENTLY_CONNECTED_SCANNER;
        }

        boolean showNoScannersMessage = newAvailableScanners.isEmpty() && newLastConnectedScanners.isEmpty();
        boolean showLastConnectedSection = !newLastConnectedScanners.isEmpty();

        uiState = new ScannersUiState(
                newLastConnectedScanners,
                newAvailableScanners,
                enableLastScannerConnection,
                showNoScannersMessage,
                showLastConnectedSection,
                lastConnectedScannerTitle);

        // Pure MVVM: Update LiveData to trigger adapter observers
        updateAvailableScanners(newAvailableScanners);
        updateLastConnectedScanners(newLastConnectedScanners);
    }

    public boolean shouldLaunchConnectedScannerOnEvent(int eventWhat) {
        return eventWhat == 2;
    }

    public boolean shouldOpenActiveScannerOnBack(boolean anyScannerConnected) {
        return anyScannerConnected;
    }
}

