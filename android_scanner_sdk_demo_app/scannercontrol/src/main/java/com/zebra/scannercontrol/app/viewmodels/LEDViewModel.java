package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;
import static com.zebra.scannercontrol.app.helpers.Constants.SCANNER_MODEL_CS4070;

import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.RMDAttributes;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.LEDUiState;

public class LEDViewModel extends ViewModel {

    @NonNull
    private LEDUiState uiState = new LEDUiState(INVALID_SCANNER_ID, null, true);

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        String scannerName = intent.getStringExtra(Constants.SCANNER_NAME);
        uiState = getUiState()
                .withScannerId(intent.getIntExtra(Constants.SCANNER_ID, INVALID_SCANNER_ID))
                .withScannerName(scannerName)
                .withAmberAndRedRowsEnabled(!isRfdScanner(scannerName));
    }

    @NonNull
    public LEDUiState getUiState() {
        return uiState;
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    public boolean hasValidScannerId() {
        return getScannerId() != INVALID_SCANNER_ID;
    }

    public boolean isCs4070Scanner() {
        return isCs4070Scanner(getUiState().getScannerName());
    }

    public boolean areAmberAndRedRowsEnabled() {
        return getUiState().isAmberAndRedRowsEnabled();
    }

    public int resolveOtherLedOnValue() {
        return isCs4070Scanner()
                ? RMDAttributes.RMD_ATTR_VALUE_ACTION_LED_RED_ON
                : RMDAttributes.RMD_ATTR_VALUE_ACTION_LED_OTHER_ON;
    }

    public int resolveOtherLedOffValue() {
        return isCs4070Scanner()
                ? RMDAttributes.RMD_ATTR_VALUE_ACTION_LED_RED_OFF
                : RMDAttributes.RMD_ATTR_VALUE_ACTION_LED_OTHER_OFF;
    }

    public int resolveRedLedOnValue() {
        return isCs4070Scanner()
                ? RMDAttributes.RMD_ATTR_VALUE_ACTION_LED_OTHER_ON
                : RMDAttributes.RMD_ATTR_VALUE_ACTION_LED_RED_ON;
    }

    public int resolveRedLedOffValue() {
        return isCs4070Scanner()
                ? RMDAttributes.RMD_ATTR_VALUE_ACTION_LED_OTHER_OFF
                : RMDAttributes.RMD_ATTR_VALUE_ACTION_LED_RED_OFF;
    }

    @NonNull
    public String buildLedActionXml(int value) {
        return "<inArgs><scannerID>" + getScannerId() + "</scannerID><cmdArgs><arg-int>"
                + value + "</arg-int></cmdArgs></inArgs>";
    }

    private boolean isCs4070Scanner(@Nullable String scannerName) {
        return scannerName != null && scannerName.startsWith(SCANNER_MODEL_CS4070);
    }

    private boolean isRfdScanner(@Nullable String scannerName) {
        return scannerName != null && scannerName.startsWith("RFD");
    }
}

