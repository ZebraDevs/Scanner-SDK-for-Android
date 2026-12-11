package com.zebra.scannercontrol.app.viewmodels;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.helpers.model.Barcode;
import com.zebra.scannercontrol.app.models.BarcodeUiState;

import java.util.ArrayList;
import java.util.List;

/**
 * BarcodeViewModel - Pure MVVM ViewModel for barcode list management.
 * Pure MVVM Design:
 * - SingleSource of Truth: barcodes LiveData holds all barcode state
 * - Reactive: All updates flow through LiveData
 * - Testable: LiveData observers make testing straightforward
 * - No direct UI manipulation: Fragment observes and reacts to state changes
 * Data Flow:
 * Fragment/Activity → ViewModel.addBarcode() → LiveData.setValue() → Adapter observes → ListView updates
 */
public final class BarcodeViewModel extends ViewModel {

    // Single source of truth for all barcode data
    private final MutableLiveData<List<Barcode>> barcodes = new MutableLiveData<>();

    // ========== Initialization ==========

    /**
     * Initialize ViewModel with initial barcodes data
     *
     * @param initialBarcodes initial list to populate (or null for empty)
     */
    public void initializeBarcodes(@Nullable List<Barcode> initialBarcodes) {
        if (initialBarcodes != null) {
            barcodes.setValue(new ArrayList<>(initialBarcodes));
        } else {
            barcodes.setValue(new ArrayList<>());
        }
    }

    // ========== LiveData Access (for observers) ==========

    /**
     * Get barcodes as LiveData for reactive observation
     *
     * @return LiveData that observers can watch for changes
     */
    @NonNull
    public LiveData<List<Barcode>> getBarcodes() {
        return barcodes;
    }

    // ========== Data Mutations (reactive) ==========

    /**
     * Add a single barcode to the list
     * Triggers LiveData update → observers notified → UI updates
     *
     * @param barcode the barcode to add
     */
    public void addBarcode(@NonNull Barcode barcode) {
        List<Barcode> currentList = barcodes.getValue();
        // Create a new list so observers always receive a new reference.
        ArrayList<Barcode> nextList = currentList == null
                ? new ArrayList<>()
                : new ArrayList<>(currentList);
        nextList.add(barcode);
        barcodes.setValue(nextList);
    }

    /**
     * Clear all barcodes from the list
     * Triggers LiveData update → observers notified → UI updates
     */
    public void clearBarcodes() {
        barcodes.setValue(new ArrayList<>());
    }

    // ========== Helper Methods (for Fragment/Activity integration) ==========

    /**
     * Create a barcode object from raw data
     *
     * @param barcodeData raw bytes of the barcode
     * @param barcodeType symbology type identifier
     * @param scannerID ID of the scanner
     * @return new Barcode instance
     */
    @NonNull
    public Barcode createBarcode(@NonNull byte[] barcodeData, int barcodeType, int scannerID) {
        return new Barcode(barcodeData, barcodeType, scannerID);
    }

    /**
     * Build UI state from current barcode list
     * Used during Fragment initialization
     *
     * @param barcodesList the barcode list
     * @return UI state object
     */
    @NonNull
    public BarcodeUiState buildUiState(@Nullable List<Barcode> barcodesList) {
        ArrayList<Barcode> snapshot = barcodesList == null ? null : new ArrayList<>(barcodesList);
        return new BarcodeUiState(snapshot, isClearButtonEnabled(snapshot));
    }

    /**
     * Determine if clear button should be enabled
     *
     * @param barcodes the barcode list
     * @return true if list is not empty
     */
    public boolean isClearButtonEnabled(@Nullable List<Barcode> barcodes) {
        return barcodes != null && !barcodes.isEmpty();
    }

}