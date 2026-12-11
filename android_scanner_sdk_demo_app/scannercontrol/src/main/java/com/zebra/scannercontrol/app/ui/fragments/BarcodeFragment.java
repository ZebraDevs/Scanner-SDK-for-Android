package com.zebra.scannercontrol.app.ui.fragments;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.app.ui.activities.ActiveScannerActivity;
import com.zebra.scannercontrol.app.ui.adapters.BarcodeListAdapter;
import com.zebra.scannercontrol.app.databinding.FragmentBarcodeFargmentBinding;
import com.zebra.scannercontrol.app.helpers.model.Barcode;
import com.zebra.scannercontrol.app.models.BarcodeUiState;
import com.zebra.scannercontrol.app.viewmodels.BarcodeViewModel;

/**
 * Fragment that displays the list of barcodes scanned by the connected scanner.
 *
 * <p>Note: the class name contains a historical typo ({@code Fargment} instead of
 * {@code Fragment}); kept as-is to avoid breaking existing callers.</p>
 *
 * <p>Use {@link #newInstance()} to create an instance of this fragment.</p>
 */
public class BarcodeFragment extends Fragment {

    // -----------------------------------------------------------------------------------------
    // Fields
    // -----------------------------------------------------------------------------------------

    private FragmentBarcodeFargmentBinding binding;
    private BarcodeViewModel viewModel;
    private BarcodeListAdapter barcodeAdapter;
    private ActiveScannerActivity hostActivity;

    // -----------------------------------------------------------------------------------------
    // Factory & constructor
    // -----------------------------------------------------------------------------------------

    /**
     * Creates a new instance of {@code BarcodeFargment}.
     *
     * @return a new {@code BarcodeFargment} instance
     */
    public static BarcodeFragment newInstance() {
        return new BarcodeFragment();
    }

    /** Required empty public constructor for FragmentManager recreation. */
    public BarcodeFragment() {
        // Intentionally empty.
    }

    // -----------------------------------------------------------------------------------------
    // Fragment lifecycle
    // -----------------------------------------------------------------------------------------

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBarcodeFargmentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(BarcodeViewModel.class);

        hostActivity = (ActiveScannerActivity) requireActivity();
        final BarcodeUiState uiState = viewModel.buildUiState(
                hostActivity.getBarcodeData(hostActivity.getScannerID()));

        // Initialize ViewModel with barcodes data (required for pure MVVM)
        viewModel.initializeBarcodes(uiState.getBarcodes());

        // Create pure MVVM adapter with LiveData binding
        // Data flows: ViewModel → LiveData → Adapter observer → ListView
        barcodeAdapter = BarcodeListAdapter.create(hostActivity, viewModel.getBarcodes());
        binding.barcodesList.setAdapter(barcodeAdapter);
        updateClearActionState(uiState.isClearButtonEnabled());
        binding.barcodesList.setChoiceMode(AbsListView.CHOICE_MODE_SINGLE);
        hostActivity.updateBarcodeCount();
    }

    @Override
    public void onDestroyView() {
        // Clean up LiveData observer binding (prevents memory leaks)
        if (barcodeAdapter != null) {
            barcodeAdapter.cleanup();
        }
        barcodeAdapter = null;
        hostActivity = null;
        super.onDestroyView();
        binding = null;
    }

    // -----------------------------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------------------------

    /**
     * Appends a new barcode entry to the list and scrolls to the bottom.
     * Pure MVVM: Updates flow through ViewModel → LiveData → Adapter → UI
     * @param barcodeData raw barcode bytes
     * @param barcodeType barcode symbology type identifier
     * @param scannerID   ID of the scanner that produced the barcode
     */
    public void showBarCode(@NonNull byte[] barcodeData, int barcodeType, int scannerID) {
        if (shouldSkipUpdates()) {
            return;
        }

        final Barcode barcode = viewModel.createBarcode(barcodeData, barcodeType, scannerID);

        // Pure MVVM: Update ViewModel LiveData - adapter observes and updates UI automatically
        viewModel.addBarcode(barcode);
        updateClearActionState(true);

        scrollListViewToBottom();
    }

    /**
     * Clears all barcode entries from the list and notifies the host activity.
     * Pure MVVM: Updates flow through ViewModel → LiveData → Adapter → UI
     */
    public void clearList() {
        if (shouldSkipUpdates()) {
            return;
        }

        // Pure MVVM: Update ViewModel LiveData - adapter observes and updates UI automatically
        viewModel.clearBarcodes();
        updateClearActionState(false);

        hostActivity.clearBarcodeData();
    }

    // -----------------------------------------------------------------------------------------
    // Private helpers
    // -----------------------------------------------------------------------------------------

    /** Scrolls the barcode list to the last item. */
    private void scrollListViewToBottom() {
        if (binding == null || viewModel == null || barcodeAdapter == null) return;
        binding.barcodesList.post(() -> {
            if (binding == null) return;
            int lastIndex = lastBarcodeIndex();
            if (lastIndex >= 0) {
                binding.barcodesList.setSelection(lastIndex);
            }
        });
    }

    private int lastBarcodeIndex() {
        return barcodeAdapter == null ? -1 : barcodeAdapter.getCount() - 1;
    }


    private void updateClearActionState(boolean hasBarcodes) {
        if (binding == null) {
            return;
        }
        binding.btnClearList.setEnabled(hasBarcodes);
        int bgColor = ContextCompat.getColor(
                requireContext(),
                hasBarcodes ? android.R.color.holo_blue_dark : android.R.color.darker_gray
        );
        binding.btnClearList.setBackgroundTintList(ColorStateList.valueOf(bgColor));
    }

    /**
     * Ensures updates only run while the Fragment view and dependencies are alive.
     */
    private boolean shouldSkipUpdates() {
        return binding == null || viewModel == null || barcodeAdapter == null || hostActivity == null;
    }
}