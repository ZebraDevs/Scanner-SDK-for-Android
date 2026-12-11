package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;

public class SettingsUiState {
    private final boolean autoDetectionEnabled;
    private final boolean autoConnectionEnabled;
    private final boolean autoReconnectEnabled;
    private final boolean bluetoothScannerDiscoveryEnabled;
    private final boolean notifyAvailableEnabled;
    private final boolean notifyActiveEnabled;
    private final boolean notifyBarcodeEnabled;
    private final boolean setFactoryDefaultsEnabled;
    private final boolean classicDeviceFiltrationEnabled;
    private final boolean throwExceptionsEnabled;
    private final boolean pairPopupRemoveEnabled;
    private final int communicationProtocolIndex;
    private final int logFormatIndex;
    @NonNull
    private final String bluetoothAddress;
    @NonNull
    private final String customSmsDir;

    public SettingsUiState(boolean autoDetectionEnabled,
                           boolean autoConnectionEnabled,
                           boolean autoReconnectEnabled,
                           boolean bluetoothScannerDiscoveryEnabled,
                           boolean notifyAvailableEnabled,
                           boolean notifyActiveEnabled,
                           boolean notifyBarcodeEnabled,
                           boolean setFactoryDefaultsEnabled,
                           boolean classicDeviceFiltrationEnabled,
                           boolean throwExceptionsEnabled,
                           boolean pairPopupRemoveEnabled,
                           int communicationProtocolIndex,
                           int logFormatIndex,
                           @NonNull String bluetoothAddress,
                           @NonNull String customSmsDir) {
        this.autoDetectionEnabled = autoDetectionEnabled;
        this.autoConnectionEnabled = autoConnectionEnabled;
        this.autoReconnectEnabled = autoReconnectEnabled;
        this.bluetoothScannerDiscoveryEnabled = bluetoothScannerDiscoveryEnabled;
        this.notifyAvailableEnabled = notifyAvailableEnabled;
        this.notifyActiveEnabled = notifyActiveEnabled;
        this.notifyBarcodeEnabled = notifyBarcodeEnabled;
        this.setFactoryDefaultsEnabled = setFactoryDefaultsEnabled;
        this.classicDeviceFiltrationEnabled = classicDeviceFiltrationEnabled;
        this.throwExceptionsEnabled = throwExceptionsEnabled;
        this.pairPopupRemoveEnabled = pairPopupRemoveEnabled;
        this.communicationProtocolIndex = communicationProtocolIndex;
        this.logFormatIndex = logFormatIndex;
        this.bluetoothAddress = bluetoothAddress;
        this.customSmsDir = customSmsDir;
    }

    public boolean isAutoDetectionEnabled() { return autoDetectionEnabled; }
    public boolean isAutoConnectionEnabled() { return autoConnectionEnabled; }
    public boolean isAutoReconnectEnabled() { return autoReconnectEnabled; }
    public boolean isBluetoothScannerDiscoveryEnabled() { return bluetoothScannerDiscoveryEnabled; }
    public boolean isNotifyAvailableEnabled() { return notifyAvailableEnabled; }
    public boolean isNotifyActiveEnabled() { return notifyActiveEnabled; }
    public boolean isNotifyBarcodeEnabled() { return notifyBarcodeEnabled; }
    public boolean isSetFactoryDefaultsEnabled() { return setFactoryDefaultsEnabled; }
    public boolean isClassicDeviceFiltrationEnabled() { return classicDeviceFiltrationEnabled; }
    public boolean isThrowExceptionsEnabled() { return throwExceptionsEnabled; }
    public boolean isPairPopupRemoveEnabled() { return pairPopupRemoveEnabled; }
    public int getCommunicationProtocolIndex() { return communicationProtocolIndex; }
    public int getLogFormatIndex() { return logFormatIndex; }
    @NonNull public String getBluetoothAddress() { return bluetoothAddress; }
    @NonNull public String getCustomSmsDir() { return customSmsDir; }
}

