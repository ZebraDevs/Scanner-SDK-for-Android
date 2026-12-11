package com.zebra.scannercontrol.app.models;

import androidx.annotation.Nullable;

public class UpdateConfigurationUiState {
    private final int scannerId;
    private final int communicationMode;
    @Nullable
    private final String documentUriString;
    @Nullable
    private final String selectedConfigFileName;
    private final boolean waitingForConfigUpdateToComplete;
    private final boolean showSelectConfigRow;
    private final boolean showUpdateConfigRow;
    private final boolean showSuccessStatusRow;
    private final boolean showFailureStatusRow;
    private final boolean showUpdateConfigLayout;

    public UpdateConfigurationUiState(int scannerId,
                                      int communicationMode,
                                      @Nullable String documentUriString,
                                      @Nullable String selectedConfigFileName,
                                      boolean waitingForConfigUpdateToComplete,
                                      boolean showSelectConfigRow,
                                      boolean showUpdateConfigRow,
                                      boolean showSuccessStatusRow,
                                      boolean showFailureStatusRow,
                                      boolean showUpdateConfigLayout) {
        this.scannerId = scannerId;
        this.communicationMode = communicationMode;
        this.documentUriString = documentUriString;
        this.selectedConfigFileName = selectedConfigFileName;
        this.waitingForConfigUpdateToComplete = waitingForConfigUpdateToComplete;
        this.showSelectConfigRow = showSelectConfigRow;
        this.showUpdateConfigRow = showUpdateConfigRow;
        this.showSuccessStatusRow = showSuccessStatusRow;
        this.showFailureStatusRow = showFailureStatusRow;
        this.showUpdateConfigLayout = showUpdateConfigLayout;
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
    public String getSelectedConfigFileName() {
        return selectedConfigFileName;
    }

    public boolean isWaitingForConfigUpdateToComplete() {
        return waitingForConfigUpdateToComplete;
    }

    public boolean isShowSelectConfigRow() {
        return showSelectConfigRow;
    }

    public boolean isShowUpdateConfigRow() {
        return showUpdateConfigRow;
    }

    public boolean isShowSuccessStatusRow() {
        return showSuccessStatusRow;
    }

    public boolean isShowFailureStatusRow() {
        return showFailureStatusRow;
    }

    public boolean isShowUpdateConfigLayout() {
        return showUpdateConfigLayout;
    }

    public UpdateConfigurationUiState withScannerId(int scannerId) {
        return new UpdateConfigurationUiState(scannerId, communicationMode, documentUriString, selectedConfigFileName,
                waitingForConfigUpdateToComplete, showSelectConfigRow, showUpdateConfigRow,
                showSuccessStatusRow, showFailureStatusRow, showUpdateConfigLayout);
    }

    public UpdateConfigurationUiState withCommunicationMode(int communicationMode) {
        return new UpdateConfigurationUiState(scannerId, communicationMode, documentUriString, selectedConfigFileName,
                waitingForConfigUpdateToComplete, showSelectConfigRow, showUpdateConfigRow,
                showSuccessStatusRow, showFailureStatusRow, showUpdateConfigLayout);
    }

    public UpdateConfigurationUiState withDocumentUriString(@Nullable String documentUriString) {
        return new UpdateConfigurationUiState(scannerId, communicationMode, documentUriString, selectedConfigFileName,
                waitingForConfigUpdateToComplete, showSelectConfigRow, showUpdateConfigRow,
                showSuccessStatusRow, showFailureStatusRow, showUpdateConfigLayout);
    }

    public UpdateConfigurationUiState withSelectedConfigFileName(@Nullable String selectedConfigFileName) {
        return new UpdateConfigurationUiState(scannerId, communicationMode, documentUriString, selectedConfigFileName,
                waitingForConfigUpdateToComplete, showSelectConfigRow, showUpdateConfigRow,
                showSuccessStatusRow, showFailureStatusRow, showUpdateConfigLayout);
    }

    public UpdateConfigurationUiState withWaitingForConfigUpdateToComplete(boolean waitingForConfigUpdateToComplete) {
        return new UpdateConfigurationUiState(scannerId, communicationMode, documentUriString, selectedConfigFileName,
                waitingForConfigUpdateToComplete, showSelectConfigRow, showUpdateConfigRow,
                showSuccessStatusRow, showFailureStatusRow, showUpdateConfigLayout);
    }

    public UpdateConfigurationUiState withShowSelectConfigRow(boolean showSelectConfigRow) {
        return new UpdateConfigurationUiState(scannerId, communicationMode, documentUriString, selectedConfigFileName,
                waitingForConfigUpdateToComplete, showSelectConfigRow, showUpdateConfigRow,
                showSuccessStatusRow, showFailureStatusRow, showUpdateConfigLayout);
    }

    public UpdateConfigurationUiState withShowUpdateConfigRow(boolean showUpdateConfigRow) {
        return new UpdateConfigurationUiState(scannerId, communicationMode, documentUriString, selectedConfigFileName,
                waitingForConfigUpdateToComplete, showSelectConfigRow, showUpdateConfigRow,
                showSuccessStatusRow, showFailureStatusRow, showUpdateConfigLayout);
    }

    public UpdateConfigurationUiState withShowSuccessStatusRow(boolean showSuccessStatusRow) {
        return new UpdateConfigurationUiState(scannerId, communicationMode, documentUriString, selectedConfigFileName,
                waitingForConfigUpdateToComplete, showSelectConfigRow, showUpdateConfigRow,
                showSuccessStatusRow, showFailureStatusRow, showUpdateConfigLayout);
    }

    public UpdateConfigurationUiState withShowFailureStatusRow(boolean showFailureStatusRow) {
        return new UpdateConfigurationUiState(scannerId, communicationMode, documentUriString, selectedConfigFileName,
                waitingForConfigUpdateToComplete, showSelectConfigRow, showUpdateConfigRow,
                showSuccessStatusRow, showFailureStatusRow, showUpdateConfigLayout);
    }

    public UpdateConfigurationUiState withShowUpdateConfigLayout(boolean showUpdateConfigLayout) {
        return new UpdateConfigurationUiState(scannerId, communicationMode, documentUriString, selectedConfigFileName,
                waitingForConfigUpdateToComplete, showSelectConfigRow, showUpdateConfigRow,
                showSuccessStatusRow, showFailureStatusRow, showUpdateConfigLayout);
    }
}
