package com.zebra.scannercontrol.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.app.ui.activities.ActiveScannerActivity;
import com.zebra.scannercontrol.app.databinding.FragmentAdvancedBinding;
import com.zebra.scannercontrol.app.models.AdvancedUiState;
import com.zebra.scannercontrol.app.viewmodels.ActiveScannerViewModel;
import com.zebra.scannercontrol.app.viewmodels.AdvancedViewModel;

/**
 * Fragment that displays advanced scanner options including Virtual Tether settings
 * and Image/Video capture controls.
 *
 * <p>Use {@link #newInstance()} to create an instance of this fragment.</p>
 */
public class AdvancedFragment extends Fragment {

    // -----------------------------------------------------------------------------------------
    // Fields
    // -----------------------------------------------------------------------------------------

    private AdvancedViewModel viewModel;
    private FragmentAdvancedBinding binding;

    // -----------------------------------------------------------------------------------------
    // Factory & constructor
    // -----------------------------------------------------------------------------------------

    /** Creates a new instance of {@code AdvancedFragment}. */
    public static AdvancedFragment newInstance() {
        return new AdvancedFragment();
    }

    /** Required empty public constructor. */
    public AdvancedFragment() {}

    // -----------------------------------------------------------------------------------------
    // Fragment lifecycle
    // -----------------------------------------------------------------------------------------

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdvancedBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(AdvancedViewModel.class);

        // Read intent-handling state from the shared activity-scoped ViewModel —
        // no Bundle injection needed, keeping a clean MVVM contract.
        final ActiveScannerViewModel activeScannerViewModel =
                new ViewModelProvider(requireActivity()).get(ActiveScannerViewModel.class);

        final ActiveScannerActivity activity = (ActiveScannerActivity) requireActivity();

        final AdvancedUiState uiState = viewModel.buildUiState(
                activity.virtualTetheringSupported(),
                activity.getScannerCommunicationMode(),
                activeScannerViewModel.isHandlingIntent()
        );

        renderRow(activity,
                binding.txtVirtualTetherSetting,
                binding.tblRowVirtualTether,
                binding.rightNavIcon,
                uiState.isVirtualTetherSupported());

        renderRow(activity,
                binding.txtImageVideo,
                binding.tblRowImageVideo,
                binding.imageVideoRightNavIcon,
                uiState.isImageVideoEnabled());

        if (uiState.isHandlingIntent()) {
            binding.tblRowExecuteSms.performClick();
        }

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Note: super.onResume() was erroneously called here in the original code — removed.
        binding = null;
    }

    // -----------------------------------------------------------------------------------------
    // Private helpers
    // -----------------------------------------------------------------------------------------

    /**
     * Applies the enabled/disabled visual state to a row's label, click target, and nav icon.
     */
    private void renderRow(@NonNull ActiveScannerActivity activity,
                           @NonNull TextView text,
                           @NonNull TableRow row,
                           @NonNull ImageView icon,
                           boolean enabled) {
        final int color = ContextCompat.getColor(activity, viewModel.resolveRowColorRes(enabled));

        text.setTextColor(color);
        row.setClickable(enabled);
        icon.setColorFilter(color);
    }
}