package com.zebra.scannercontrol.app.viewmodels;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.models.SupportedScannersUiState;

public class SupportedScannersViewModel extends ViewModel {

    @NonNull
    public SupportedScannersUiState getUiState() {
        return new SupportedScannersUiState(true);
    }

    public boolean shouldFinishOnPause(boolean isInBackgroundMode) {
        return getUiState().shouldCloseWhenBackgrounded() && isInBackgroundMode;
    }
}

