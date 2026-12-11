package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.zebra.scannercontrol.app.helpers.model.SSASymbologyType;

import java.util.ArrayList;
import java.util.List;

public class SsaSetSymbologyUiState {
    private final int scannerId;
    @NonNull
    private final ArrayList<SSASymbologyType> supportedSymbologies;
    private final boolean enableButtonEnabled;
    @NonNull
    private final String selectScannerText;
    @Nullable
    private final SSASymbologyType selectedSymbology;

    public SsaSetSymbologyUiState(int scannerId,
                                  @NonNull List<SSASymbologyType> supportedSymbologies,
                                  boolean enableButtonEnabled,
                                  @NonNull String selectScannerText,
                                  @Nullable SSASymbologyType selectedSymbology) {
        this.scannerId = scannerId;
        this.supportedSymbologies = new ArrayList<>(supportedSymbologies);
        this.enableButtonEnabled = enableButtonEnabled;
        this.selectScannerText = selectScannerText;
        this.selectedSymbology = selectedSymbology;
    }

    public int getScannerId() {
        return scannerId;
    }

    @NonNull
    public ArrayList<SSASymbologyType> getSupportedSymbologies() {
        return new ArrayList<>(supportedSymbologies);
    }

    public boolean isEnableButtonEnabled() {
        return enableButtonEnabled;
    }

    @NonNull
    public String getSelectScannerText() {
        return selectScannerText;
    }

    @Nullable
    public SSASymbologyType getSelectedSymbology() {
        return selectedSymbology;
    }

    public SsaSetSymbologyUiState withScannerId(int scannerId) {
        return new SsaSetSymbologyUiState(scannerId, supportedSymbologies, enableButtonEnabled, selectScannerText, selectedSymbology);
    }

    public SsaSetSymbologyUiState withSupportedSymbologies(@NonNull List<SSASymbologyType> supportedSymbologies) {
        return new SsaSetSymbologyUiState(scannerId, supportedSymbologies, enableButtonEnabled, selectScannerText, selectedSymbology);
    }

    public SsaSetSymbologyUiState withSelection(boolean enableButtonEnabled,
                                                @NonNull String selectScannerText,
                                                @Nullable SSASymbologyType selectedSymbology) {
        return new SsaSetSymbologyUiState(scannerId, supportedSymbologies, enableButtonEnabled, selectScannerText, selectedSymbology);
    }
}

