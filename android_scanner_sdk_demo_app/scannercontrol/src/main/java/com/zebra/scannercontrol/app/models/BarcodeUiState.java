package com.zebra.scannercontrol.app.models;

import androidx.annotation.Nullable;

import com.zebra.scannercontrol.app.helpers.model.Barcode;

import java.util.ArrayList;
import java.util.List;

public class BarcodeUiState {
    @Nullable
    private final ArrayList<Barcode> barcodes;
    private final boolean clearButtonEnabled;

    public BarcodeUiState(@Nullable ArrayList<Barcode> barcodes, boolean clearButtonEnabled) {
        this.barcodes = barcodes;
        this.clearButtonEnabled = clearButtonEnabled;
    }

    @Nullable
    public List<Barcode> getBarcodes() {
        return barcodes;
    }

    public boolean isClearButtonEnabled() {
        return clearButtonEnabled;
    }
}