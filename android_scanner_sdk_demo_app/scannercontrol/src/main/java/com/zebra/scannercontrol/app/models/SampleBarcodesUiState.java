package com.zebra.scannercontrol.app.models;

public class SampleBarcodesUiState {
    private final int scannerId;
    private final int barcodeResId;
    private final boolean upcChecked;
    private final boolean code128Checked;
    private final boolean dataMatrixChecked;

    public SampleBarcodesUiState(int scannerId,
                                 int barcodeResId,
                                 boolean upcChecked,
                                 boolean code128Checked,
                                 boolean dataMatrixChecked) {
        this.scannerId = scannerId;
        this.barcodeResId = barcodeResId;
        this.upcChecked = upcChecked;
        this.code128Checked = code128Checked;
        this.dataMatrixChecked = dataMatrixChecked;
    }

    public int getScannerId() {
        return scannerId;
    }

    public int getBarcodeResId() {
        return barcodeResId;
    }

    public boolean isUpcChecked() {
        return upcChecked;
    }

    public boolean isCode128Checked() {
        return code128Checked;
    }

    public boolean isDataMatrixChecked() {
        return dataMatrixChecked;
    }

    public SampleBarcodesUiState withScannerId(int scannerId) {
        return new SampleBarcodesUiState(scannerId, barcodeResId, upcChecked, code128Checked, dataMatrixChecked);
    }

    public SampleBarcodesUiState withSelection(int barcodeResId,
                                               boolean upcChecked,
                                               boolean code128Checked,
                                               boolean dataMatrixChecked) {
        return new SampleBarcodesUiState(scannerId, barcodeResId, upcChecked, code128Checked, dataMatrixChecked);
    }
}

