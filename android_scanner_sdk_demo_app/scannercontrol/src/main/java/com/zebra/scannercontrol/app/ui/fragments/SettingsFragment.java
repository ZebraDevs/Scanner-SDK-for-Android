package com.zebra.scannercontrol.app.ui.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.app.ui.activities.ActiveScannerActivity;
import com.zebra.scannercontrol.app.databinding.FragmentSettingsBinding;
import com.zebra.scannercontrol.app.models.SettingsFragmentUiState;
import com.zebra.scannercontrol.app.viewmodels.SettingsFragmentViewModel;

/**
 * Fragment that displays scanner settings including Picklist Mode and Vibration Feedback.
 *
 * <p>Use {@link #newInstance()} to create an instance of this fragment.</p>
 */
public class SettingsFragment extends Fragment {

    // -----------------------------------------------------------------------------------------
    // Constants
    // -----------------------------------------------------------------------------------------

    private static final String TAG = "SettingsFragment";

    // -----------------------------------------------------------------------------------------
    // Fields
    // -----------------------------------------------------------------------------------------

    private FragmentSettingsBinding binding;
    private SettingsFragmentViewModel viewModel;

    // -----------------------------------------------------------------------------------------
    // Factory & constructor
    // -----------------------------------------------------------------------------------------

    /**
     * Creates a new instance of {@code SettingsFragment}.
     *
     * @return a new {@code SettingsFragment} instance
     */
    public static SettingsFragment newInstance() {
        return new SettingsFragment();
    }

    /** Required empty public constructor. */
    public SettingsFragment() {}

    // -----------------------------------------------------------------------------------------
    // Fragment lifecycle
    // -----------------------------------------------------------------------------------------

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(SettingsFragmentViewModel.class);

        final ActiveScannerActivity activity = (ActiveScannerActivity) requireActivity();
        final SettingsFragmentUiState uiState = viewModel.buildUiState(
                activity.getPickListMode(),
                activity.isPagerMotorAvailable()
        );

        setupPicklistMode(activity, uiState);
        setupVibrationFeedback(activity, uiState);

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // -----------------------------------------------------------------------------------------
    // Private helpers
    // -----------------------------------------------------------------------------------------

    /**
     * Configures the Picklist Mode switch and its associated label colour.
     */
    private void setupPicklistMode(@NonNull ActiveScannerActivity activity,
                                   @NonNull SettingsFragmentUiState uiState) {
        Log.i(TAG, "PickListMode setting=" + uiState.isPicklistEnabled()
                + " int=" + uiState.getPicklistRawValue());

        binding.switchPicklistMode.setChecked(uiState.isPicklistEnabled());
        applyTextColor(binding.txtPicklistMode, activity, uiState.isPicklistEnabled());

        binding.switchPicklistMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            applyTextColor(binding.txtPicklistMode, activity, isChecked);
            activity.setPickListMode(viewModel.picklistModeFor(isChecked));
        });
    }

    /**
     * Configures the Vibration Feedback row based on pager motor availability.
     */
    private void setupVibrationFeedback(@NonNull ActiveScannerActivity activity,
                                        @NonNull SettingsFragmentUiState uiState) {
        binding.vibrationFeedbackTblRow.setClickable(uiState.isVibrationAvailable());
        applyTextColor(binding.vibrationFeedbackText, activity, uiState.isVibrationAvailable());
    }

    /**
     * Applies the active or inactive text colour based on the enabled state.
     */
    private void applyTextColor(@NonNull TextView textView,
                                @NonNull ActiveScannerActivity activity,
                                boolean enabled) {
        textView.setTextColor(ContextCompat.getColor(activity, viewModel.resolveTextColorRes(enabled)));
    }
}