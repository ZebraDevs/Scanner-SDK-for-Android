package com.zebra.scannercontrol.app.models;

public class VirtualTetherSettingsUiState {
    private final int scannerId;

    public VirtualTetherSettingsUiState(int scannerId) {
        this.scannerId = scannerId;
    }

    public int getScannerId() {
        return scannerId;
    }

    public VirtualTetherSettingsUiState withScannerId(int scannerId) {
        return new VirtualTetherSettingsUiState(scannerId);
    }
}