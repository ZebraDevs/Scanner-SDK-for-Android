package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;

public class IntelligentImageCaptureUiState {
    private final int scannerId;
    @NonNull
    private final String barcodeDataText;
    @NonNull
    private final String barcodeTypeText;
    @NonNull
    private final String isoDataText;

    public IntelligentImageCaptureUiState(int scannerId,
                                          @NonNull String barcodeDataText,
                                          @NonNull String barcodeTypeText,
                                          @NonNull String isoDataText) {
        this.scannerId = scannerId;
        this.barcodeDataText = barcodeDataText;
        this.barcodeTypeText = barcodeTypeText;
        this.isoDataText = isoDataText;
    }

    public int getScannerId() {
        return scannerId;
    }

    @NonNull
    public String getBarcodeDataText() {
        return barcodeDataText;
    }

    @NonNull
    public String getBarcodeTypeText() {
        return barcodeTypeText;
    }

    @NonNull
    public String getIsoDataText() {
        return isoDataText;
    }

    public IntelligentImageCaptureUiState withScannerId(int scannerId) {
        return new IntelligentImageCaptureUiState(scannerId, barcodeDataText, barcodeTypeText, isoDataText);
    }

    public IntelligentImageCaptureUiState withBarcodeDataText(@NonNull String barcodeDataText) {
        return new IntelligentImageCaptureUiState(scannerId, barcodeDataText, barcodeTypeText, isoDataText);
    }

    public IntelligentImageCaptureUiState withBarcodeTypeText(@NonNull String barcodeTypeText) {
        return new IntelligentImageCaptureUiState(scannerId, barcodeDataText, barcodeTypeText, isoDataText);
    }

    public IntelligentImageCaptureUiState withIsoDataText(@NonNull String isoDataText) {
        return new IntelligentImageCaptureUiState(scannerId, barcodeDataText, barcodeTypeText, isoDataText);
    }
}

