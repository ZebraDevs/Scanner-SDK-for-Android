package com.zebra.scannercontrol.app.viewmodels;

import android.content.Intent;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.helpers.Constants;

public class AvailableScannerViewModel extends ViewModel {
    private int scannerId = -1;
    @Nullable
    private String scannerName;

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        scannerName = intent.getStringExtra(Constants.SCANNER_NAME);
        scannerId = intent.getIntExtra(Constants.SCANNER_ID, -1);
    }

    public int getScannerId() {
        return scannerId;
    }

    @Nullable
    public String getScannerName() {
        return scannerName;
    }

    public void populateResultIntent(Intent intent) {
        intent.putExtra(Constants.SCANNER_ID, scannerId);
    }
}

