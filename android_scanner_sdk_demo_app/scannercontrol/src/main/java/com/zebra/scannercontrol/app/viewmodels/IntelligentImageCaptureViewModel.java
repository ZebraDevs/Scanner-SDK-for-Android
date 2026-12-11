package com.zebra.scannercontrol.app.viewmodels;

import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.barcode.BarcodeTypes;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.IntelligentImageCaptureUiState;

public class IntelligentImageCaptureViewModel extends ViewModel {
    private static final int IDC_MODE_ATTRIBUTE = 594;
    private static final int IDC_MODE_VALUE = 2;
    private static final String BARCODE_TYPE_PREFIX = "Barcode Type : ";
    private static final String BARCODE_DATA_PREFIX = "Barcode Data:";

    @NonNull
    private IntelligentImageCaptureUiState uiState = new IntelligentImageCaptureUiState(-1, "", "", "");

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        uiState = getUiState().withScannerId(intent.getIntExtra(Constants.SCANNER_ID, -1));
    }

    @NonNull
    public IntelligentImageCaptureUiState getUiState() {
        return uiState;
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    @NonNull
    public String buildIdcModeCommandXml() {
        return "<inArgs><scannerID>" + getScannerId() + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute><id>"
                + IDC_MODE_ATTRIBUTE
                + "</id><datatype>binaryDataType</datatype><value>"
                + IDC_MODE_VALUE
                + "</value></attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    public void clearDisplayedData() {
        uiState = getUiState()
                .withBarcodeDataText("")
                .withBarcodeTypeText("")
                .withIsoDataText("");
    }

    public void onBarcodeEvent(@NonNull byte[] barcodeData, int barcodeType) {
        uiState = getUiState()
                .withBarcodeDataText(BARCODE_DATA_PREFIX + new String(barcodeData))
                .withBarcodeTypeText(BARCODE_TYPE_PREFIX + BarcodeTypes.getBarcodeTypeName(barcodeType));
    }
}

