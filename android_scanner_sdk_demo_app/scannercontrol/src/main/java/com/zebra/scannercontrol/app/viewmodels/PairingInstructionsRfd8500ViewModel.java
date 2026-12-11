package com.zebra.scannercontrol.app.viewmodels;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.models.PairingInstructionsRfd8500UiState;

public class PairingInstructionsRfd8500ViewModel extends ViewModel {

    @NonNull
    public PairingInstructionsRfd8500UiState getUiState() {
        return new PairingInstructionsRfd8500UiState(true);
    }
}

