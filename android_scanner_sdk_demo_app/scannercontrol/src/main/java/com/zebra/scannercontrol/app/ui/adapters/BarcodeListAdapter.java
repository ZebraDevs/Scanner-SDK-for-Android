package com.zebra.scannercontrol.app.ui.adapters;

import android.app.Activity;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.barcode.BarcodeTypes;
import com.zebra.scannercontrol.app.databinding.ListBarcodeLayoutBinding;
import com.zebra.scannercontrol.app.helpers.model.Barcode;

import java.util.ArrayList;
import java.util.List;

/**
 * BarcodeListAdapter - Pure MVVM adapter for displaying barcodes.
 *
 * Pure MVVM Design:
 * - Only works with LiveData - no manual data management
 * - Reactive data binding - UI updates automatically when data changes
 * - No backward compatibility - forces MVVM architecture
 * - ViewHolder pattern for performance
 *
 * Usage (only way):
 * BarcodeListAdapter adapter = BarcodeListAdapter.create(activity, viewModel.getBarcodes());
 * listView.setAdapter(adapter);
 *
 * Data flows through ViewModel:
 * - ViewModel.addBarcode(barcode) → LiveData.setValue() → Adapter observes → ListView updates
 *
 * Created by qvfr34 on 9/19/2014.
 * Refactored to pure MVVM (2026)
 */
public class BarcodeListAdapter extends ArrayAdapter<Barcode> {
    private final Activity context;
    private final List<Barcode> barcodes;
    private final LiveData<List<Barcode>> liveData;
    @Nullable
    private Observer<List<Barcode>> liveDataObserver;

    /**
     * Private constructor - use factory method create() instead
     */
    private BarcodeListAdapter(@NonNull Activity context,
                               @NonNull LiveData<List<Barcode>> liveData,
                               @NonNull List<Barcode> initialData) {
        super(context, R.layout.list_barcode_layout);
        this.context = context;
        this.liveData = liveData;
        this.barcodes = initialData;
    }

    /**
     * Factory method - creates adapter with LiveData binding
     *
     * Usage: BarcodeListAdapter.create(activity, viewModel.getBarcodes());
     *
     * @param activity the Activity context
     * @param liveData LiveData containing the barcode list
     * @return adapter bound to the LiveData
     */
    @NonNull
    public static BarcodeListAdapter create(@NonNull Activity activity,
                                            @NonNull LiveData<List<Barcode>> liveData) {
        BarcodeListAdapter adapter = new BarcodeListAdapter(activity, liveData, new ArrayList<>());
        adapter.bindLiveData();
        return adapter;
    }

    /**
     * Binds adapter to LiveData for reactive updates
     * Updates UI automatically when ViewModel updates the LiveData
     */
    private void bindLiveData() {
        // Create observer for LiveData updates
        this.liveDataObserver = barcodeList -> {
            if (barcodeList != null) {
                // Update internal list
                barcodes.clear();
                barcodes.addAll(barcodeList);
                // Notify UI of change
                notifyDataSetChanged();
            }
        };

        // Observe LiveData - adapter will react to all changes
        liveData.observeForever(liveDataObserver);
    }

    /**
     * Renders a barcode item in the list using ViewBinding
     */
    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ListBarcodeLayoutBinding binding;

        // Reuse views for performance
        if (convertView == null) {
            binding = ListBarcodeLayoutBinding.inflate(
                    LayoutInflater.from(context), parent, false);
            convertView = binding.getRoot();
            convertView.setTag(binding);
        } else {
            binding = (ListBarcodeLayoutBinding) convertView.getTag();
        }

        // Populate view with data — no findViewById needed
        Barcode barcode = getItem(position);
        if (barcode == null) {
            return convertView;
        }
        binding.txtBarcodeData.setText(new String(barcode.getBarcodeData()));
        binding.txtBarcodeType.setText(BarcodeTypes.getBarcodeTypeName(barcode.getBarcodeType()));
        binding.txtBarcodeCounter.setText(String.valueOf(position + 1));
        binding.txtBarcodeLength.setText(context.getString(
                R.string.barcode_characters_count,
                barcode.getBarcodeData().length
        ));

        return convertView;
    }

    @Nullable
    @Override
    public Barcode getItem(int position) {
        if (position < 0 || position >= barcodes.size()) {
            return null;
        }
        return barcodes.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    /**
     * Returns number of items in the list
     */
    @Override
    public int getCount() {
        return barcodes.size();
    }

    /**
     * Cleanup - must be called in onDestroyView() to remove observer
     * Failure to cleanup can cause memory leaks
     */
    public void cleanup() {
        if (liveDataObserver != null) {
            liveData.removeObserver(liveDataObserver);
            liveDataObserver = null;
        }
    }
}
