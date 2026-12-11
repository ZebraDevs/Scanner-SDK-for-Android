package com.zebra.scannercontrol.app.ui.activities;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import com.google.android.material.navigation.NavigationView;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityVibrationFeedbackBinding;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.VibrationFeedbackViewModel;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class VibrationFeedbackActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener,ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {
    Menu menu;
    MenuItem pairNewScannerMenu;
    private int scannerID;
    static Future<?> cmdExecTask = null;
    private VibrationFeedbackViewModel viewModel;
    private ActivityVibrationFeedbackBinding binding;
    private final ExecutorService backgroundExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVibrationFeedbackBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(VibrationFeedbackViewModel.class);
        viewModel.loadScannerInfo(getIntent());
        UIEnhancer.configureOrientation(this);

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        setSupportActionBar(binding.appBar.subActionbar);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(R.string.title_activity_vibration_feedback);
        }

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, binding.drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        binding.drawerLayout.setDrawerListener(toggle);
        toggle.syncState();

        UIEnhancer.enableEdgeForNavigationDrawer(binding.navView, this);
        binding.navView.setNavigationItemSelectedListener(this);
        menu = binding.navView.getMenu();
        pairNewScannerMenu = menu.findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        scannerID = viewModel.getScannerId();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        backgroundExecutor.shutdown();
    }


    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        addDevConnectionsDelegate(this);

        binding.appBar.contentVibrationFeedback.layoutVibrationFeedback.setVisibility(View.VISIBLE);
        binding.appBar.contentVibrationFeedback.txtNoPagerMotor.setVisibility(View.GONE);
        fetchVibrationStatus();
    }

    private boolean isPagerMotorAvailable() {
        String in_xml = viewModel.buildPagerMotorAttributeRequestXml();
        StringBuilder outXML = new StringBuilder();
        cmdExecTask = runScannerCommandAsync(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, in_xml, outXML);
        try {
            cmdExecTask.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        return viewModel.isPagerMotorPresent(outXML);
    }

    private void fetchVibrationStatus() {
        NumberPicker vibrationPicker = binding.appBar.contentVibrationFeedback.vibrationDurationPicker;
        vibrationPicker.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
        vibrationPicker.setDisplayedValues(getResources().getStringArray(R.array.vibration_durations));
        vibrationPicker.setMaxValue(7);
        vibrationPicker.setMinValue(0);
        updateUI();
        binding.appBar.contentVibrationFeedback.switchVibration.setOnCheckedChangeListener((buttonView, isChecked) -> {
            changeVibrationOnOffTableRow(isChecked);
            setDurationEnable(isChecked);
            setVibrationStatus(isChecked);
        });
    }

    private void setVibrationStatus(boolean isChecked) {
        String in_xml = viewModel.buildVibrationStatusSetRequestXml(isChecked);
        StringBuilder outXML = new StringBuilder();
        cmdExecTask = runScannerCommandAsync(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET, in_xml, outXML);
    }

    private void updateUI() {
        boolean vibrationStatus = getVibrationStatus();
        binding.appBar.contentVibrationFeedback.switchVibration.setChecked(vibrationStatus);
        changeVibrationOnOffTableRow(vibrationStatus);
        binding.appBar.contentVibrationFeedback.vibrationDurationPicker.setValue(7);
        setDurationEnable(vibrationStatus);
    }

    private void setDurationEnable(boolean enable) {
        binding.appBar.contentVibrationFeedback.vibrationDurationPicker.setEnabled(enable);
        TextView txtVibrationDuration = binding.appBar.contentVibrationFeedback.vibrationDuration;
        txtVibrationDuration.setEnabled(enable);
        if (enable) {
            txtVibrationDuration.setTextColor(ContextCompat.getColor(this, R.color.font_color));
        } else {
            txtVibrationDuration.setTextColor(ContextCompat.getColor(this, R.color.inactive_text));
        }
        binding.appBar.contentVibrationFeedback.btnTestVibration.setEnabled(enable);
    }

    private void changeVibrationOnOffTableRow(boolean vibrationStatus) {
        TextView txtVibration = binding.appBar.contentVibrationFeedback.txtVibration;
        if (vibrationStatus) {
            txtVibration.setTextColor(ContextCompat.getColor(this, R.color.font_color));
        } else {
            txtVibration.setTextColor(ContextCompat.getColor(this, R.color.inactive_text));
        }
    }

    public boolean getVibrationStatus() {
        String inXml = viewModel.buildVibrationStatusGetRequestXml();
        StringBuilder outXML = new StringBuilder();
        cmdExecTask = runScannerCommandAsync(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, inXml, outXML);
        try {
            cmdExecTask.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        return viewModel.parseVibrationStatus(outXML);
    }

    public int getVibrationDuration() {
        String in_xml = viewModel.buildVibrationDurationGetRequestXml();
        StringBuilder outXML = new StringBuilder();
        cmdExecTask = runScannerCommandAsync(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, in_xml, outXML);
        try {
            cmdExecTask.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        return viewModel.parseVibrationDuration(outXML);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent;
        if (id == R.id.nav_pair_device) {
            disconnect(scannerID);
            appStateManager.getScannerState().getBarcodeDataList().clear();
            appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            finish();
            intent = new Intent(VibrationFeedbackActivity.this, HomeActivity.class);
            startActivity(intent);

        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        }else if (id == R.id.nav_find_cabled_scanner) {
            AlertDialog.Builder dlg = new  AlertDialog.Builder(this);
            dlg.setTitle("This will disconnect your current scanner");
            //dlg.setIcon(android.R.drawable.ic_dialog_alert);
            dlg.setPositiveButton("Continue", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int arg) {

                    disconnect(scannerID);
                    appStateManager.getScannerState().getBarcodeDataList().clear();
                    appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
                    finish();
                    Intent intent = new Intent(VibrationFeedbackActivity.this, FindCabledScannerActivity.class);
                    startActivity(intent);
                }
            });

            dlg.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int arg) {

                }
            });
            dlg.show();
        }else if (id == R.id.nav_connection_help) {
            intent = new Intent(this, ConnectionHelpActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_settings) {
            intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_about) {
            intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
        }

        binding.drawerLayout.closeDrawer(GravityCompat.START);
        binding.drawerLayout.setSelected(true);
        return true;
    }

    @Override
    public boolean scannerHasAppeared(int scannerID) {
        return false;
    }

    @Override
    public boolean scannerHasDisappeared(int scannerID) {
        return false;
    }

    @Override
    public boolean scannerHasConnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        return false;
    }

    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        appStateManager.getScannerState().getBarcodeDataList().clear();
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);
        this.finish();
        return true;
    }

    public void vibrateScanner(View view) {
        setDuration();
        String in_xml = viewModel.buildVibrateScannerRequestXml();
        cmdExecTask = runScannerCommandAsync(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_DEVICE_VIBRATION_FEEDBACK, in_xml, null);
    }

    private void setDuration() {
        String in_xml = viewModel.buildVibrationDurationSetRequestXml(getSelectedDurationValue());
        StringBuilder outXML = new StringBuilder();
        cmdExecTask = runScannerCommandAsync(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET, in_xml, outXML);
        try {
            cmdExecTask.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
    }

    int getSelectedDurationValue() {
        return viewModel.getDurationValueAt(binding.appBar.contentVibrationFeedback.vibrationDurationPicker.getValue());
    }

    private Future<?> runScannerCommandAsync(final int scannerId,
                                             final DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode,
                                             final String inXml,
                                             final StringBuilder outXML) {
        final CustomProgressDialog progressDialog = new CustomProgressDialog(VibrationFeedbackActivity.this, "Execute Command...");
        progressDialog.show();
        return backgroundExecutor.submit(() -> {
            final boolean result = executeCommand(opcode, inXml, outXML, scannerId);
            mainThreadHandler.post(() -> {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                if (!result) {
                    Toast.makeText(VibrationFeedbackActivity.this, "Cannot perform the action", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
