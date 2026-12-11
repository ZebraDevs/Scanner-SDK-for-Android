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
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.navigation.NavigationView;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.RMDAttributes;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityLedBinding;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.LEDViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LEDActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener,ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate  {

    private int scannerID;
    Menu menu;
    MenuItem pairNewScannerMenu;
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService ledCommandExecutor = Executors.newSingleThreadExecutor();
    private LEDViewModel viewModel;
    private ActivityLedBinding binding;
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    /**
     * Initializes the LED control screen, toolbar, drawer, and scanner state.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLedBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(LEDViewModel.class);
        viewModel.loadScannerInfo(getIntent());

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        Toolbar subActionBar = binding.appBar.subActionbar;
        setSupportActionBar(subActionBar);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar!=null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(R.string.title_activity_led);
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

        if (!viewModel.areAmberAndRedRowsEnabled()) {
            binding.appBar.contentLedControl.tblRowAmberLed.setEnabled(false);
            binding.appBar.contentLedControl.tblRowRedLed.setEnabled(false);
        }
    }

    /**
     * Shuts down the LED command executor when the activity is destroyed.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        ledCommandExecutor.shutdown();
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
     * Turns the green LED on.
     */
    public void greenLEDOnClicked(View view) {
        prepareInXML(RMDAttributes.RMD_ATTR_VALUE_ACTION_LED_GREEN_ON);
    }

    /**
     * Turns the green LED off.
     */
    public void greenLEDOffClicked(View view) {
        prepareInXML(RMDAttributes.RMD_ATTR_VALUE_ACTION_LED_GREEN_OFF);
    }

    /**
     * Turns the secondary LED on, adapting behavior for CS4070 scanners.
     */
    public void otherLEDOnClicked(View view) {
        prepareInXML(viewModel.resolveOtherLedOnValue());
    }

    /**
     * Turns the secondary LED off, adapting behavior for CS4070 scanners.
     */
    public void otherLEDOffClicked(View view) {
        prepareInXML(viewModel.resolveOtherLedOffValue());
    }

    /**
     * Turns the red LED on, adapting behavior for CS4070 scanners.
     */
    public void redLEDOnClicked(View view) {
        prepareInXML(viewModel.resolveRedLedOnValue());
    }

    /**
     * Turns the red LED off, adapting behavior for CS4070 scanners.
     */
    public void redLEDOffClicked(View view) {
        prepareInXML(viewModel.resolveRedLedOffValue());
    }

    // Executes the LED command using the current scanner transport while keeping UI work on the main thread.
    private void runLedActionAsync(int scannerId, String inXML) {
        CustomProgressDialog progressDialog = new CustomProgressDialog(LEDActivity.this, "Execute Command...");
        progressDialog.show();
        ledCommandExecutor.execute(() -> {
            boolean result;
            if (viewModel.isCs4070Scanner()) {
                result = executeSSICommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, inXML, null, scannerId);
            } else {
                result = executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, inXML, null, scannerId);
            }

            mainThreadHandler.post(() -> {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                if (!result) {
                    Toast.makeText(LEDActivity.this, "Cannot perform LED Action", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    /**
     * Executes an LED action for the current scanner when the ID is valid.
     */
    private void performLedAction(String inXML) {
        if (viewModel.hasValidScannerId()) {
            runLedActionAsync(scannerID, inXML);
        } else {
            Toast.makeText(this, "Invalid scanner ID", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Builds the LED action XML payload and sends it to the scanner.
     */
    private void prepareInXML(int value){
        performLedAction(viewModel.buildLedActionXml(value));
    }

    /**
     * Restores connection delegates when the screen resumes.
     */
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadScannerInfo(getIntent());
        scannerID = viewModel.getScannerId();
        addDevConnectionsDelegate(this);
    }


    /**
     * Handles navigation drawer actions for LED-related flows.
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
            intent = new Intent(LEDActivity.this, HomeActivity.class);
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
                Intent intent1 = new Intent(LEDActivity.this, FindCabledScannerActivity.class);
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
     * Updates UI state when the scanner connects.
     */
    @Override
    public boolean scannerHasConnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        return false;
    }

    /**
     * Clears scanner state and closes the screen when the scanner disconnects.
     */
    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        appStateManager.getScannerState().getBarcodeDataList().clear();
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);
        this.finish();
        return true;
    }

    /**
     * Unregisters connection delegates while the screen is paused.
     */
    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
    }
}
