package com.zebra.scannercontrol.app.viewmodels;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.models.SettingsFragmentUiState;

public class SettingsFragmentViewModel extends ViewModel {

    private static final int PICKLIST_MODE_ENABLED = 2;
    private static final int PICKLIST_MODE_DISABLED = 0;

    @NonNull
    public SettingsFragmentUiState buildUiState(int picklistRawValue, boolean pagerMotorAvailable) {
        return new SettingsFragmentUiState(
                isPicklistEnabled(picklistRawValue),
                picklistRawValue,
                pagerMotorAvailable
        );
    }

    public boolean isPicklistEnabled(int picklistRawValue) {
        return picklistRawValue == PICKLIST_MODE_ENABLED;
    }

    public int picklistModeFor(boolean enabled) {
        return enabled ? PICKLIST_MODE_ENABLED : PICKLIST_MODE_DISABLED;
    }

    @ColorRes
    public int resolveTextColorRes(boolean enabled) {
        return enabled ? R.color.font_color : R.color.inactive_text;
    }
}