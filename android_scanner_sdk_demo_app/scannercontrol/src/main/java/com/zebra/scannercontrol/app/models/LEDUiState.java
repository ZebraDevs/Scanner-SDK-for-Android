package com.zebra.scannercontrol.app.models;

import androidx.annotation.Nullable;

public class LEDUiState {
    private final int scannerId;
    @Nullable
    private final String scannerName;
    private final boolean amberAndRedRowsEnabled;

    public LEDUiState(int scannerId, @Nullable String scannerName, boolean amberAndRedRowsEnabled) {
        this.scannerId = scannerId;
        this.scannerName = scannerName;
        this.amberAndRedRowsEnabled = amberAndRedRowsEnabled;
    }

    public int getScannerId() {
        return scannerId;
    }

    @Nullable
    public String getScannerName() {
        return scannerName;
    }

    public boolean isAmberAndRedRowsEnabled() {
        return amberAndRedRowsEnabled;
    }

    public LEDUiState withScannerId(int scannerId) {
        return new LEDUiState(scannerId, scannerName, amberAndRedRowsEnabled);
    }

    public LEDUiState withScannerName(@Nullable String scannerName) {
        return new LEDUiState(scannerId, scannerName, amberAndRedRowsEnabled);
    }

    public LEDUiState withAmberAndRedRowsEnabled(boolean amberAndRedRowsEnabled) {
        return new LEDUiState(scannerId, scannerName, amberAndRedRowsEnabled);
    }
}

