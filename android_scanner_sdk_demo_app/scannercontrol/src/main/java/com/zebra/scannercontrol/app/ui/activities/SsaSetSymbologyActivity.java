package com.zebra.scannercontrol.app.ui.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.navigation.NavigationView;

import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.ui.adapters.HintAdapter;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivitySsaSetSymbologyBinding;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.model.SSASymbologyType;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.SsaSetSymbologyUiState;
import com.zebra.scannercontrol.app.viewmodels.SsaSetSymbologyViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SsaSetSymbologyActivity extends BaseActivity implements AdapterView.OnItemSelectedListener,
        NavigationView.OnNavigationItemSelectedListener, ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {

    private int scannerID;

    public static boolean SSA_SYMBOLOGY_ENABLED_FLAG = false;
    public static SSASymbologyType SSA_ENABLED_SYMBOLOGY_OBJECT = null;

    private MenuItem pairNewScannerMenu;

    private Spinner spinnerSymbologyType;
    private Button btnEnable;
    private TextView textSelectScanner;
    private SsaSetSymbologyViewModel viewModel;
    private ActivitySsaSetSymbologyBinding binding;

    private static final ExecutorService SSA_SYMBOLOGY_EXECUTOR = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    /**
     * Initializes the SSA symbology selection screen and navigation drawer.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySsaSetSymbologyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(SsaSetSymbologyViewModel.class);
        viewModel.loadScannerInfo(getIntent());

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        Toolbar subActionBar = binding.appBar.subActionbar;
        setSupportActionBar(subActionBar);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(R.string.title_activity_scan_speed_analytics);
        }

        DrawerLayout drawer = binding.drawerLayout;
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = binding.navView;
        UIEnhancer.enableEdgeForNavigationDrawer(navigationView, this);
        navigationView.setNavigationItemSelectedListener(this);
        Menu menu = navigationView.getMenu();
        pairNewScannerMenu = menu.findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);

        btnEnable = binding.appBar.contentSsaSetSymbology.btnSsaEnableSymbology;
        textSelectScanner = binding.appBar.contentSsaSetSymbology.textView3;
        spinnerSymbologyType = binding.appBar.contentSsaSetSymbology.spinnerSymbology;
        spinnerSymbologyType.setOnItemSelectedListener(this);

        scannerID = viewModel.getScannerId();
        List<SSASymbologyType> ssaSupportedSymbologyList = new ArrayList<>(viewModel.getSupportedSymbologies());

        HintAdapter adapter = new HintAdapter(this, ssaSupportedSymbologyList, android.R.layout.simple_spinner_item) {
            @Override
            public boolean isEnabled(int position) {
                return position != 0;
            }

            @Override
            public View getDropDownView(int position, View convertView,
                                        @NonNull ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    tv.setTextColor(ContextCompat.getColor(SsaSetSymbologyActivity.this, R.color.inactive_text));
                } else {
                    tv.setTextColor(ContextCompat.getColor(SsaSetSymbologyActivity.this, R.color.font_color));
                }
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSymbologyType.setAdapter(adapter);
        spinnerSymbologyType.setSelection(0);
        renderUiState();
    }

    /**
     * Enables SSA for the selected symbology and opens the analytics screen.
     */
    public void enableSSASymbology(View view) {
        if (viewModel.isEnableButtonEnabled()) {
            SSA_SYMBOLOGY_ENABLED_FLAG = true;
            SSA_ENABLED_SYMBOLOGY_OBJECT = viewModel.getSelectedSymbology();
            resetStatistics();
            setSymbologyConfiguration();
            setThresholdValue();
            displaySSAView();
        }
    }

    /**
     * Refreshes the screen state and registers for scanner connection callbacks.
     */
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadScannerInfo(getIntent());
        scannerID = viewModel.getScannerId();
        addDevConnectionsDelegate(this);

        int ssaStatus = getIntent().getIntExtra(Constants.SSA_STATUS, 0);
        if (ssaStatus == 1) {
            binding.appBar.contentSsaSetSymbology.txtNoSsa.setVisibility(View.VISIBLE);
            binding.appBar.contentSsaSetSymbology.layoutScanSpeedAnalitics.setVisibility(View.GONE);
        } else {
            binding.appBar.contentSsaSetSymbology.layoutScanSpeedAnalitics.setVisibility(View.VISIBLE);
            binding.appBar.contentSsaSetSymbology.txtNoSsa.setVisibility(View.GONE);
        }
    }

    /**
     * Executes an SSA-related scanner command on a background task.
     */
    private void executeSsaCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode, String inXML) {
        new EnableButtonTask(scannerID, opcode, new StringBuilder(), inXML).execute();
    }

    /**
     * Sends the command that clears existing SSA statistics for the selection.
     */
    private void resetStatistics() {
        executeSsaCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET,
                viewModel.buildResetStatisticsXml());
    }

    /**
     * Stores the selected SSA symbology configuration on the scanner.
     */
    private void setSymbologyConfiguration() {
        executeSsaCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_STORE,
                viewModel.buildSymbologyConfigurationXml());
    }

    /**
     * Applies the default SSA threshold value to the scanner.
     */
    private void setThresholdValue() {
        executeSsaCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET, viewModel.buildThresholdValueXml());
    }

    /**
     * Runs SSA configuration commands on a background executor and reports failures.
     */
    private class EnableButtonTask {
        private final int scannerId;
        private final DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode;
        private final StringBuilder outXML;
        private final String inXml;

        EnableButtonTask(int scannerId, DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode, StringBuilder outXML, String inXml) {
            this.scannerId = scannerId;
            this.opcode = opcode;
            this.outXML = outXML;
            this.inXml = inXml;
        }

        /**
         * Submits the scanner command to the background executor and posts the
         * result-handling step back on the main thread.
         */
        void execute() {
            SSA_SYMBOLOGY_EXECUTOR.execute(() -> {
                boolean result = false;
                try {
                    result = executeCommand(opcode, inXml, outXML, scannerId);
                } catch (Exception e) {
                    Log.e(TAG, e.toString());
                }
                if (opcode == DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET && result) {
                    try {
                        Log.i(TAG, outXML.toString());
                    } catch (Exception e) {
                        Log.e(TAG, e.toString());
                    }
                }

                final boolean finalResult = result;
                mainThreadHandler.post(() -> {
                    if (!finalResult) {
                        if (opcode == DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET) {
                            Toast.makeText(SsaSetSymbologyActivity.this, "Cannot perform the action", Toast.LENGTH_SHORT).show();
                        }
                        return;
                    }
                    SSA_SYMBOLOGY_ENABLED_FLAG = true;
                });
            });
        }
    }

    /**
     * Opens the scan speed analytics screen with the selected symbology context.
     */
    public void displaySSAView() {
        Intent intent = new Intent(this, ScanSpeedAnalyticsActivity.class);
        viewModel.populateAnalyticsIntent(intent, getIntent().getStringExtra(Constants.SCANNER_NAME));
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getApplicationContext().startActivity(intent);
    }

    /**
     * Enables the action button only after a valid symbology is selected.
     */
    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        viewModel.onSymbologySelected((SSASymbologyType) spinnerSymbologyType.getSelectedItem(), position);
        renderUiState();
    }

    /**
     * Disables the enable button when no spinner item is selected.
     */
    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        viewModel.onSymbologySelected(null, 0);
        renderUiState();
    }

    private void renderUiState() {
        SsaSetSymbologyUiState uiState = viewModel.getUiState();
        btnEnable.setEnabled(uiState.isEnableButtonEnabled());
        textSelectScanner.setText(uiState.getSelectScannerText());
    }

    /**
     * Handles navigation drawer actions from the SSA symbology screen.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent;
        if (id == R.id.nav_pair_device) {
            disconnect(scannerID);
            appStateManager.getScannerState().getBarcodeDataList().clear();
            appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            finish();
            intent = new Intent(SsaSetSymbologyActivity.this, HomeActivity.class);
            startActivity(intent);

        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_find_cabled_scanner) {
            AlertDialog.Builder dlg = new AlertDialog.Builder(this);
            dlg.setTitle("This will disconnect your current scanner");
            dlg.setPositiveButton("Continue", (dialog, arg) -> {
                disconnect(scannerID);
                appStateManager.getScannerState().getBarcodeDataList().clear();
                appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
                finish();
                Intent intent1 = new Intent(SsaSetSymbologyActivity.this, FindCabledScannerActivity.class);
                startActivity(intent1);
            });
            dlg.setNegativeButton("Cancel", (dialog, arg) -> {
            });
            dlg.show();
        } else if (id == R.id.nav_connection_help) {
            intent = new Intent(this, ConnectionHelpActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_settings) {
            intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_about) {
            intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
        }

        DrawerLayout drawer = binding.drawerLayout;
        drawer.closeDrawer(GravityCompat.START);
        drawer.setSelected(true);
        return true;
    }

    /**
     * Receives scanner appearance callbacks required by the connection delegate.
     */
    @Override
    public boolean scannerHasAppeared(int scannerID) {
        return false;
    }

    /**
     * Receives scanner disappearance callbacks required by the connection delegate.
     */
    @Override
    public boolean scannerHasDisappeared(int scannerID) {
        return false;
    }

    /**
     * Updates the navigation state when the scanner connection is established.
     */
    @Override
    public boolean scannerHasConnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        return false;
    }

    /**
     * Clears shared scanner state when the active scanner disconnects.
     */
    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        appStateManager.getScannerState().getBarcodeDataList().clear();
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);
        this.finish();
        appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
        return true;
    }

    /**
     * Unregisters the connection delegate when the screen is paused.
     */
    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
    }

    /**
     * Resets the shared SSA enabled flag when leaving the analytics flow.
     */
    public static void resetScanSpeedAnalyticSettings() {
        SSA_SYMBOLOGY_ENABLED_FLAG = false;
    }
}
