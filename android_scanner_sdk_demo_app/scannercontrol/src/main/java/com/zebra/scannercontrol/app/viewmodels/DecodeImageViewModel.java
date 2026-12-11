package com.zebra.scannercontrol.app.viewmodels;

import android.graphics.Bitmap;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.ui.activities.HomeActivity;
import com.zebra.scannercontrol.app.ui.activities.ScanSpeedAnalyticsActivity;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.models.DecodeImageUiState;

public class DecodeImageViewModel extends ViewModel {
    private static final String SLOWEST_DECODE_IMAGE_TITLE = "Slowest Decode Image";

    @NonNull
    private DecodeImageUiState uiState = new DecodeImageUiState(getDecodeImageBitmap(), SLOWEST_DECODE_IMAGE_TITLE);

    @NonNull
    public DecodeImageUiState getUiState() {
        return uiState;
    }

    public boolean shouldHandleNavigateUp(int itemId) {
        return itemId == android.R.id.home;
    }

    public void clearScannerSessionState() {
        AppStateManager.getInstance().getScannerState().getBarcodeDataList().clear();
        AppStateManager.getInstance().getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
    }

    @NonNull
    public Class<? extends AppCompatActivity> getHomeDestination() {
        return HomeActivity.class;
    }

    @Nullable
    private Bitmap getDecodeImageBitmap() {
        return ScanSpeedAnalyticsActivity.retrievedSlowestDecodeImage;
    }
}

