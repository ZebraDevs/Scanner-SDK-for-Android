package com.zebra.scannercontrol.app.viewmodels;

import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.ImageUiState;

import java.util.Locale;

public class ImageViewModel extends ViewModel {
    private static final int SCANNER_TYPE_CAMERA = 2;
    private static final int IMAGE_VIEW_FINDER_ATTRIBUTE = 324;
    private static final int ENABLE_ATTRIBUTE = 1;
    private static final int DISABLE_ATTRIBUTE = 0;

    @NonNull
    private ImageUiState uiState = new ImageUiState(-1, -1, false, false, false, false);

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        ImageUiState currentUiState = getUiState();
        int scannerType = intent.getIntExtra(Constants.SCANNER_TYPE, -1);
        boolean videoModeEnabled = scannerType == SCANNER_TYPE_CAMERA;
        boolean viewFinderEnabled = scannerType == SCANNER_TYPE_CAMERA;
        uiState = currentUiState
                .withScannerId(intent.getIntExtra(Constants.SCANNER_ID, -1))
                .withScannerType(scannerType)
                .withVideoModeEnabled(videoModeEnabled)
                .withViewFinderEnabled(viewFinderEnabled);
    }

    @NonNull
    public ImageUiState getUiState() {
        return uiState;
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    public int getScannerType() {
        return getUiState().getScannerType();
    }

    public boolean isCameraScanner() {
        return getScannerType() == SCANNER_TYPE_CAMERA;
    }

    public void onImageModeStarted() {
        uiState = getUiState()
                .withImageFormatEnabled(true)
                .withSaveImageEnabled(false)
                .withViewFinderEnabled(isCameraScanner());
    }

    public void onVideoModeStarted() {
        uiState = getUiState()
                .withImageFormatEnabled(false)
                .withSaveImageEnabled(false)
                .withViewFinderEnabled(false);
    }

    public void onDecodedImageDisplayed(boolean enableSaveButton) {
        uiState = getUiState().withSaveImageEnabled(enableSaveButton);
    }

    @NonNull
    public String buildScannerActionXml(int scannerId) {
        return "<inArgs><scannerID>" + scannerId + "</scannerID></inArgs>";
    }

    @NonNull
    public String buildViewFinderAttributeXml(int scannerId, boolean enabled) {
        return "<inArgs>"
                + "<scannerID>"
                + scannerId
                + "<scannerID>"
                + "<cmdArgs>"
                + "<arg-xml>"
                + "<attrib_list>"
                + "<attribute>"
                + "<id>" + IMAGE_VIEW_FINDER_ATTRIBUTE + "</id>"
                + "<datatype>F</datatype>"
                + "<value>" + (enabled ? ENABLE_ATTRIBUTE : DISABLE_ATTRIBUTE) + "</value>"
                + "</attribute>"
                + "</attrib_list>"
                + "</arg-xml>"
                + "</cmdArgs>"
                + "</inArgs>";
    }

    @Nullable
    public String getMimeType(@Nullable String imageTypeText) {
        if (imageTypeText == null) {
            return null;
        }
        switch (imageTypeText) {
            case "JPG":
                return "image/jpeg";
            case "TIFF":
                return "image/tiff";
            case "BMP":
                return "image/bmp";
            default:
                return null;
        }
    }

    @Nullable
    public String getFileExtension(@Nullable String imageTypeText) {
        if (imageTypeText == null) {
            return null;
        }
        switch (imageTypeText) {
            case "JPG":
                return "jpg";
            case "TIFF":
                return "tiff";
            case "BMP":
                return "bmp";
            default:
                return null;
        }
    }

    @NonNull
    public String createImageFileName(@NonNull String extension) {
        return String.format(Locale.getDefault(), "%d.%s", System.currentTimeMillis(), extension);
    }

    public boolean shouldUseScopedStorage() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
    }
}

