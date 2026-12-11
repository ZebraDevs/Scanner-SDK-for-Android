package com.zebra.scannercontrol.app.models;

public class PairingInstructionsRfd8500UiState {
    private final boolean enableEdgeToEdge;

    public PairingInstructionsRfd8500UiState(boolean enableEdgeToEdge) {
        this.enableEdgeToEdge = enableEdgeToEdge;
    }

    public boolean shouldEnableEdgeToEdge() {
        return enableEdgeToEdge;
    }
}

