package com.zebra.scannercontrol.app.models;

public class SupportedScannersUiState {
    private final boolean closeWhenBackgrounded;

    public SupportedScannersUiState(boolean closeWhenBackgrounded) {
        this.closeWhenBackgrounded = closeWhenBackgrounded;
    }

    public boolean shouldCloseWhenBackgrounded() {
        return closeWhenBackgrounded;
    }
}

