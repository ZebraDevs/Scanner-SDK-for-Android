package com.zebra.scannercontrol.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.View;

import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.databinding.ActivityAvailableScannerBinding;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.AvailableScannerViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AvailableScannerActivity extends BaseActivity {

    private static final ExecutorService CONNECT_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final String CONNECT_PROGRESS_MESSAGE = "Connect To scanner...";

    private int scannerId;

    private AvailableScannerViewModel viewModel;
    private ActivityAvailableScannerBinding binding;
    private CustomProgressDialog progressDialog;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    /**
     * Initializes the available scanner screen and loads scanner details.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAvailableScannerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.enableEdgeToEdge(binding.linearAvailableScanner);
        UIEnhancer.configureOrientation(this);

        viewModel = new ViewModelProvider(this).get(AvailableScannerViewModel.class);
        viewModel.loadScannerInfo(getIntent());
        binding.availableScannerName.setText(viewModel.getScannerName());
        scannerId = viewModel.getScannerId();
        if (scannerId != -1) {
            binding.availableScannerID.setText(String.valueOf(scannerId));
        }
    }

    /**
     * Inflates the action bar menu for this screen.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.no_items, menu);
        return true;
    }

    /**
     * Method to connect to a scanner
     * @param view - Button clicked
     */
    public void connectToScanner(View view) {
        new ScannerConnectionTask(scannerId).execute();
    }

    /**
     * Displays a progress dialog while the scanner is connecting.
     */
    private void showProgressDialog() {
        progressDialog = new CustomProgressDialog(AvailableScannerActivity.this, CONNECT_PROGRESS_MESSAGE);
        progressDialog.show();
    }

    /**
     * Handles the connection result and closes the progress dialog.
     */
    private void handleScannerConnectionResult(boolean isConnected) {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
        finishWithResult(isConnected);
    }

    /**
     * Returns the connection result back to the calling screen.
     */
    private void finishWithResult(boolean isConnected) {
        Intent returnIntent = new Intent();
        if (isConnected) {
            setResult(RESULT_OK, returnIntent);
            viewModel.populateResultIntent(returnIntent);
        } else {
            setResult(RESULT_CANCELED, returnIntent);
        }
        finish();
    }

    /**
     * Starts the scanner connection flow on a background thread.
     */
    private class ScannerConnectionTask {
        private final int scannerId;

        private ScannerConnectionTask(int scannerId) {
            this.scannerId = scannerId;
        }

        private void execute() {
            showProgressDialog();
            CONNECT_EXECUTOR.execute(() -> {
                DCSSDKDefs.DCSSDK_RESULT result = connect(scannerId);
                boolean isConnected = result == DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_SUCCESS;
                mainHandler.post(() -> handleScannerConnectionResult(isConnected));
            });
        }
    }
}
