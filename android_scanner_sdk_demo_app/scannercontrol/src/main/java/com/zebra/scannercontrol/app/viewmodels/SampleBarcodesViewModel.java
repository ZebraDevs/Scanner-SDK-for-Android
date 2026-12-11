package com.zebra.scannercontrol.app.viewmodels;

import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.SampleBarcodesUiState;

public class SampleBarcodesViewModel extends ViewModel {
    @NonNull
    private SampleBarcodesUiState uiState = new SampleBarcodesUiState(-1, R.drawable.upc, true, false, false);

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        uiState = getUiState().withScannerId(intent.getIntExtra(Constants.SCANNER_ID, -1));
    }

    @NonNull
    public SampleBarcodesUiState getUiState() {
        return uiState;
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    public void selectUpc() {
        uiState = getUiState().withSelection(R.drawable.upc, true, false, false);
    }

    public void selectCode128() {
        uiState = getUiState().withSelection(R.drawable.code_128, false, true, false);
    }

    public void selectDataMatrix() {
        uiState = getUiState().withSelection(R.drawable.data_matrix, false, false, true);
    }
}

