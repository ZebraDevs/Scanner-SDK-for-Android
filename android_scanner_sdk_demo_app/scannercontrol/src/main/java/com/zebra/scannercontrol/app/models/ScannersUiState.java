package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;

import com.zebra.scannercontrol.app.helpers.model.AvailableScanner;

import java.util.ArrayList;
import java.util.List;

public class ScannersUiState {
    @NonNull
    private final ArrayList<AvailableScanner> lastConnectedScanners;
    @NonNull
    private final ArrayList<AvailableScanner> availableScanners;
    private final boolean enableLastScannerConnection;
    private final boolean showNoScannersMessage;
    private final boolean showLastConnectedSection;
    @NonNull
    private final String lastConnectedScannerTitle;

    public ScannersUiState(@NonNull List<AvailableScanner> lastConnectedScanners,
                           @NonNull List<AvailableScanner> availableScanners,
                           boolean enableLastScannerConnection,
                           boolean showNoScannersMessage,
                           boolean showLastConnectedSection,
                           @NonNull String lastConnectedScannerTitle) {
        this.lastConnectedScanners = new ArrayList<>(lastConnectedScanners);
        this.availableScanners = new ArrayList<>(availableScanners);
        this.enableLastScannerConnection = enableLastScannerConnection;
        this.showNoScannersMessage = showNoScannersMessage;
        this.showLastConnectedSection = showLastConnectedSection;
        this.lastConnectedScannerTitle = lastConnectedScannerTitle;
    }

    @NonNull
    public ArrayList<AvailableScanner> getLastConnectedScanners() {
        return new ArrayList<>(lastConnectedScanners);
    }

    @NonNull
    public ArrayList<AvailableScanner> getAvailableScanners() {
        return new ArrayList<>(availableScanners);
    }

    public boolean isEnableLastScannerConnection() {
        return enableLastScannerConnection;
    }

    public boolean isShowNoScannersMessage() {
        return showNoScannersMessage;
    }

    public boolean isShowLastConnectedSection() {
        return showLastConnectedSection;
    }

    @NonNull
    public String getLastConnectedScannerTitle() {
        return lastConnectedScannerTitle;
    }
}

