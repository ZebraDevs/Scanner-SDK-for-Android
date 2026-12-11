package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;

import com.zebra.scannercontrol.DCSScannerInfo;

import java.util.ArrayList;
import java.util.List;

public class FindCabledScannerUiState {
    @NonNull
    private final ArrayList<DCSScannerInfo> snapiScanners;

    public FindCabledScannerUiState(@NonNull List<DCSScannerInfo> snapiScanners) {
        this.snapiScanners = new ArrayList<>(snapiScanners);
    }

    @NonNull
    public ArrayList<DCSScannerInfo> getSnapiScanners() {
        return new ArrayList<>(snapiScanners);
    }

    public FindCabledScannerUiState withSnapiScanners(@NonNull List<DCSScannerInfo> snapiScanners) {
        return new FindCabledScannerUiState(snapiScanners);
    }
}

