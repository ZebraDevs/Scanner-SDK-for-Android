package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;

import com.zebra.scannercontrol.app.helpers.model.Symbology;

import java.util.ArrayList;
import java.util.List;

public class SymbologiesUiState {
    private final int scannerId;
    @NonNull
    private final String scannerName;
    @NonNull
    private final ArrayList<Symbology> symbologies;
    private final boolean settingsFetched;
    private final boolean loading;
    private final boolean fetchOperationInProgress;

    public SymbologiesUiState(int scannerId,
                              @NonNull String scannerName,
                              @NonNull List<Symbology> symbologies,
                              boolean settingsFetched,
                              boolean loading,
                              boolean fetchOperationInProgress) {
        this.scannerId = scannerId;
        this.scannerName = scannerName;
        this.symbologies = copySymbologies(symbologies);
        this.settingsFetched = settingsFetched;
        this.loading = loading;
        this.fetchOperationInProgress = fetchOperationInProgress;
    }

    public int getScannerId() {
        return scannerId;
    }

    @NonNull
    public String getScannerName() {
        return scannerName;
    }

    @NonNull
    public ArrayList<Symbology> getSymbologies() {
        return copySymbologies(symbologies);
    }

    public boolean isSettingsFetched() {
        return settingsFetched;
    }

    public boolean isLoading() {
        return loading;
    }

    public boolean isFetchOperationInProgress() {
        return fetchOperationInProgress;
    }

    @NonNull
    public SymbologiesUiState withScannerContext(int scannerId, @NonNull String scannerName, @NonNull List<Symbology> symbologies) {
        return new SymbologiesUiState(scannerId, scannerName, symbologies, false, false, false);
    }

    @NonNull
    public SymbologiesUiState withLoading(boolean loading, boolean fetchOperationInProgress) {
        return new SymbologiesUiState(scannerId, scannerName, symbologies, settingsFetched, loading, fetchOperationInProgress);
    }

    @NonNull
    public SymbologiesUiState withSymbologies(@NonNull List<Symbology> symbologies, boolean settingsFetched) {
        return new SymbologiesUiState(scannerId, scannerName, symbologies, settingsFetched, loading, fetchOperationInProgress);
    }

    @NonNull
    public SymbologiesUiState withSymbologyEnabled(@NonNull String symbologyName, boolean enabled) {
        ArrayList<Symbology> updatedSymbologies = copySymbologies(symbologies);
        for (Symbology symbology : updatedSymbologies) {
            if (symbologyName.equals(symbology.getSymbologyName())) {
                symbology.setEnabled(enabled);
                break;
            }
        }
        return new SymbologiesUiState(scannerId, scannerName, updatedSymbologies, settingsFetched, loading, fetchOperationInProgress);
    }

    @NonNull
    private static ArrayList<Symbology> copySymbologies(@NonNull List<Symbology> source) {
        ArrayList<Symbology> copy = new ArrayList<>();
        for (Symbology symbology : source) {
            Symbology clonedSymbology = new Symbology(symbology.getSymbologyName(), symbology.getRmdAttributeID());
            clonedSymbology.setEnabled(symbology.isEnabled());
            clonedSymbology.setSupported(symbology.isSupported());
            copy.add(clonedSymbology);
        }
        return copy;
    }
}
