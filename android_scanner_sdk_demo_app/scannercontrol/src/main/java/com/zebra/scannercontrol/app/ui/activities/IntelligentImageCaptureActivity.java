package com.zebra.scannercontrol.app.ui.activities;

import static com.zebra.scannercontrol.DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_STORE;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.navigation.NavigationView;
import com.zebra.barcode.sdk.sms.ConfigurationUpdateEvent;
import com.zebra.scannercontrol.FirmwareUpdateEvent;
import com.zebra.scannercontrol.IDCConfig;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityIdcBinding;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.IntelligentImageCaptureUiState;
import com.zebra.scannercontrol.app.viewmodels.IntelligentImageCaptureViewModel;

public class IntelligentImageCaptureActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener,ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate,ScannerAppEngine.IScannerAppEngineDevEventsDelegate {

    public static Bitmap retrievedSlowestDecodeImage = null;
    private ImageView SnapiImageView;
    TextView barcodeIdc;
    TextView barcodeTypeIdc;
    TextView isoIdc;
    Menu menu;
    MenuItem pairNewScannerMenu;
    private int scannerID;
    private IntelligentImageCaptureViewModel viewModel;
    private ActivityIdcBinding binding;
    String disconnect_current_scanner = "This will disconnect your current scanner";
    String continueTxt = "Continue";
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    /**
     * Initializes the IDC screen, toolbar, drawer, and scanner UI.
     */
    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIdcBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(IntelligentImageCaptureViewModel.class);
        viewModel.loadScannerInfo(getIntent());

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        Toolbar subActionBar = binding.appBar.subActionbar;
        setSupportActionBar(subActionBar);


        ActionBar actionBar = getSupportActionBar();
        if(actionBar!=null){
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(R.string.title_activity_idc);
        }

        DrawerLayout drawer = binding.drawerLayout;
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        setUI();
    }


    /**
     * Toggles whether ISO data is delivered as a binary event.
     */
    public void onCheckboxISOData(View view) {
        if (view.getId() != R.id.checkBoxISO) {
            return;
        }

        boolean checked = ((CheckBox) view).isChecked();
        IDCConfig idcConfig = new IDCConfig();
        idcConfig.setSendIDCDataAsBinaryEventEnabledFlag(checked);
        AppStateManager.sdkHandler.dcssdkSetIDCConfig(idcConfig);

        clearDisplayedData();
    }

    /**
     * Unregisters scanner delegates while the screen is paused.
     */
    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
        removeDevEventsDelegate(this);
    }

    /**
     * Restores connection delegates when the screen resumes.
     */
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadScannerInfo(getIntent());
        addDevConnectionsDelegate(this);
    }

    /**
     * Finds and initializes the views and scanner-related state for this screen.
     */
    private void setUI() {
        SnapiImageView = binding.appBar.contentIdc.imgViewSnapiImage;
        barcodeIdc = binding.appBar.contentIdc.barcodeDataIdc;
        barcodeTypeIdc = binding.appBar.contentIdc.barcodeTypeIdc;
        isoIdc = binding.appBar.contentIdc.txtIsoData;

        NavigationView navigationView = binding.navView;
        UIEnhancer.enableEdgeForNavigationDrawer(navigationView, this);
        navigationView.setNavigationItemSelectedListener(this);
        menu = navigationView.getMenu();
        pairNewScannerMenu = menu.findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        scannerID = viewModel.getScannerId();
        addDevConnectionsDelegate(this);
        addDevEventsDelegate(this);
        renderUiState();
    }

    /**
     * Clears any currently displayed IDC text and image data.
     */
    private void clearDisplayedData() {
        viewModel.clearDisplayedData();
        renderUiState();
        SnapiImageView.setImageDrawable(null);
        isoIdc.setText("");
    }

    private void renderUiState() {
        IntelligentImageCaptureUiState uiState = viewModel.getUiState();
        barcodeIdc.setText(uiState.getBarcodeDataText());
        barcodeTypeIdc.setText(uiState.getBarcodeTypeText());
        isoIdc.setText(uiState.getIsoDataText());
    }

    /**
     * Displays the decoded image returned by the scanner.
     */
    private void showDecodedImage(byte[] imageData) {
        SnapiImageView.setPadding(0, 0, 0, 0);
        retrievedSlowestDecodeImage = BitmapFactory.decodeByteArray(imageData, 0, imageData.length);
        SnapiImageView.setImageBitmap(retrievedSlowestDecodeImage);
    }

    /**
     * Handles navigation drawer actions for IDC-related flows.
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
            intent = new Intent(IntelligentImageCaptureActivity.this, HomeActivity.class);
            startActivity(intent);

        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_find_cabled_scanner) {
            AlertDialog.Builder dlg = new AlertDialog.Builder(this);
            dlg.setTitle(disconnect_current_scanner);
            dlg.setPositiveButton(continueTxt, (dialog, which) -> {
                disconnect(scannerID);
                appStateManager.getScannerState().getBarcodeDataList().clear();
                appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
                finish();
                Intent intent_scan = new Intent(IntelligentImageCaptureActivity.this, FindCabledScannerActivity.class);
                startActivity(intent_scan);
            });
            dlg.setNegativeButton("Cancel", (dialog, which) -> {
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
     * Sends the scanner command to enable IDC mode.
     */
    public void idcMode(View view) {
        String inXML = viewModel.buildIdcModeCommandXml();
        StringBuilder sb = new StringBuilder();

        AppStateManager.sdkHandler.dcssdkExecuteCommandOpCodeInXMLForScanner(DCSSDK_RSM_ATTR_STORE, inXML, sb, scannerID);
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
        Intent intent = new Intent(IntelligentImageCaptureActivity.this, HomeActivity.class);
        startActivity(intent);
        return true;
    }

    /**
     * Displays decoded barcode data and barcode type information.
     */
    @Override
    public void scannerBarcodeEvent(@NonNull byte[] barcodeData, int barcodeType, int scannerID) {
        viewModel.onBarcodeEvent(barcodeData, barcodeType);
        renderUiState();
    }

    @Override
    public void scannerFirmwareUpdateEvent(@NonNull FirmwareUpdateEvent firmwareUpdateEvent) {

    }

    /**
     * Clears existing output and displays the latest captured image.
     */
    @Override
    public void scannerImageEvent(@NonNull byte[] imageData) {
        clearDisplayedData();
        showDecodedImage(imageData);
    }

    @Override
    public void scannerVideoEvent(@NonNull byte[] videoData) {
    }

    @Override
    public void scannerConfigurationUpdateEvent(@NonNull ConfigurationUpdateEvent configurationUpdateEvent) {
    }


}
