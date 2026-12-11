package com.zebra.scannercontrol.app.models;

public class ImageUiState {
    private final int scannerId;
    private final int scannerType;
    private final boolean saveImageEnabled;
    private final boolean imageFormatEnabled;
    private final boolean viewFinderEnabled;
    private final boolean videoModeEnabled;

    public ImageUiState(int scannerId,
                        int scannerType,
                        boolean saveImageEnabled,
                        boolean imageFormatEnabled,
                        boolean viewFinderEnabled,
                        boolean videoModeEnabled) {
        this.scannerId = scannerId;
        this.scannerType = scannerType;
        this.saveImageEnabled = saveImageEnabled;
        this.imageFormatEnabled = imageFormatEnabled;
        this.viewFinderEnabled = viewFinderEnabled;
        this.videoModeEnabled = videoModeEnabled;
    }

    public int getScannerId() {
        return scannerId;
    }

    public int getScannerType() {
        return scannerType;
    }

    public boolean isSaveImageEnabled() {
        return saveImageEnabled;
    }

    public boolean isImageFormatEnabled() {
        return imageFormatEnabled;
    }

    public boolean isViewFinderEnabled() {
        return viewFinderEnabled;
    }

    public boolean isVideoModeEnabled() {
        return videoModeEnabled;
    }

    public ImageUiState withScannerId(int scannerId) {
        return new ImageUiState(scannerId, scannerType, saveImageEnabled, imageFormatEnabled, viewFinderEnabled, videoModeEnabled);
    }

    public ImageUiState withScannerType(int scannerType) {
        return new ImageUiState(scannerId, scannerType, saveImageEnabled, imageFormatEnabled, viewFinderEnabled, videoModeEnabled);
    }

    public ImageUiState withSaveImageEnabled(boolean saveImageEnabled) {
        return new ImageUiState(scannerId, scannerType, saveImageEnabled, imageFormatEnabled, viewFinderEnabled, videoModeEnabled);
    }

    public ImageUiState withImageFormatEnabled(boolean imageFormatEnabled) {
        return new ImageUiState(scannerId, scannerType, saveImageEnabled, imageFormatEnabled, viewFinderEnabled, videoModeEnabled);
    }

    public ImageUiState withViewFinderEnabled(boolean viewFinderEnabled) {
        return new ImageUiState(scannerId, scannerType, saveImageEnabled, imageFormatEnabled, viewFinderEnabled, videoModeEnabled);
    }

    public ImageUiState withVideoModeEnabled(boolean videoModeEnabled) {
        return new ImageUiState(scannerId, scannerType, saveImageEnabled, imageFormatEnabled, viewFinderEnabled, videoModeEnabled);
    }
}

