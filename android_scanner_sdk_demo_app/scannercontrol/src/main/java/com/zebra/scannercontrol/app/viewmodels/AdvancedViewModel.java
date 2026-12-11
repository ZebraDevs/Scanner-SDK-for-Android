package com.zebra.scannercontrol.app.viewmodels;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.models.AdvancedUiState;

public class AdvancedViewModel extends ViewModel {

    private static final int COMM_MODE_LOW_ENERGY = 4;

    /**
     * Builds the UI state for the Advanced tab.
     *
     * @param virtualTetheringSupported whether the connected scanner exposes the VT attribute
     * @param communicationMode         scanner communication mode (e.g. 4 = BT LE)
     * @param handlingIntent            whether the activity was launched via SMS/intent action
     *                                  (sourced from the shared {@link ActiveScannerViewModel})
     */
    @NonNull
    public AdvancedUiState buildUiState(boolean virtualTetheringSupported,
                                        int communicationMode,
                                        boolean handlingIntent) {
        return new AdvancedUiState(
                virtualTetheringSupported,
                isImageVideoEnabled(communicationMode),
                handlingIntent
        );
    }

    public boolean isImageVideoEnabled(int communicationMode) {
        return communicationMode != COMM_MODE_LOW_ENERGY;
    }


    @ColorRes
    public int resolveRowColorRes(boolean enabled) {
        return enabled ? R.color.font_color : R.color.light_gray;
    }
}