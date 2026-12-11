package com.zebra.scannercontrol.app.viewmodels;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.models.PairingInstructionsAllUiState;

public class PairingInstructionsAllViewModel extends ViewModel {

    @NonNull
    public PairingInstructionsAllUiState createUiState(int screenWidth) {
        int barcodeWidth = screenWidth * 6 / 10;
        int barcodeHeight = barcodeWidth / 3;
        String barcodeData = ((char) 3) + "92";
        return new PairingInstructionsAllUiState(barcodeData, barcodeWidth, barcodeHeight);
    }
}

