package com.zebra.scannercontrol.app.ui.adapters;

import android.app.Activity;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.Observer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.databinding.ListAvailableDeviceLayoutBinding;
import com.zebra.scannercontrol.app.helpers.model.AvailableScanner;
import com.zebra.scannercontrol.app.helpers.model.Barcode;

import java.util.ArrayList;
import java.util.List;

/**
 * AvailableScannerListAdapter - Pure MVVM adapter for displaying available scanners.
 *
 * Pure MVVM Design:
 * - Only works with LiveData - no manual data management
 * - Reactive data binding - UI updates automatically when data changes
 * - No backward compatibility - forces MVVM architecture
 * - ViewHolder pattern for performance
 *
 * Usage (only way):
 * AvailableScannerListAdapter adapter = AvailableScannerListAdapter.create(activity, viewModel.getScanners());
 * listView.setAdapter(adapter);
 *
 * Data flows through ViewModel:
 * - ViewModel.updateScanners(list) → LiveData.setValue() → Adapter observes → ListView updates
 *
 * Created by pndv47 on 7/5/2016.
 * Refactored to pure MVVM (2026)
 */
public class AvailableScannerListAdapter extends ArrayAdapter<Barcode> {
    public static final float DEFAULT_TEXT_SIZE = 12f;
    private static final float BT_SERIAL_TEXT_SIZE = 15f;
    private static final float USB_SNAPI_SERIAL_TEXT_SIZE = 12f;

    private final Activity context;
    private final LayoutInflater inflater;
    private final List<AvailableScanner> availableScanners;
    private final LiveData<List<AvailableScanner>> liveData;
    private final int activeTextColor;
    private final int inactiveTextColor;
    @Nullable
    private Observer<List<AvailableScanner>> liveDataObserver;

    /**
     * Private constructor - use factory method create() instead
     */
    private AvailableScannerListAdapter(@NonNull Activity context,
                                        @NonNull LiveData<List<AvailableScanner>> liveData,
                                        @NonNull List<AvailableScanner> initialData) {
        super(context, R.layout.list_available_device_layout);
        this.context = context;
        this.liveData = liveData;
        this.availableScanners = initialData;
        this.inflater = LayoutInflater.from(context);
        this.activeTextColor = ContextCompat.getColor(context, R.color.font_color);
        this.inactiveTextColor = ContextCompat.getColor(context, R.color.inactive_text);
    }

    /**
     * Factory method - creates adapter with LiveData binding
     *
     * Usage: AvailableScannerListAdapter.create(activity, viewModel.getScanners());
     *
     * @param activity the Activity context
     * @param liveData LiveData containing the scanner list
     * @return adapter bound to the LiveData
     */
    @NonNull
    public static AvailableScannerListAdapter create(@NonNull Activity activity,
                                                     @NonNull LiveData<List<AvailableScanner>> liveData) {
        ArrayList<AvailableScanner> initialData = new ArrayList<>();
        AvailableScannerListAdapter adapter = new AvailableScannerListAdapter(activity, liveData, initialData);
        adapter.bindLiveData();
        return adapter;
    }

    /**
     * Binds adapter to LiveData for reactive updates
     * Updates UI automatically when ViewModel updates the LiveData
     */
    private void bindLiveData() {
        this.liveDataObserver = scannerList -> {
            availableScanners.clear();
            if (scannerList != null && !scannerList.isEmpty()) {
                availableScanners.addAll(scannerList);
            }
            notifyDataSetChanged();
        };

        LifecycleOwner lifecycleOwner = context instanceof LifecycleOwner
                ? (LifecycleOwner) context
                : null;
        if (lifecycleOwner != null) {
            // Prefer lifecycle-aware observation when available.
            liveData.observe(lifecycleOwner, liveDataObserver);
        } else {
            // Fallback keeps behavior on non-lifecycle contexts.
            liveData.observeForever(liveDataObserver);
        }
    }

    /**
     * Renders a scanner item in the list using ViewBinding
     */
    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ListAvailableDeviceLayoutBinding binding;

        // Reuse views for performance
        if (convertView == null) {
            binding = ListAvailableDeviceLayoutBinding.inflate(inflater, parent, false);
            convertView = binding.getRoot();
            convertView.setTag(binding);
        } else {
            binding = (ListAvailableDeviceLayoutBinding) convertView.getTag();
        }

        if (position < 0 || position >= availableScanners.size()) {
            return convertView;
        }

        // Populate view with data — no findViewById needed
        AvailableScanner scanner = availableScanners.get(position);

        binding.chkConnected.setChecked(scanner.isConnected());
        binding.txtScannerName.setText(scanner.getScannerName());
        binding.txtScannerHwSerial.setText(scanner.getScannerAddress());

        // Set icon and text size based on connection type
        if (scanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_BT_NORMAL ||
                scanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_BT_LE) {
            if (scanner.isConnected()) {
                binding.typeIcon.setImageResource(R.drawable.ic_action_bluetooth_connected);
            } else {
                binding.typeIcon.setImageResource(R.drawable.ic_action_bluetooth);
            }
            binding.txtScannerHwSerial.setTextSize(BT_SERIAL_TEXT_SIZE);
        } else if (scanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_SNAPI) {
            binding.typeIcon.setImageResource(R.drawable.ic_action_usb);
            binding.txtScannerHwSerial.setTextSize(USB_SNAPI_SERIAL_TEXT_SIZE);
        } else if (scanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_CDC) {
            binding.typeIcon.setImageResource(R.drawable.ic_action_usb_cdc);
            binding.txtScannerHwSerial.setTextSize(DEFAULT_TEXT_SIZE);
        }

        // Set text color based on connectable state
        int textColor = scanner.isConnectable() ? activeTextColor : inactiveTextColor;
        binding.txtScannerName.setTextColor(textColor);
        binding.txtScannerHwSerial.setTextColor(textColor);

        return convertView;
    }

    /**
     * Returns number of items in the list
     */
    @Override
    public int getCount() {
        return availableScanners.size();
    }

    /**
     * Cleanup - must be called in onDestroy() to remove observer
     * Failure to cleanup can cause memory leaks
     */
    public void cleanup() {
        if (liveDataObserver != null) {
            liveData.removeObserver(liveDataObserver);
            liveDataObserver = null;
        }
    }
}
