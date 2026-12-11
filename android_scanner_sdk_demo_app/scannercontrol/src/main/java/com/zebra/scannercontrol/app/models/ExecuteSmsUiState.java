package com.zebra.scannercontrol.app.models;

import androidx.annotation.Nullable;

public class ExecuteSmsUiState {
    private final int scannerId;
    private final int communicationMode;
    @Nullable
    private final String connectionMode;
    @Nullable
    private final String currentFirmware;
    @Nullable
    private final String dom;
    @Nullable
    private final String modelNumber;
    @Nullable
    private final String serialNumber;
    @Nullable
    private final String configName;

    public ExecuteSmsUiState(int scannerId,
                             int communicationMode,
                             @Nullable String connectionMode,
                             @Nullable String currentFirmware,
                             @Nullable String dom,
                             @Nullable String modelNumber,
                             @Nullable String serialNumber,
                             @Nullable String configName) {
        this.scannerId = scannerId;
        this.communicationMode = communicationMode;
        this.connectionMode = connectionMode;
        this.currentFirmware = currentFirmware;
        this.dom = dom;
        this.modelNumber = modelNumber;
        this.serialNumber = serialNumber;
        this.configName = configName;
    }

    public int getScannerId() {
        return scannerId;
    }

    public int getCommunicationMode() {
        return communicationMode;
    }

    @Nullable
    public String getConnectionMode() {
        return connectionMode;
    }

    @Nullable
    public String getCurrentFirmware() {
        return currentFirmware;
    }

    @Nullable
    public String getDom() {
        return dom;
    }

    @Nullable
    public String getModelNumber() {
        return modelNumber;
    }

    @Nullable
    public String getSerialNumber() {
        return serialNumber;
    }

    @Nullable
    public String getConfigName() {
        return configName;
    }

    public ExecuteSmsUiState withScannerId(int scannerId) {
        return new ExecuteSmsUiState(scannerId, communicationMode, connectionMode, currentFirmware, dom, modelNumber, serialNumber, configName);
    }

    public ExecuteSmsUiState withCommunicationMode(int communicationMode) {
        return new ExecuteSmsUiState(scannerId, communicationMode, connectionMode, currentFirmware, dom, modelNumber, serialNumber, configName);
    }

    public ExecuteSmsUiState withConnectionMode(@Nullable String connectionMode) {
        return new ExecuteSmsUiState(scannerId, communicationMode, connectionMode, currentFirmware, dom, modelNumber, serialNumber, configName);
    }

    public ExecuteSmsUiState withCurrentFirmware(@Nullable String currentFirmware) {
        return new ExecuteSmsUiState(scannerId, communicationMode, connectionMode, currentFirmware, dom, modelNumber, serialNumber, configName);
    }

    public ExecuteSmsUiState withDom(@Nullable String dom) {
        return new ExecuteSmsUiState(scannerId, communicationMode, connectionMode, currentFirmware, dom, modelNumber, serialNumber, configName);
    }

    public ExecuteSmsUiState withModelNumber(@Nullable String modelNumber) {
        return new ExecuteSmsUiState(scannerId, communicationMode, connectionMode, currentFirmware, dom, modelNumber, serialNumber, configName);
    }

    public ExecuteSmsUiState withSerialNumber(@Nullable String serialNumber) {
        return new ExecuteSmsUiState(scannerId, communicationMode, connectionMode, currentFirmware, dom, modelNumber, serialNumber, configName);
    }

    public ExecuteSmsUiState withConfigName(@Nullable String configName) {
        return new ExecuteSmsUiState(scannerId, communicationMode, connectionMode, currentFirmware, dom, modelNumber, serialNumber, configName);
    }
}

