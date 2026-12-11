package com.zebra.scannercontrol.app.ui.activities;

import android.app.Dialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.BarCodeView;
import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityFindCabledScannerBinding;
import com.zebra.scannercontrol.app.databinding.DialogMultipleSnapiScannersBinding;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.FindCabledScannerViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FindCabledScannerActivity extends BaseActivity implements ScannerAppEngine.IScannerAppEngineDevListDelegate {

    private static final ExecutorService CONNECT_EXECUTOR = Executors.newSingleThreadExecutor();

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private CustomProgressDialog progressDialog;
    Dialog dialog;
    private FindCabledScannerViewModel viewModel;
    private ActivityFindCabledScannerBinding binding;
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    /**
     * Initializes the cabled scanner screen and evaluates current SNAPI scanner state.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFindCabledScannerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(FindCabledScannerViewModel.class);
        UIEnhancer.enableEdgeToEdge(binding.linearFindCabledScanner);
        UIEnhancer.configureOrientation(this);

        refreshSnapiList();

        handleSnapiScannerState(true);
    }

    /**
     * Displays the SNAPI pairing barcode in the barcode container.
     */
    private void getSnapiBarcode() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
        BarCodeView barCodeView = AppStateManager.sdkHandler.dcssdkGetUSBSNAPIWithImagingBarcode();
        applyBarcodeSize(barCodeView);
        binding.snapiBarcode.addView(barCodeView, layoutParams);
    }

    /**
     * Applies a screen-size-aware barcode size to the given barcode view.
     */
    private void applyBarcodeSize(BarCodeView barCodeView) {
        Display display = getWindowManager().getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        int width = size.x;
        int orientation = this.getResources().getConfiguration().orientation;
        FindCabledScannerViewModel.BarcodeSize barcodeSize =
                viewModel.calculateBarcodeSize(width, orientation, getDeviceScreenSize());
        barCodeView.setSize(barcodeSize.getWidth(), barcodeSize.getHeight());
    }

    /**
     * Refreshes the list of currently available SNAPI scanners.
     */
    private void refreshSnapiList() {
        updateScannersList();
        viewModel.refreshSnapiList(getActualScannersList());
    }

    /**
     * Routes the UI flow based on whether zero, one, or many SNAPI scanners are available.
     */
    private void handleSnapiScannerState(boolean showMultipleScannerDialog) {
        if (viewModel.hasNoSnapiScanners()) {
            // No SNAPI Scanners
            getSnapiBarcode();
        } else if (viewModel.hasMultipleSnapiScanners()) {
            // Multiple SNAPI scanners.
            if (showMultipleScannerDialog) {
                showMultipleSnapiScannersDialog();
            } else {
                Intent intent = new Intent(this, ScannersActivity.class);
                startActivity(intent);
            }
        } else {
            DCSScannerInfo scannerInfo = viewModel.getSingleSnapiScanner();
            if (scannerInfo != null) {
                handleSingleSnapiScanner(scannerInfo);
            }
        }
    }

    /**
     * Handles the single-SNAPI-scanner case by navigating or connecting as needed.
     */
    private void handleSingleSnapiScanner(DCSScannerInfo scannerInfo) {
        if (viewModel.shouldNavigateToActiveScanner(scannerInfo)) {
            // Available scanner is active. Navigate to active scanner
            HomeActivity.isSystemBTShown = true;
            finish();
        } else {
            // Try to connect available scanner
            connectToSnapiScanner(scannerInfo);
        }
    }

    /**
     * Connects to the selected SNAPI scanner on a background thread.
     */
    private void connectToSnapiScanner(DCSScannerInfo scannerInfo) {
        showProgressDialog();
        CONNECT_EXECUTOR.submit(() -> {
            boolean isConnected = viewModel.isConnectionSuccessful(connect(scannerInfo.getScannerID()));
            mainHandler.post(() -> handleScannerConnectionResult(isConnected));
        });
    }

    /**
     * Shows the progress dialog while a SNAPI connection attempt is running.
     */
    private void showProgressDialog() {
        if (!isFinishing()) {
            progressDialog = new CustomProgressDialog(FindCabledScannerActivity.this, "Connecting To scanner. Please Wait...");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }
    }

    /**
     * Handles the result of a SNAPI scanner connection attempt.
     */
    private void handleScannerConnectionResult(boolean isConnected) {
        dismissProgressDialog();
        if (isActivityUnavailable()) {
            return;
        }

        Intent returnIntent = new Intent();
        if (!isConnected) {
            setResult(RESULT_CANCELED, returnIntent);
            Toast.makeText(getApplicationContext(), "Unable to communicate with scanner", Toast.LENGTH_SHORT).show();
            getSnapiBarcode();
        }
    }

    /**
     * Dismisses the connection progress dialog if it is currently visible.
     */
    private void dismissProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    /**
     * Returns whether this activity is no longer available for UI updates.
     */
    private boolean isActivityUnavailable() {
        return isFinishing();
    }

    /**
     * Shows a dialog when multiple SNAPI scanners are detected.
     */
    private void showMultipleSnapiScannersDialog() {
        dialog = new Dialog(FindCabledScannerActivity.this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        DialogMultipleSnapiScannersBinding dialogBinding =
                DialogMultipleSnapiScannersBinding.inflate(getLayoutInflater());
        dialog.setContentView(dialogBinding.getRoot());

        dialogBinding.btnContinue.setOnClickListener(v -> {
            dialog.dismiss();
            dialog = null;
            Intent intent = new Intent(getBaseContext(), ScannersActivity.class);
            intent.putExtra(Constants.LAUNCH_FROM_FCS, true);
            startActivity(intent);
        });

        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    /**
     * Calculates the approximate physical screen size in inches.
     */
    private double getDeviceScreenSize() {
        double screenInches = 0;
        WindowManager windowManager = getWindowManager();
        Display display = windowManager.getDefaultDisplay();
        int mWidthPixels;
        int mHeightPixels;

        try {
            Point realSize = new Point();
            Display.class.getMethod("getRealSize", Point.class).invoke(display, realSize);
            mWidthPixels = realSize.x;
            mHeightPixels = realSize.y;
            DisplayMetrics dm = new DisplayMetrics();
            getWindowManager().getDefaultDisplay().getMetrics(dm);
            double x = Math.pow(mWidthPixels/dm.xdpi,2);
            double y = Math.pow(mHeightPixels/dm.ydpi,2);
            screenInches = Math.sqrt(x+y);
        } catch (Exception ignored) {
        }
        return screenInches;
    }


    /**
     * Unregisters list delegates and closes the screen when the app backgrounds.
     */
    @Override
    protected void onPause() {
        super.onPause();
        removeDevListDelegate(this);
        if(progressDialog != null && progressDialog.isShowing()){
            progressDialog.dismiss();
        }
        if (viewModel.shouldFinishWhenBackgrounded(isInBackgroundMode(getApplicationContext()))) {
            HomeActivity.isSystemBTShown = true;
            finish();
        }
    }

    /**
     * Restores the scanner list delegate when the screen resumes.
     */
    @Override
    protected void onResume() {
        super.onResume();
        addDevListDelegate(this);
    }

    /**
     * Regenerates the displayed SNAPI barcode when configuration changes.
     */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        getSnapiBarcode();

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
     * Handles action bar item selections such as the Up button.
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.

        if (viewModel.shouldHandleNavigateUp(item.getItemId())) {
            onBackPressed();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Returns to the active scanner screen when a scanner is already connected.
     */
    @Override
    public void onBackPressed() {
        if(viewModel.shouldOpenActiveScannerOnBack(appStateManager.getAnyScannerConnectedStatus())){
            Intent intent = new Intent(FindCabledScannerActivity.this, ActiveScannerActivity.class);
            intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentConnectedScanner().getScannerName());
            intent.putExtra(Constants.SCANNER_ADDRESS, appStateManager.getScannerState().getCurrentConnectedScanner().getScannerHWSerialNumber());
            intent.putExtra(Constants.SCANNER_ID, appStateManager.getScannerState().getCurrentConnectedScanner().getScannerID());
            intent.putExtra(Constants.SCANNER_TYPE, appStateManager.getScannerState().getCurrentScannerType());
            intent.putExtra(Constants.AUTO_RECONNECTION, appStateManager.getScannerState().getCurrentConnectedScanner().isAutoCommunicationSessionReestablishment());
            intent.putExtra(Constants.CONNECTED, true);
            startActivity(intent);
        }else {
            super.onBackPressed();
        }
    }

    /**
     * Refreshes the SNAPI list and updates the screen when scanner data changes.
     */
    @Override
    public boolean scannersListHasBeenUpdated() {
        refreshSnapiList();
        handleSnapiScannerState(false);
        return true;
    }
}
