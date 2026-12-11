package com.zebra.scannercontrol.app.ui.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import com.google.android.material.navigation.NavigationView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivitySampleBarcodesBinding;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.SampleBarcodesUiState;
import com.zebra.scannercontrol.app.viewmodels.SampleBarcodesViewModel;

public class SampleBarcodesActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener,ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {
    private int scannerID;
    Menu menu;
    MenuItem pairNewScannerMenu;
    private SampleBarcodesViewModel viewModel;
    private ActivitySampleBarcodesBinding binding;
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    /**
     * Initializes the sample barcodes screen, toolbar, drawer, and default selection.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySampleBarcodesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(SampleBarcodesViewModel.class);
        viewModel.loadScannerInfo(getIntent());

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        Toolbar subActionBar = binding.appBar.subActionbar;
        setSupportActionBar(subActionBar);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar!=null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(R.string.title_activity_sample_barcodes);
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
        renderUiState();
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

    private void renderUiState() {
        SampleBarcodesUiState uiState = viewModel.getUiState();
        binding.appBar.contentSampleBarcodes.imgBarcode.setImageResource(uiState.getBarcodeResId());
        binding.appBar.contentSampleBarcodes.radioUpc.setChecked(uiState.isUpcChecked());
        binding.appBar.contentSampleBarcodes.radioCode128.setChecked(uiState.isCode128Checked());
        binding.appBar.contentSampleBarcodes.radioDataMatrix.setChecked(uiState.isDataMatrixChecked());
    }


    /**
     * Handles navigation drawer actions for sample-barcode related flows.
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
            intent = new Intent(SampleBarcodesActivity.this, HomeActivity.class);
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
                Intent intent1 = new Intent(SampleBarcodesActivity.this, FindCabledScannerActivity.class);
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

    /**
     * Updates the sample barcode image based on the selected radio button.
     */
    public void onRadioButtonClicked(View view) {
        int viewId = view.getId();
        if (viewId == R.id.radio_upc) {
            checkUPCA();
        } else if (viewId == R.id.radio_code128) {
            checkCode128();
        } else if (viewId == R.id.radio_data_matrix) {
            checkDM();
        }
    }

    /**
     * Selects and displays the UPC-A sample barcode.
     */
    private void checkUPCA() {
        viewModel.selectUpc();
        renderUiState();
    }

    /**
     * Selects and displays the Code 128 sample barcode.
     */
    private void checkCode128() {
        viewModel.selectCode128();
        renderUiState();
    }

    /**
     * Selects and displays the Data Matrix sample barcode.
     */
    private void checkDM() {
        viewModel.selectDataMatrix();
        renderUiState();
    }
}
