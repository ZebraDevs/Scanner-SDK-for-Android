package com.zebra.scannercontrol.app.ui.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import android.widget.TextView;
import android.widget.Toast;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityAssertinfoBinding;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.AssertViewModel;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


/**
 * Created by pndv47 on 1/30/2015.
 */
public class AssertActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener,ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {
    private static final ExecutorService ASSET_INFO_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final String ASSET_INFO_PROGRESS_MESSAGE = "Execute Command...";

    private int scannerID;

    private AssertViewModel viewModel;
    private ActivityAssertinfoBinding binding;

    private Menu menu;
    private MenuItem pairNewScannerMenu;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    /**
     * Initializes the asset information screen and navigation UI.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAssertinfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(AssertViewModel.class);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Toolbar subActionBar = findViewById(R.id.sub_actionbar);
        setSupportActionBar(subActionBar);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar!=null){
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Asset Information");
        }

        DrawerLayout drawer = binding.drawerLayout;
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = binding.navView;
        UIEnhancer.enableEdgeForNavigationDrawer(navigationView, this);
        navigationView.setNavigationItemSelectedListener(this);
        scannerID = getIntent().getIntExtra(Constants.SCANNER_ID, -1);
        menu = navigationView.getMenu();
        pairNewScannerMenu = menu.findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);

        fetchAssertInfo();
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
     * Restores scanner state and refreshes asset information when resumed.
     */
    @Override
    protected void onResume() {
        super.onResume();
        addDevConnectionsDelegate(this);
        viewModel.loadScannerInfo(getIntent());
        String scannerName = viewModel.getScannerName();
        ((TextView) findViewById(R.id.txt_scanner_name)).setText(scannerName != null ? scannerName.trim() : "");
        fetchAssertInfo();
    }

    /**
     * Requests asset information for the currently selected scanner.
     */
    private void fetchAssertInfo() {
        viewModel.loadScannerInfo(getIntent());
        int scannerId = viewModel.getScannerId();
        if (scannerId == -1) {
            Toast.makeText(this, Constants.INVALID_SCANNER_ID_MSG, Toast.LENGTH_SHORT).show();
            return;
        }

        new AssetInfoFetchTask(scannerId, viewModel.createAssetInfoRequestXml()).execute();
    }

    /**
     * Fetches asset information on a background thread and updates the UI.
     */
    private class AssetInfoFetchTask {
        private final int scannerId;
        private final String inXml;

        private AssetInfoFetchTask(int scannerId, String inXml) {
            this.scannerId = scannerId;
            this.inXml = inXml;
        }

        private void execute() {
            CustomProgressDialog progressDialog = new CustomProgressDialog(AssertActivity.this, ASSET_INFO_PROGRESS_MESSAGE);
            progressDialog.setCancelable(false);
            progressDialog.show();

            ASSET_INFO_EXECUTOR.execute(() -> {
                StringBuilder sb = new StringBuilder();
                boolean result = executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, inXml, sb, scannerId);
                if (result) {
                    viewModel.parseAssetInfo(sb.toString());
                    renderAssetInfo();
                }

                mainHandler.post(() -> {
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                });
            });
        }
    }

    private void renderAssetInfo() {
        mainHandler.post(() -> {
            if (viewModel.getModelNumber() != null) {
                ((TextView) findViewById(R.id.txtModel)).setText(viewModel.getModelNumber());
            }
            if (viewModel.getSerialNumber() != null) {
                ((TextView) findViewById(R.id.txtSerial)).setText(viewModel.getSerialNumber());
            }
            if (viewModel.getFirmwareVersion() != null) {
                ((TextView) findViewById(R.id.txtFW)).setText(viewModel.getFirmwareVersion());
            }
            if (viewModel.getDateOfManufacture() != null) {
                ((TextView) findViewById(R.id.txtDOM)).setText(viewModel.getDateOfManufacture());
            }
            if (viewModel.getConfigurationName() != null) {
                ((TextView) findViewById(R.id.txtConfigName)).setText(viewModel.getConfigurationName());
            }
        });
    }

    private void showFindCabledScannerConfirmationDialog() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this);
        dialogBuilder.setTitle("This will disconnect your current scanner");
        dialogBuilder.setPositiveButton("Continue", (dialog, arg) -> {
            disconnect(scannerID);
            AppStateManager.getInstance().getScannerState().getBarcodeDataList().clear();
            AppStateManager.getInstance().getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            finish();
            Intent findCabledScannerIntent = new Intent(AssertActivity.this, FindCabledScannerActivity.class);
            startActivity(findCabledScannerIntent);
        });
        dialogBuilder.setNegativeButton("Cancel", (dialog, arg) -> {
            // Cancel closes the dialog without taking action.
        });
        dialogBuilder.show();
    }

    /**
     * Handles navigation drawer selections for asset-related flows.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent;
        if (id == R.id.nav_pair_device) {
            disconnect(scannerID);
            AppStateManager.getInstance().getScannerState().getBarcodeDataList().clear();
            AppStateManager.getInstance().getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            finish();
            intent = new Intent(AssertActivity.this, HomeActivity.class);
            startActivity(intent);

        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_find_cabled_scanner) {
            showFindCabledScannerConfirmationDialog();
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
        AppStateManager.getInstance().getScannerState().getBarcodeDataList().clear();
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);
        this.finish();
        return true;
    }

}
