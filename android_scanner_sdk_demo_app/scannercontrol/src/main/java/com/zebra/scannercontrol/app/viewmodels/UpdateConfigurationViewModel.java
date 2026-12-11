package com.zebra.scannercontrol.app.viewmodels;

import android.content.Intent;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.UpdateConfigurationUiState;
import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;

public class UpdateConfigurationViewModel extends ViewModel {
    private static final int INVALID_COMMUNICATION_MODE = -1;
    private static final int LED_PATTERN_ON_ACTION = 85;
    private static final int LED_PATTERN_OFF_ACTION = 90;
    private static final String UNSUPPORTED_PROVIDER_PREFIX = "content://com.android.providers";

    @NonNull
    private UpdateConfigurationUiState uiState = new UpdateConfigurationUiState(
            INVALID_SCANNER_ID,
            INVALID_COMMUNICATION_MODE,
            null,
            null,
            false,
            true,
            false,
            false,
            false,
            true
    );

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        UpdateConfigurationUiState currentUiState = getUiState();
        uiState = currentUiState
                .withScannerId(intent.getIntExtra(Constants.SCANNER_ID, INVALID_SCANNER_ID))
                .withCommunicationMode(intent.getIntExtra(Constants.SCANNER_TYPE, INVALID_COMMUNICATION_MODE));
    }

    @NonNull
    public UpdateConfigurationUiState getUiState() {
        return uiState;
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    @Nullable
    public String getDocumentUriString() {
        return getUiState().getDocumentUriString();
    }

    public boolean shouldRemoveEventDelegateOnPause() {
        return getUiState().isWaitingForConfigUpdateToComplete();
    }

    public boolean isUnsupportedProviderUri(@NonNull Uri documentUri) {
        return documentUri.toString().contains(UNSUPPORTED_PROVIDER_PREFIX);
    }

    public boolean isValidConfigurationFileUri(@NonNull Uri documentUri) {
        return documentUri.toString().contains(".scncfg");
    }

    public void onUnsupportedProviderSelected() {
        uiState = getUiState().withShowUpdateConfigLayout(false);
    }

    public void onValidConfigurationSelected(@NonNull String documentUriString, @Nullable String selectedConfigFileName) {
        UpdateConfigurationUiState currentUiState = getUiState();
        uiState = currentUiState
                .withDocumentUriString(documentUriString)
                .withSelectedConfigFileName(selectedConfigFileName)
                .withShowSelectConfigRow(false)
                .withShowUpdateConfigRow(true);
    }

    public void hideUpdateConfigRow() {
        uiState = getUiState().withShowUpdateConfigRow(false);
    }

    public void onConfigurationUpdateCompleted(@NonNull DCSSDKDefs.DCSSDK_RESULT configUpdateResult) {
        UpdateConfigurationUiState currentUiState = getUiState();
        if (configUpdateResult == DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_SUCCESS) {
            uiState = currentUiState
                    .withWaitingForConfigUpdateToComplete(true)
                    .withShowSelectConfigRow(false)
                    .withShowUpdateConfigRow(false)
                    .withShowFailureStatusRow(false)
                    .withShowSuccessStatusRow(true);
            return;
        }

        uiState = currentUiState
                .withShowSelectConfigRow(true)
                .withShowUpdateConfigRow(false)
                .withShowSuccessStatusRow(false)
                .withShowFailureStatusRow(true);
    }

    @NonNull
    public String buildLoadConfigurationRequestXml(@NonNull String documentUriString) {
        return "<inArgs><scannerID>" + getScannerId()
                + "</scannerID><cmdArgs><arg-string>"
                + documentUriString
                + "</arg-string></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildTurnOnLedPatternRequestXml() {
        return buildLedPatternRequestXml(LED_PATTERN_ON_ACTION);
    }

    @NonNull
    public String buildTurnOffLedPatternRequestXml() {
        return buildLedPatternRequestXml(LED_PATTERN_OFF_ACTION);
    }

    @NonNull
    private String buildLedPatternRequestXml(int action) {
        return "<inArgs><scannerID>" + getScannerId()
                + "</scannerID><cmdArgs><arg-int>"
                + action
                + "</arg-int></cmdArgs></inArgs>";
    }
}
