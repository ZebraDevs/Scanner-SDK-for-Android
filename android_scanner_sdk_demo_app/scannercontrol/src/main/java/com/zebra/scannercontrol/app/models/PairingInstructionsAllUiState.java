package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;

public class PairingInstructionsAllUiState {
    @NonNull
    private final String barcodeData;
    private final int barcodeWidth;
    private final int barcodeHeight;

    public PairingInstructionsAllUiState(@NonNull String barcodeData, int barcodeWidth, int barcodeHeight) {
        this.barcodeData = barcodeData;
        this.barcodeWidth = barcodeWidth;
        this.barcodeHeight = barcodeHeight;
    }

    @NonNull
    public String getBarcodeData() {
        return barcodeData;
    }

    public int getBarcodeWidth() {
        return barcodeWidth;
    }

    public int getBarcodeHeight() {
        return barcodeHeight;
    }
}

