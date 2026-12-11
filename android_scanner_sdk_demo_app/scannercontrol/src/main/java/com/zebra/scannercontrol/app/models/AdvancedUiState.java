package com.zebra.scannercontrol.app.models;

public class AdvancedUiState {
    private final boolean virtualTetherSupported;
    private final boolean imageVideoEnabled;
    private final boolean handlingIntent;

    public AdvancedUiState(boolean virtualTetherSupported,
                           boolean imageVideoEnabled,
                           boolean handlingIntent) {
        this.virtualTetherSupported = virtualTetherSupported;
        this.imageVideoEnabled = imageVideoEnabled;
        this.handlingIntent = handlingIntent;
    }

    public boolean isVirtualTetherSupported() {
        return virtualTetherSupported;
    }

    public boolean isImageVideoEnabled() {
        return imageVideoEnabled;
    }

    public boolean isHandlingIntent() {
        return handlingIntent;
    }
}