package com.zebra.scannercontrol.app.models;

import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_VIBRATION_150;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_VIBRATION_200;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_VIBRATION_250;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_VIBRATION_300;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_VIBRATION_400;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_VIBRATION_500;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_VIBRATION_600;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_VIBRATION_750;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class VibrationFeedbackUiState {
    private final int scannerId;
    private final List<Integer> vibrationDurations;

    public VibrationFeedbackUiState(int scannerId, List<Integer> vibrationDurations) {
        this.scannerId = scannerId;
        this.vibrationDurations = vibrationDurations;
    }

    public static List<Integer> defaultVibrationDurations() {
        ArrayList<Integer> list = new ArrayList<>(Arrays.asList(
                RMD_ATTR_VALUE_VIBRATION_150,
                RMD_ATTR_VALUE_VIBRATION_200,
                RMD_ATTR_VALUE_VIBRATION_250,
                RMD_ATTR_VALUE_VIBRATION_300,
                RMD_ATTR_VALUE_VIBRATION_400,
                RMD_ATTR_VALUE_VIBRATION_500,
                RMD_ATTR_VALUE_VIBRATION_600,
                RMD_ATTR_VALUE_VIBRATION_750
        ));
        return Collections.unmodifiableList(list);
    }

    public int getScannerId() {
        return scannerId;
    }

    public List<Integer> getVibrationDurations() {
        return vibrationDurations;
    }

    public VibrationFeedbackUiState withScannerId(int scannerId) {
        return new VibrationFeedbackUiState(scannerId, vibrationDurations);
    }

    public VibrationFeedbackUiState withVibrationDurations(List<Integer> vibrationDurations) {
        return new VibrationFeedbackUiState(scannerId, vibrationDurations);
    }
}