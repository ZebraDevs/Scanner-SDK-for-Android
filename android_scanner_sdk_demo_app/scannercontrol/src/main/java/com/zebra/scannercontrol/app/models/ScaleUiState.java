package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;

public class ScaleUiState {
    private final int scannerId;
    private final boolean liveWeightEnabled;
    private final boolean scaleAvailable;
    @NonNull
    private final String weightMeasured;
    @NonNull
    private final String weightUnit;
    @NonNull
    private final String weightStatus;

    public ScaleUiState(int scannerId,
                        boolean liveWeightEnabled,
                        boolean scaleAvailable,
                        @NonNull String weightMeasured,
                        @NonNull String weightUnit,
                        @NonNull String weightStatus) {
        this.scannerId = scannerId;
        this.liveWeightEnabled = liveWeightEnabled;
        this.scaleAvailable = scaleAvailable;
        this.weightMeasured = weightMeasured;
        this.weightUnit = weightUnit;
        this.weightStatus = weightStatus;
    }

    public int getScannerId() {
        return scannerId;
    }

    public boolean isLiveWeightEnabled() {
        return liveWeightEnabled;
    }

    public boolean isScaleAvailable() {
        return scaleAvailable;
    }

    @NonNull
    public String getWeightMeasured() {
        return weightMeasured;
    }

    @NonNull
    public String getWeightUnit() {
        return weightUnit;
    }

    @NonNull
    public String getWeightStatus() {
        return weightStatus;
    }

    public ScaleUiState withScannerId(int scannerId) {
        return new ScaleUiState(scannerId, liveWeightEnabled, scaleAvailable, weightMeasured, weightUnit, weightStatus);
    }

    public ScaleUiState withLiveWeightEnabled(boolean liveWeightEnabled) {
        return new ScaleUiState(scannerId, liveWeightEnabled, scaleAvailable, weightMeasured, weightUnit, weightStatus);
    }

    public ScaleUiState withScaleAvailable(boolean scaleAvailable) {
        return new ScaleUiState(scannerId, liveWeightEnabled, scaleAvailable, weightMeasured, weightUnit, weightStatus);
    }

    public ScaleUiState withWeightMeasured(@NonNull String weightMeasured) {
        return new ScaleUiState(scannerId, liveWeightEnabled, scaleAvailable, weightMeasured, weightUnit, weightStatus);
    }

    public ScaleUiState withWeightUnit(@NonNull String weightUnit) {
        return new ScaleUiState(scannerId, liveWeightEnabled, scaleAvailable, weightMeasured, weightUnit, weightStatus);
    }

    public ScaleUiState withWeightStatus(@NonNull String weightStatus) {
        return new ScaleUiState(scannerId, liveWeightEnabled, scaleAvailable, weightMeasured, weightUnit, weightStatus);
    }
}

