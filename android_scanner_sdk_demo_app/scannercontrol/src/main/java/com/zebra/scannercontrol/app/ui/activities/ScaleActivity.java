package com.zebra.scannercontrol.app.ui.activities;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.navigation.NavigationView;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityScaleBinding;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.ScaleUiState;
import com.zebra.scannercontrol.app.viewmodels.ScaleViewModel;

import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.zebra.scannercontrol.DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_DISABLE_SCALE;
import static com.zebra.scannercontrol.DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_ENABLE_SCALE;
import static com.zebra.scannercontrol.DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RESET_SCALE;
import static com.zebra.scannercontrol.DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_ZERO_SCALE;
import static com.zebra.scannercontrol.app.helpers.Constants.*;

public class ScaleActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener, ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {

    /** Wait between successive live weight reads. */
    private static final long LIVE_WEIGHT_POLL_INTERVAL_MS = 500;

    Menu menu;
    MenuItem pairNewScannerMenu;
    private int scannerID;
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService scaleCommandExecutor = Executors.newSingleThreadExecutor();
    private ScaleViewModel viewModel;
    private ActivityScaleBinding binding;
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    /**
     * Initializes the scale screen, toolbar, drawer, and scale controls.
     */
    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityScaleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(ScaleViewModel.class);
        viewModel.loadScannerInfo(getIntent());

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        Toolbar subActionBar = binding.appBar.subActionbar;
        setSupportActionBar(subActionBar);
        binding.appBar.contentScale.scaleEnableSwitch.setChecked(true);

