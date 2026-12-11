package com.zebra.scannercontrol.app.models;

import androidx.annotation.Nullable;

public class UpdateFirmwareUiState {
    private final int scannerId;
    private final int communicationMode;
    @Nullable
    private final String documentUriString;
    @Nullable
    private final String currentScannerFirmwareVersion;
    @Nullable
    private final String currentScannerModelNumber;
    private final boolean fwReboot;
    private final boolean waitingForFwUpdateToComplete;
    private final boolean showSelectFirmwareRow;
    private final boolean showUpdateFirmwareRow;
    private final boolean showUpdateFirmwareSuccessRow;
    private final boolean showUpdateFirmwareLayout;
    private final boolean showFwStatusRow;
    @Nullable
    private final String fwStatusReason;

    public UpdateFirmwareUiState(int scannerId,
                                 int communicationMode,
                                 @Nullable String documentUriString,
                                 @Nullable String currentScannerFirmwareVersion,
                                 @Nullable String currentScannerModelNumber,
                                 boolean fwReboot,
                                 boolean waitingForFwUpdateToComplete,
                                 boolean showSelectFirmwareRow,
                                 boolean showUpdateFirmwareRow,
                                 boolean showUpdateFirmwareSuccessRow,
                                 boolean showUpdateFirmwareLayout,
                                 boolean showFwStatusRow,
                                 @Nullable String fwStatusReason) {
        this.scannerId = scannerId;
        this.communicationMode = communicationMode;
        this.documentUriString = documentUriString;
        this.currentScannerFirmwareVersion = currentScannerFirmwareVersion;
        this.currentScannerModelNumber = currentScannerModelNumber;
        this.fwReboot = fwReboot;
        this.waitingForFwUpdateToComplete = waitingForFwUpdateToComplete;
        this.showSelectFirmwareRow = showSelectFirmwareRow;
        this.showUpdateFirmwareRow = showUpdateFirmwareRow;
        this.showUpdateFirmwareSuccessRow = showUpdateFirmwareSuccessRow;
        this.showUpdateFirmwareLayout = showUpdateFirmwareLayout;
        this.showFwStatusRow = showFwStatusRow;
        this.fwStatusReason = fwStatusReason;
    }

    public int getScannerId() {
        return scannerId;
    }

    public int getCommunicationMode() {
        return communicationMode;
    }

    @Nullable
    public String getDocumentUriString() {
        return documentUriString;
    }

    @Nullable
    public String getCurrentScannerFirmwareVersion() {
        return currentScannerFirmwareVersion;
    }

    @Nullable
    public String getCurrentScannerModelNumber() {
        return currentScannerModelNumber;
    }

    public boolean isFwReboot() {
        return fwReboot;
    }

    public boolean isWaitingForFwUpdateToComplete() {
        return waitingForFwUpdateToComplete;
    }

    public boolean isShowSelectFirmwareRow() {
        return showSelectFirmwareRow;
    }

    public boolean isShowUpdateFirmwareRow() {
        return showUpdateFirmwareRow;
    }

    public boolean isShowUpdateFirmwareSuccessRow() {
        return showUpdateFirmwareSuccessRow;
    }

    public boolean isShowUpdateFirmwareLayout() {
        return showUpdateFirmwareLayout;
    }

    public boolean isShowFwStatusRow() {
        return showFwStatusRow;
    }

    @Nullable
    public String getFwStatusReason() {
        return fwStatusReason;
    }

    public UpdateFirmwareUiState withScannerId(int scannerId) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }

    public UpdateFirmwareUiState withCommunicationMode(int communicationMode) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }

    public UpdateFirmwareUiState withDocumentUriString(@Nullable String documentUriString) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }

    public UpdateFirmwareUiState withCurrentScannerFirmwareVersion(@Nullable String currentScannerFirmwareVersion) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }

    public UpdateFirmwareUiState withCurrentScannerModelNumber(@Nullable String currentScannerModelNumber) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }

    public UpdateFirmwareUiState withFwReboot(boolean fwReboot) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }

    public UpdateFirmwareUiState withWaitingForFwUpdateToComplete(boolean waitingForFwUpdateToComplete) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }

    public UpdateFirmwareUiState withShowSelectFirmwareRow(boolean showSelectFirmwareRow) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }

    public UpdateFirmwareUiState withShowUpdateFirmwareRow(boolean showUpdateFirmwareRow) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }

    public UpdateFirmwareUiState withShowUpdateFirmwareSuccessRow(boolean showUpdateFirmwareSuccessRow) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }

    public UpdateFirmwareUiState withShowUpdateFirmwareLayout(boolean showUpdateFirmwareLayout) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }

    public UpdateFirmwareUiState withFwStatus(boolean showFwStatusRow, @Nullable String fwStatusReason) {
        return new UpdateFirmwareUiState(scannerId, communicationMode, documentUriString,
                currentScannerFirmwareVersion, currentScannerModelNumber, fwReboot,
                waitingForFwUpdateToComplete, showSelectFirmwareRow, showUpdateFirmwareRow,
                showUpdateFirmwareSuccessRow, showUpdateFirmwareLayout, showFwStatusRow, fwStatusReason);
    }
}