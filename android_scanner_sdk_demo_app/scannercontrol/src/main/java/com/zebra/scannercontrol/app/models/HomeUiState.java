package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;

import com.zebra.scannercontrol.DCSSDKDefs;

public class HomeUiState {
    @NonNull
    private final String barcodeTypeText;
    @NonNull
    private final String scannerConfigurationText;
    @NonNull
    private final DCSSDKDefs.DCSSDK_BT_PROTOCOL selectedProtocol;
    @NonNull
    private final DCSSDKDefs.DCSSDK_BT_SCANNER_CONFIG selectedConfig;
    private final boolean showLaunchInstructionsDialog;
    private final boolean showSnapiInstructions;

    public HomeUiState(@NonNull String barcodeTypeText,
                       @NonNull String scannerConfigurationText,
                       @NonNull DCSSDKDefs.DCSSDK_BT_PROTOCOL selectedProtocol,
                       @NonNull DCSSDKDefs.DCSSDK_BT_SCANNER_CONFIG selectedConfig,
                       boolean showLaunchInstructionsDialog,
                       boolean showSnapiInstructions) {
        this.barcodeTypeText = barcodeTypeText;
        this.scannerConfigurationText = scannerConfigurationText;
        this.selectedProtocol = selectedProtocol;
        this.selectedConfig = selectedConfig;
        this.showLaunchInstructionsDialog = showLaunchInstructionsDialog;
        this.showSnapiInstructions = showSnapiInstructions;
    }

    @NonNull
    public String getBarcodeTypeText() {
        return barcodeTypeText;
    }

    @NonNull
    public String getScannerConfigurationText() {
        return scannerConfigurationText;
    }

    @NonNull
    public DCSSDKDefs.DCSSDK_BT_PROTOCOL getSelectedProtocol() {
        return selectedProtocol;
    }

    @NonNull
    public DCSSDKDefs.DCSSDK_BT_SCANNER_CONFIG getSelectedConfig() {
        return selectedConfig;
    }

    public boolean shouldShowLaunchInstructionsDialog() {
        return showLaunchInstructionsDialog;
    }

    public boolean shouldShowSnapiInstructions() {
        return showSnapiInstructions;
    }
}