        binding.appBar.contentScale.liveWeightEnableSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (binding.appBar.contentScale.liveWeightEnableSwitch.isChecked()) {
                binding.appBar.contentScale.readWeightButton.setEnabled(false);
                viewModel.setLiveWeightEnabled(true);
                liveWeight();
            } else {
                binding.appBar.contentScale.readWeightButton.setEnabled(true);
                viewModel.setLiveWeightEnabled(false);
            }
        });

        binding.appBar.contentScale.scaleEnableSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (binding.appBar.contentScale.scaleEnableSwitch.isChecked()) {
                enableScale();
                binding.appBar.contentScale.readWeightButton.setEnabled(true);
                binding.appBar.contentScale.zeroScaleButton.setEnabled(true);
                binding.appBar.contentScale.resetScaleButton.setEnabled(true);
                binding.appBar.contentScale.liveWeightEnableSwitch.setEnabled(true);

            } else {
                disableScale();
                binding.appBar.contentScale.liveWeightEnableSwitch.setEnabled(false);
                binding.appBar.contentScale.readWeightButton.setEnabled(false);
                binding.appBar.contentScale.zeroScaleButton.setEnabled(false);
                binding.appBar.contentScale.resetScaleButton.setEnabled(false);
            }
        });

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(R.string.scale);
        }

        DrawerLayout drawer = binding.drawerLayout;
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = binding.navView;
        UIEnhancer.enableEdgeForNavigationDrawer(navigationView, this);
        navigationView.setNavigationItemSelectedListener(this);
        menu = navigationView.getMenu();
        pairNewScannerMenu = menu.findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        scannerID = viewModel.getScannerId();
        addDevConnectionsDelegate(this);
    }

    /**
     * Shuts down the scale command executor when the activity is destroyed.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        scaleCommandExecutor.shutdown();
    }

    /**
     * Stops live weight updates when leaving the screen via back navigation.
     */
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        viewModel.setLiveWeightEnabled(false);
    }

    /**
     * Unregisters delegates and stops live weight updates while paused.
     */
    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
        viewModel.setLiveWeightEnabled(false);
    }

    /**
     * Restores delegates and updates the scale availability UI when resumed.
     */
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadScannerInfo(getIntent());
        scannerID = viewModel.getScannerId();
        addDevConnectionsDelegate(this);
        viewModel.setLiveWeightEnabled(false);
        if (viewModel.isScaleAvailable()) {
            binding.appBar.contentScale.layoutScale.setVisibility(View.VISIBLE);
            binding.appBar.contentScale.txtNoScale.setVisibility(View.GONE);
        } else {
            binding.appBar.contentScale.txtNoScale.setVisibility(View.VISIBLE);
            binding.appBar.contentScale.layoutScale.setVisibility(View.GONE);
        }
        renderWeightState();
    }

    private void renderWeightState() {
        ScaleUiState uiState = viewModel.getUiState();
        binding.appBar.contentScale.txtWeightMeasured.setText(uiState.getWeightMeasured());
        binding.appBar.contentScale.txtWeightUnit.setText(uiState.getWeightUnit());
        binding.appBar.contentScale.txtWeightStatus.setText(uiState.getWeightStatus());
    }

    /**
     * Reads the current weight once and updates the UI asynchronously.
     */
    private void executeReadWeightAsync(int scannerId, String inXml) {
        CustomProgressDialog progressDialog = new CustomProgressDialog(ScaleActivity.this, "Execute Command...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        scaleCommandExecutor.execute(() -> {
            StringBuilder sbOutXml = new StringBuilder();
            boolean result = executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_READ_WEIGHT, inXml, sbOutXml, scannerId);
            if (result) {
                try {
                    viewModel.parseWeightResponse(sbOutXml.toString(), WEIGHT_STATUS_XML_ELEMENT, TAG);
                } catch (Exception e) {
                    Log.e(TAG, e.toString());
                }
            }
            mainThreadHandler.post(() -> {
                renderWeightState();
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            });
        });
    }

    /**
     * Continuously reads live weight values while live mode is enabled.
     */
    private void executeLiveWeightAsync(int scannerId, String inXml) {
        scaleCommandExecutor.execute(() -> {
            try {
                do {
                    StringBuilder sbOutXml = new StringBuilder();
                    if (executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_READ_WEIGHT, inXml, sbOutXml, scannerId)) {
                        try {
                            viewModel.parseWeightResponse(sbOutXml.toString(), "status", TAG);
                            mainThreadHandler.post(this::renderWeightState);
                        } catch (IOException | XmlPullParserException e) {
                            Log.e(TAG, e.toString());
                        }
                    }
                    // Throttle every iteration, not just successful ones, so a command that
                    // fails without any I/O does not turn this into a busy loop.
                    TimeUnit.MILLISECONDS.sleep(LIVE_WEIGHT_POLL_INTERVAL_MS);
                } while (viewModel.isLiveWeightEnabled());
            } catch (InterruptedException e) {
                // Leave the loop on interrupt. Re-arming the flag and continuing would make
                // every subsequent sleep() throw immediately, losing the throttle for good.
                Thread.currentThread().interrupt();
            }
        });
    }

    /**
     * Starts continuous live weight reading for the active scanner.
     */
    public void liveWeight() {
        if (viewModel.hasValidScannerId()) {
            executeLiveWeightAsync(scannerID, viewModel.buildScaleCommandXml());
        } else {
            Toast.makeText(this, Constants.INVALID_SCANNER_ID_MSG, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Reads the current scale weight once.
     */
    public void readWeight(View view) {
        if (viewModel.hasValidScannerId()) {
            executeReadWeightAsync(scannerID, viewModel.buildScaleCommandXml());
        } else {
            Toast.makeText(this, Constants.INVALID_SCANNER_ID_MSG, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Sends the zero-scale command to the scanner.
     */
    public void zeroScale(View view) {
        StringBuilder sb = new StringBuilder();
        if (viewModel.hasValidScannerId()) {
            AppStateManager.sdkHandler.dcssdkExecuteCommandOpCodeInXMLForScanner(DCSSDK_ZERO_SCALE, viewModel.buildScaleCommandXml(), sb, scannerID);
        }
    }

    /**
     * Sends the reset-scale command to the scanner.
     */
    public void resetScale(View view) {
        StringBuilder sb = new StringBuilder();
        if (viewModel.hasValidScannerId()) {
            AppStateManager.sdkHandler.dcssdkExecuteCommandOpCodeInXMLForScanner(DCSSDK_RESET_SCALE, viewModel.buildScaleCommandXml(), sb, scannerID);
        }
    }

    /**
     * Enables the scale and clears the current UI values.
     */
    public void enableScale() {
        clearText();
        StringBuilder sb = new StringBuilder();
        if (viewModel.hasValidScannerId()) {
            AppStateManager.sdkHandler.dcssdkExecuteCommandOpCodeInXMLForScanner(DCSSDK_ENABLE_SCALE, viewModel.buildScaleCommandXml(), sb, scannerID);
        }
    }

    /**
     * Disables the scale and clears the current UI values.
     */
    public void disableScale() {
        clearText();
        StringBuilder sb = new StringBuilder();
        if (viewModel.hasValidScannerId()) {
            AppStateManager.sdkHandler.dcssdkExecuteCommandOpCodeInXMLForScanner(DCSSDK_DISABLE_SCALE, viewModel.buildScaleCommandXml(), sb, scannerID);
        }
    }

    /**
     * Clears the displayed scale text fields.
     */
    public void clearText() {
        viewModel.clearWeightState();
        renderWeightState();
    }

    /**
     * Handles navigation drawer actions for scale-related flows.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent navigateActivity;
        if (id == R.id.nav_pair_device) {
            disconnect(scannerID);
            appStateManager.getScannerState().getBarcodeDataList().clear();
            appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            finish();
            navigateActivity = new Intent(ScaleActivity.this, HomeActivity.class);
            startActivity(navigateActivity);

        } else if (id == R.id.nav_devices) {
            navigateActivity = new Intent(this, ScannersActivity.class);
            startActivity(navigateActivity);
        } else if (id == R.id.nav_find_cabled_scanner) {
            AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
            alertDialog.setTitle("This will disconnect your current scanner");
            alertDialog.setPositiveButton("Continue", (dialog, arg) -> {
                disconnect(scannerID);
                appStateManager.getScannerState().getBarcodeDataList().clear();
                appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
                finish();
                Intent intent = new Intent(ScaleActivity.this, FindCabledScannerActivity.class);
                startActivity(intent);
            });

            alertDialog.setNegativeButton("Cancel", (dialog, arg) -> {
            });
            alertDialog.show();
        } else if (id == R.id.nav_connection_help) {
            navigateActivity = new Intent(this, ConnectionHelpActivity.class);
            startActivity(navigateActivity);
        } else if (id == R.id.nav_settings) {
            navigateActivity = new Intent(this, SettingsActivity.class);
            startActivity(navigateActivity);
        } else if (id == R.id.nav_about) {
            navigateActivity = new Intent(this, AboutActivity.class);
            startActivity(navigateActivity);
        }

        DrawerLayout drawerLayout = binding.drawerLayout;
        drawerLayout.closeDrawer(GravityCompat.START);
        drawerLayout.setSelected(true);
        return true;
    }

    /**
     * Receives scanner appearance callbacks required by the delegate.
     */
    @Override
    public boolean scannerHasAppeared(int scannerID) {
        return false;
    }

    /**
     * Receives scanner disappearance callbacks required by the delegate.
     */
    @Override
    public boolean scannerHasDisappeared(int scannerID) {
        return false;
    }

    /**
     * Receives scanner connection callbacks required by the delegate.
     */
    @Override
    public boolean scannerHasConnected(int scannerID) {
        return false;
    }

    /**
     * Clears scanner state and returns to the home screen on disconnect.
     */
    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        appStateManager.getScannerState().getBarcodeDataList().clear();
        this.finish();
        appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
        Intent intent = new Intent(ScaleActivity.this, HomeActivity.class);
        startActivity(intent);
        return true;
    }


}

