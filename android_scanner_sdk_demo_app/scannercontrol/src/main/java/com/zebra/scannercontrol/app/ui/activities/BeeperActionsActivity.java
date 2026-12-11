package com.zebra.scannercontrol.app.ui.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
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
import android.view.Display;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.NumberPicker;
import android.widget.SeekBar;
import android.widget.Toast;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityBeeperActionsBinding;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.BeeperActionsUiState;
import com.zebra.scannercontrol.app.viewmodels.BeeperActionsViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BeeperActionsActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener, ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate, SeekBar.OnSeekBarChangeListener {
    private static final ExecutorService BEEPER_EXECUTOR = Executors.newSingleThreadExecutor();

    private NumberPicker beeperPicker;
    private SeekBar seekBarVolume;
    private BeeperActionsViewModel viewModel;
    private MenuItem pairNewScannerMenu;
    private int scannerID;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ActivityBeeperActionsBinding binding;
    private final AppStateManager appStateManager = AppStateManager.getInstance();


    /**
     * Initializes the beeper actions screen and sets up its UI controls.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBeeperActionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(BeeperActionsViewModel.class);
        viewModel.loadScannerInfo(getIntent());
        scannerID = viewModel.getScannerId();

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        Toolbar subActionBar = binding.appBar.subActionbar;
        setSupportActionBar(subActionBar);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar!=null){
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(R.string.title_activity_beeper_actions);
        }

        DrawerLayout drawer = binding.drawerLayout;
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = binding.navView;
        UIEnhancer.enableEdgeForNavigationDrawer(navigationView, this);
        navigationView.setNavigationItemSelectedListener(this);
        pairNewScannerMenu = navigationView.getMenu().findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);

        seekBarVolume = binding.appBar.contentBeeperActions.seekBeeperVolume;
        seekBarVolume.setProgress(loadBeeperVolumeProgress());
        drawLines();
        seekBarVolume.setOnSeekBarChangeListener(this);
    }

    /**
     * Reads the current beeper volume setting from the scanner.
     */
    private int loadBeeperVolumeProgress() {
        StringBuilder outXML = new StringBuilder();
        executeCommand(
                DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET,
                viewModel.createGetBeeperVolumeRequestXml(),
                outXML,
                viewModel.getScannerId());
        int beeperVolumeProgress = viewModel.parseBeeperVolumeProgress(outXML.toString());
        viewModel.updateBeeperVolumeProgress(beeperVolumeProgress);
        return beeperVolumeProgress;
    }

    /**
     * Draws visual tick marks behind the beeper volume seek bar.
     */
    private void drawLines() {
        int indent = 20;

        seekBarVolume.setPadding(indent*2,0,indent*2,0);
        //Get the width of the main view.
        Display display = getWindowManager().getDefaultDisplay();
        Point displaysize = new Point();
        display.getSize(displaysize);
        int width = displaysize.x;
        //set the seekbar maximum (Must be a even number, having a remainder will cause undersirable results)
        //this variable will also determine the number of points on the scale.
        int seekbarmax = 2;

        int seekbarpoints = (width / seekbarmax); //this will determine how many points on the scale there should be on the seekbar


        //Create a new bitmap that is the width of the screen
        Bitmap bitmap = Bitmap.createBitmap(width, 100, Bitmap.Config.ARGB_8888);
        //A new canvas to draw on.
        Canvas canvas = new Canvas(bitmap);


        //a new style of painting - colour and stoke thickness.
        Paint paint = new Paint();
        paint.setColor(ContextCompat.getColor(this, R.color.blue)); //Set the colour to red
        paint.setStyle(Paint.Style.STROKE); //set the style
        paint.setStrokeWidth(10); //Stoke width

        int point = 0; //initiate the point variable
        canvas.drawLine((indent*2), 100, (indent*2), 0, paint);
        point = point + seekbarpoints;
        canvas.drawLine(point, 100, point, 0, paint);
        point = point + seekbarpoints;
        canvas.drawLine(point-(indent*2f), 100, point-(indent*2f), 0, paint);


        //Create a new Drawable
        Drawable d = new BitmapDrawable(getResources(), bitmap);


        //Set the seekbar widgets background to the above drawable.
        seekBarVolume.setBackground(d);
    }

    /**
     * Redraws the seek bar markers when configuration changes.
     */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        drawLines();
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
     * Unregisters connection delegates while the screen is paused.
     */
    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
    }
    /**
     * Restores connection delegates and initializes beeper picker values.
     */
    @Override
    protected void onResume() {
        super.onResume();
        addDevConnectionsDelegate(this);
        viewModel.loadScannerInfo(getIntent());
        scannerID = viewModel.getScannerId();
        beeperPicker = binding.appBar.contentBeeperActions.beeperPicker;
        beeperPicker.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
        beeperPicker.setDisplayedValues(getResources().getStringArray(R.array.beeper_actions));
        beeperPicker.setMaxValue(viewModel.getBeeperPickerMaxValue());
        beeperPicker.setMinValue(viewModel.getBeeperPickerMinValue());
        BeeperActionsUiState uiState = viewModel.getUiState();
        beeperPicker.setValue(uiState.getSelectedActionIndex());
    }

    /**
     * Sends the selected beeper action command to the scanner.
     */
    public void beeperAction(View view) {
        int value = beeperPicker.getValue();
        viewModel.updateSelectedActionIndex(value);
        executeBeeperCommand(
                viewModel.getScannerId(),
                DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION,
                viewModel.createBeeperActionCommandXml(value));
    }

    // Execute the beeper command off the UI thread and keep the same progress/toast behavior.
    private void executeBeeperCommand(int scannerId, DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode, String inXml) {
        CustomProgressDialog progressDialog = new CustomProgressDialog(BeeperActionsActivity.this, "Executing beeper action..");
        progressDialog.show();

        BEEPER_EXECUTOR.execute(() -> {
            StringBuilder outXML = new StringBuilder();
            boolean result;
            if (viewModel.shouldUseSsiCommand()) {
                result = executeSSICommand(opcode, inXml, outXML, scannerId);
            } else {
                result = executeCommand(opcode, inXml, outXML, scannerId);
            }

            mainHandler.post(() -> {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                if (!result) {
                    Toast.makeText(BeeperActionsActivity.this, "Cannot perform beeper action", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    /**
     * Handles navigation drawer selections for beeper-related flows.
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
            intent = new Intent(BeeperActionsActivity.this, HomeActivity.class);
            startActivity(intent);

        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_find_cabled_scanner) {
            AlertDialog.Builder dlg = new  AlertDialog.Builder(this);
            dlg.setTitle("This will disconnect your current scanner");
            dlg.setPositiveButton("Continue", (dialog, arg) -> {
                disconnect(scannerID);
                appStateManager.getScannerState().getBarcodeDataList().clear();
                appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
                finish();
                startActivity(new Intent(BeeperActionsActivity.this, FindCabledScannerActivity.class));
            });

            dlg.setNegativeButton("Cancel", (dialog, arg) -> {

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
     * Receives seek bar progress updates while the user is dragging.
     */
    @Override
    public void onProgressChanged(SeekBar seekBar, int i, boolean b) {

    }

    /**
     * Receives seek bar touch start events.
     */
    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {

    }

    /**
     * Snaps the seek bar to a valid level and sends the new beeper volume.
     */
    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        int snappedProgress = viewModel.snapToSupportedVolumeProgress(seekBar.getProgress());
        seekBar.setProgress(snappedProgress);
        viewModel.updateBeeperVolumeProgress(snappedProgress);
        executeBeeperCommand(
                viewModel.getScannerId(),
                DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET,
                viewModel.createSetBeeperVolumeCommandXml(snappedProgress));
    }
}
