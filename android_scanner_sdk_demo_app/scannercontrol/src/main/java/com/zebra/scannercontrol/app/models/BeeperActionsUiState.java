package com.zebra.scannercontrol.app.models;

import androidx.annotation.Nullable;

public class BeeperActionsUiState {
    private final int scannerId;
    @Nullable
    private final String scannerName;
    private final int selectedActionIndex;
    private final int beeperVolumeProgress;

    public BeeperActionsUiState(int scannerId,
                                @Nullable String scannerName,
                                int selectedActionIndex,
                                int beeperVolumeProgress) {
        this.scannerId = scannerId;
        this.scannerName = scannerName;
        this.selectedActionIndex = selectedActionIndex;
        this.beeperVolumeProgress = beeperVolumeProgress;
    }

    public int getScannerId() {
        return scannerId;
    }

    @Nullable
    public String getScannerName() {
        return scannerName;
    }

    public int getSelectedActionIndex() {
        return selectedActionIndex;
    }

    public int getBeeperVolumeProgress() {
        return beeperVolumeProgress;
    }

    public BeeperActionsUiState withSelectedActionIndex(int selectedActionIndex) {
        return new BeeperActionsUiState(scannerId, scannerName, selectedActionIndex, beeperVolumeProgress);
    }

    public BeeperActionsUiState withBeeperVolumeProgress(int beeperVolumeProgress) {
        return new BeeperActionsUiState(scannerId, scannerName, selectedActionIndex, beeperVolumeProgress);
    }
}

