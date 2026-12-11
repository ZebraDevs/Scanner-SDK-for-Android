package com.zebra.scannercontrol.app.models;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class ScanSpeedAnalyticsUiState {
    private final int scannerId;
    @NonNull
    private final String barcodeTypeDisplayName;
    @NonNull
    private final String slowestDecodeTimeValue;
    @NonNull
    private final String slowestDecodeDataValue;
    @NonNull
    private final String totalScansValue;
    private final boolean noSsaData;
    private final boolean ssaDataRetrieved;
    private final boolean imageReceived;
    private final boolean imageSaved;
    @NonNull
    private final ArrayList<Integer> histogramValues;

    public ScanSpeedAnalyticsUiState(int scannerId,
                                     @NonNull String barcodeTypeDisplayName,
                                     @NonNull String slowestDecodeTimeValue,
                                     @NonNull String slowestDecodeDataValue,
                                     @NonNull String totalScansValue,
                                     boolean noSsaData,
                                     boolean ssaDataRetrieved,
                                     boolean imageReceived,
                                     boolean imageSaved,
                                     @NonNull List<Integer> histogramValues) {
        this.scannerId = scannerId;
        this.barcodeTypeDisplayName = barcodeTypeDisplayName;
        this.slowestDecodeTimeValue = slowestDecodeTimeValue;
        this.slowestDecodeDataValue = slowestDecodeDataValue;
        this.totalScansValue = totalScansValue;
        this.noSsaData = noSsaData;
        this.ssaDataRetrieved = ssaDataRetrieved;
        this.imageReceived = imageReceived;
        this.imageSaved = imageSaved;
        this.histogramValues = new ArrayList<>(histogramValues);
    }

    public int getScannerId() {
        return scannerId;
    }

    @NonNull
    public String getBarcodeTypeDisplayName() {
        return barcodeTypeDisplayName;
    }

    @NonNull
    public String getSlowestDecodeTimeValue() {
        return slowestDecodeTimeValue;
    }

    @NonNull
    public String getSlowestDecodeDataValue() {
        return slowestDecodeDataValue;
    }

    @NonNull
    public String getTotalScansValue() {
        return totalScansValue;
    }

    public boolean isNoSsaData() {
        return noSsaData;
    }

    public boolean isSsaDataRetrieved() {
        return ssaDataRetrieved;
    }

    public boolean isImageReceived() {
        return imageReceived;
    }

    public boolean isImageSaved() {
        return imageSaved;
    }

    @NonNull
    public ArrayList<Integer> getHistogramValues() {
        return new ArrayList<>(histogramValues);
    }

    public ScanSpeedAnalyticsUiState withScannerId(int scannerId) {
        return new ScanSpeedAnalyticsUiState(scannerId, barcodeTypeDisplayName, slowestDecodeTimeValue, slowestDecodeDataValue, totalScansValue, noSsaData, ssaDataRetrieved, imageReceived, imageSaved, histogramValues);
    }

    public ScanSpeedAnalyticsUiState withBarcodeTypeDisplayName(@NonNull String barcodeTypeDisplayName) {
        return new ScanSpeedAnalyticsUiState(scannerId, barcodeTypeDisplayName, slowestDecodeTimeValue, slowestDecodeDataValue, totalScansValue, noSsaData, ssaDataRetrieved, imageReceived, imageSaved, histogramValues);
    }

    public ScanSpeedAnalyticsUiState withSlowestDecodeTimeValue(@NonNull String slowestDecodeTimeValue) {
        return new ScanSpeedAnalyticsUiState(scannerId, barcodeTypeDisplayName, slowestDecodeTimeValue, slowestDecodeDataValue, totalScansValue, noSsaData, ssaDataRetrieved, imageReceived, imageSaved, histogramValues);
    }

    public ScanSpeedAnalyticsUiState withSlowestDecodeDataValue(@NonNull String slowestDecodeDataValue) {
        return new ScanSpeedAnalyticsUiState(scannerId, barcodeTypeDisplayName, slowestDecodeTimeValue, slowestDecodeDataValue, totalScansValue, noSsaData, ssaDataRetrieved, imageReceived, imageSaved, histogramValues);
    }

    public ScanSpeedAnalyticsUiState withTotalScansValue(@NonNull String totalScansValue) {
        return new ScanSpeedAnalyticsUiState(scannerId, barcodeTypeDisplayName, slowestDecodeTimeValue, slowestDecodeDataValue, totalScansValue, noSsaData, ssaDataRetrieved, imageReceived, imageSaved, histogramValues);
    }

    public ScanSpeedAnalyticsUiState withNoSsaData(boolean noSsaData) {
        return new ScanSpeedAnalyticsUiState(scannerId, barcodeTypeDisplayName, slowestDecodeTimeValue, slowestDecodeDataValue, totalScansValue, noSsaData, ssaDataRetrieved, imageReceived, imageSaved, histogramValues);
    }

    public ScanSpeedAnalyticsUiState withSsaDataRetrieved(boolean ssaDataRetrieved) {
        return new ScanSpeedAnalyticsUiState(scannerId, barcodeTypeDisplayName, slowestDecodeTimeValue, slowestDecodeDataValue, totalScansValue, noSsaData, ssaDataRetrieved, imageReceived, imageSaved, histogramValues);
    }

    public ScanSpeedAnalyticsUiState withImageReceived(boolean imageReceived) {
        return new ScanSpeedAnalyticsUiState(scannerId, barcodeTypeDisplayName, slowestDecodeTimeValue, slowestDecodeDataValue, totalScansValue, noSsaData, ssaDataRetrieved, imageReceived, imageSaved, histogramValues);
    }

    public ScanSpeedAnalyticsUiState withImageSaved(boolean imageSaved) {
        return new ScanSpeedAnalyticsUiState(scannerId, barcodeTypeDisplayName, slowestDecodeTimeValue, slowestDecodeDataValue, totalScansValue, noSsaData, ssaDataRetrieved, imageReceived, imageSaved, histogramValues);
    }

    public ScanSpeedAnalyticsUiState withHistogramValues(@NonNull List<Integer> histogramValues) {
        return new ScanSpeedAnalyticsUiState(scannerId, barcodeTypeDisplayName, slowestDecodeTimeValue, slowestDecodeDataValue, totalScansValue, noSsaData, ssaDataRetrieved, imageReceived, imageSaved, histogramValues);
    }
}

