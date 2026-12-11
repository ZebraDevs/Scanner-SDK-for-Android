package com.zebra.scannercontrol.app.models;

public class SettingsFragmentUiState {
    private final boolean picklistEnabled;
    private final int picklistRawValue;
    private final boolean vibrationAvailable;

    public SettingsFragmentUiState(boolean picklistEnabled,
                                   int picklistRawValue,
                                   boolean vibrationAvailable) {
        this.picklistEnabled = picklistEnabled;
        this.picklistRawValue = picklistRawValue;
        this.vibrationAvailable = vibrationAvailable;
    }

    public boolean isPicklistEnabled() {
        return picklistEnabled;
    }

    public int getPicklistRawValue() {
        return picklistRawValue;
    }

    public boolean isVibrationAvailable() {
        return vibrationAvailable;
    }
}