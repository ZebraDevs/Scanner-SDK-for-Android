package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.RMDAttributes.NUM_STATUS_UNUSED_HEX_LI;
import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;

import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.model.SSASymbologyType;
import com.zebra.scannercontrol.app.models.SsaSetSymbologyUiState;

import java.util.ArrayList;
import java.util.List;

public class SsaSetSymbologyViewModel extends ViewModel {
    public static final String SPINNER_HINT = "Select a Symbology";
    private static final int ATTR_ID_RESET_STATISTICS = 5006;
    private static final int ATTR_ID_SSA_SYMBOLOGY_CONFIGURATION = 1755;
    private static final int ATTR_ID_THRESHOLD = 1756;
    private static final int THRESHOLD_DEFAULT_VALUE = 0;

    @NonNull
    private SsaSetSymbologyUiState uiState = new SsaSetSymbologyUiState(INVALID_SCANNER_ID, new ArrayList<>(), false, "", null);;

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        List<Integer> supportedSSI = intent.getIntegerArrayListExtra(Constants.SYMBOLOGY_SSA);
        if (supportedSSI == null) {
            supportedSSI = new ArrayList<>();
        }
        List<SSASymbologyType> supportedSymbologies = SSASymbologyType.getSSASymbologyList(supportedSSI);
        supportedSymbologies.add(0, new SSASymbologyType(SPINNER_HINT));
        uiState = getUiState()
                .withScannerId(intent.getIntExtra(Constants.SCANNER_ID, INVALID_SCANNER_ID))
                .withSupportedSymbologies(supportedSymbologies)
                .withSelection(false, "", null);
    }

    @NonNull
    public SsaSetSymbologyUiState getUiState() {
        return uiState;
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    @NonNull
    public ArrayList<SSASymbologyType> getSupportedSymbologies() {
        return getUiState().getSupportedSymbologies();
    }

    @Nullable
    public SSASymbologyType getSelectedSymbology() {
        return getUiState().getSelectedSymbology();
    }

    public boolean isEnableButtonEnabled() {
        return getUiState().isEnableButtonEnabled();
    }

    @NonNull
    public String getSelectScannerText() {
        return getUiState().getSelectScannerText();
    }

    public void onSymbologySelected(@Nullable SSASymbologyType selectedSymbology, int position) {
        if (position == 0 || selectedSymbology == null) {
            uiState = getUiState().withSelection(false, "", null);
        } else {
            uiState = getUiState().withSelection(true, SPINNER_HINT, selectedSymbology);
        }
    }

    @NonNull
    public String buildResetStatisticsXml() {
        SSASymbologyType selectedSymbology = getSelectedSymbology();
        return "<inArgs><scannerID>" + getScannerId() + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute><id>"
                + ATTR_ID_RESET_STATISTICS + "</id><datatype>W</datatype><value>"
                + (selectedSymbology != null ? selectedSymbology.getAttrIDDecodeCount() : 0)
                + "</value></attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildSymbologyConfigurationXml() {
        SSASymbologyType selectedSymbology = getSelectedSymbology();
        return "<inArgs><scannerID>" + getScannerId() + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute>"
                + "<id>" + ATTR_ID_SSA_SYMBOLOGY_CONFIGURATION + "</id><datatype>A</datatype><value>"
                + (selectedSymbology != null ? selectedSymbology.getAttrIDDecodeCountHexValue() : "0") + " "
                + NUM_STATUS_UNUSED_HEX_LI + " " + NUM_STATUS_UNUSED_HEX_LI + " " + NUM_STATUS_UNUSED_HEX_LI + "</value>"
                + "</attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildThresholdValueXml() {
        return "<inArgs><scannerID>" + getScannerId() + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute><id>"
                + ATTR_ID_THRESHOLD + "</id><datatype>W</datatype><value>" + THRESHOLD_DEFAULT_VALUE
                + "</value></attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    public void populateAnalyticsIntent(@NonNull Intent intent, @Nullable String scannerName) {
        intent.putExtra(Constants.SCANNER_ID, getScannerId());
        intent.putExtra(Constants.SYMBOLOGY_SSA_ENABLED, getSelectedSymbology());
        intent.putExtra(Constants.SCANNER_NAME, scannerName);
    }
}
