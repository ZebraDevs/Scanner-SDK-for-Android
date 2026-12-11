package com.zebra.scannercontrol.app.ui.activities;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.zebra.scannercontrol.DebugConfig.DEBUG_TYPE.TYPE_DEBUG;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.navigation.NavigationView;
import com.zebra.barcode.sdk.sms.ConfigurationUpdateEvent;
import com.zebra.barcode.sdk.sms.SmsPackageUpdateManager;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.FirmwareUpdateEvent;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityUpdateConfigBinding;
import com.zebra.scannercontrol.app.databinding.DialogConfigHelpBinding;
import com.zebra.scannercontrol.app.databinding.DialogConfigPathChangeBinding;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.UpdateConfigurationUiState;
import com.zebra.scannercontrol.app.viewmodels.UpdateConfigurationViewModel;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UpdateConfigurationActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener, ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate, ScannerAppEngine.IScannerAppEngineDevEventsDelegate {
    static final int FILE_SELECT_REQUEST_READ_EX_STORAGE = 10;
    static DCSScannerInfo configUpdatingScanner;
    static Dialog dialogConfigHelp;
    Menu menu;
    MenuItem pairNewScannerMenu;
    int scannerID;
    int communicationMode = -1;
    TableRow tblRowConfigSelect,tblRowConfigUpdate;
    private TableRow tblRowConfigUpdateSuccess;
    private TableRow tblRowConfigStatusFailed;
    private LinearLayout updateConfigLayout;
    private TextView textConfigFileStatus;
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService configurationExecutor = Executors.newSingleThreadExecutor();
    private CustomProgressDialog progressDialog;
    private UpdateConfigurationViewModel viewModel;
    private ActivityUpdateConfigBinding binding;
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    /**
     * Initializes the configuration update screen, drawer, and scanner state.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUpdateConfigBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(UpdateConfigurationViewModel.class);
        viewModel.loadScannerInfo(getIntent());

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        Toolbar subActionBar = binding.appBar.subActionbar;
        setSupportActionBar(subActionBar);


        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Configuration Update");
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
        // A prior firmware-update reboot elsewhere may have left currentScannerId cleared;
        // restore it so BaseActivity's barcode-received handler will navigate to the Data
        // View screen for scans made while this screen is active.
        appStateManager.getScannerState().setCurrentScannerId(scannerID);
        communicationMode = viewModel.getUiState().getCommunicationMode();
        configUpdatingScanner = appStateManager.getScannerState().getCurrentConnectedScanner();
        tblRowConfigUpdate = binding.appBar.contentUpdateConfig.tblRowConfigUpdate;
        tblRowConfigUpdateSuccess = binding.appBar.contentUpdateConfig.tblRowConfigUpdateSuccess;
        tblRowConfigStatusFailed = binding.appBar.contentUpdateConfig.tblRowConfigStatusFailed;
        updateConfigLayout = binding.appBar.contentUpdateConfig.layoutUpdateConfig;
        textConfigFileStatus = binding.appBar.contentUpdateConfig.txtFromConfigVersion;
        Log.i("ScannerControl", "Adding Update Config IScannerAppEngineDevEventsDelegate into list");
        addDevConnectionsDelegate(this);
        addDevEventsDelegate(this);
        tblRowConfigSelect = binding.appBar.contentUpdateConfig.tblRowSelectConfig;

        renderUiState(viewModel.getUiState());

    }

    /**
     * Releases background resources and unregisters scanner delegates.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        configurationExecutor.shutdown();
        Log.i("ScannerControl", "onDestroy Removing Update Config IScannerAppEngineDevEventsDelegate from list");
        removeDevConnectiosDelegate(this);
        removeDevEventsDelegate(this);
    }

    /**
     * Temporarily removes the event delegate while a configuration update is pending.
     */
    @Override
    protected void onPause() {
        super.onPause();
        if (viewModel.shouldRemoveEventDelegateOnPause()) {
            Log.i("ScannerControl", "onPause Removing Update Config IScannerAppEngineDevEventsDelegate from list");
            removeDevEventsDelegate(this);
        }

    }

    /**
     * Receives the selected configuration file and updates the screen state.
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == FILE_SELECT_REQUEST_READ_EX_STORAGE) {

            if (data != null) {
                Uri documentUri = data.getData();
                if (documentUri == null) {
                    return;
                }
                if (viewModel.isUnsupportedProviderUri(documentUri)) {

                    runOnUiThread(() -> {
                        viewModel.onUnsupportedProviderSelected();
                        renderUiState(viewModel.getUiState());
                        showPlugInPathChangeDialog();
                    });

                } else {
                    if (viewModel.isValidConfigurationFileUri(documentUri)) {
                        viewModel.onValidConfigurationSelected(documentUri.toString(), AppStateManager.sdkHandler.getFileName(this, documentUri));
                        renderUiState(viewModel.getUiState());
                        Toast.makeText(this, "Config File Selected", Toast.LENGTH_SHORT).show();

                    } else {
                        Toast.makeText(this, "Please select a valid configuration file with .scncfg extension", Toast.LENGTH_SHORT).show();
                    }
                }

            }
        } else {

            viewModel.hideUpdateConfigRow();
            renderUiState(viewModel.getUiState());
        }

    }

    /**
     * Shows a dialog when the selected file path comes from an unsupported provider.
     */
    private void showPlugInPathChangeDialog() {
        if (!isFinishing()) {
            final Dialog dialog = new Dialog(UpdateConfigurationActivity.this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            DialogConfigPathChangeBinding dialogBinding = DialogConfigPathChangeBinding.inflate(getLayoutInflater());
            dialog.setContentView(dialogBinding.getRoot());
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
            dialogBinding.btnOk.setOnClickListener(v -> dialog.dismiss());
        }
    }


    /**
     * Inflates the help menu for the configuration update screen.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.firmware, menu);
        return true;
    }

    /**
     * Handles toolbar actions such as opening the configuration update help dialog.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.firmware_help) {
            if (!isFinishing()) {
                dialogConfigHelp = new Dialog(UpdateConfigurationActivity.this);
                dialogConfigHelp.requestWindowFeature(Window.FEATURE_NO_TITLE);
                DialogConfigHelpBinding helpBinding = DialogConfigHelpBinding.inflate(getLayoutInflater());
                dialogConfigHelp.setContentView(helpBinding.getRoot());
                dialogConfigHelp.setCancelable(false);
                dialogConfigHelp.setCanceledOnTouchOutside(false);
                dialogConfigHelp.show();
                helpBinding.url.setMovementMethod(LinkMovementMethod.getInstance());

                helpBinding.btnOk.setOnClickListener(v -> {
                    dialogConfigHelp.dismiss();
                    dialogConfigHelp = null;
                });
            }
            return true;
        }
        if (itemId == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Handles navigation drawer actions from the configuration update screen.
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
            intent = new Intent(UpdateConfigurationActivity.this, HomeActivity.class);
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
                Intent intent1 = new Intent(UpdateConfigurationActivity.this, FindCabledScannerActivity.class);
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
     * Opens the document picker so the user can select a configuration file.
     */
    public void selectConfigFile(View view){
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        Uri uri = Uri.parse("content://com.android.externalstorage.documents/document/primary:Download");
        intent.putExtra("DocumentsContract.EXTRA_INITIAL_URI", uri);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(intent, FILE_SELECT_REQUEST_READ_EX_STORAGE);
    }

    /**
     * Receives scanner appearance callbacks required by the connection delegate.
     */
    @Override
    public boolean scannerHasAppeared(int scannerID) {
        return true;
    }

    /**
     * Receives scanner disappearance callbacks required by the connection delegate.
     */
    @Override
    public boolean scannerHasDisappeared(int scannerID) {
        return false;
    }

    /**
     * Updates the navigation state when the scanner connects.
     */
    @Override
    public boolean scannerHasConnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        this.scannerID = scannerID;
        appStateManager.getScannerState().setCurrentScannerId(scannerID);
        return false;
    }


    /**
     * Updates the navigation state when the scanner disconnects.
     */
    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);

        return true;
    }

    /**
     * Starts the selected configuration file update on a background executor.
     */
    public void updateConfigFile(View view) {
        String documentUriString = viewModel.getDocumentUriString();
        if (documentUriString == null) {
            return;
        }
        progressDialog = new CustomProgressDialog(UpdateConfigurationActivity.this, "Updating Configurations...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        configurationExecutor.execute(() -> {
            TurnOnLEDPattern();
            String inXml = viewModel.buildLoadConfigurationRequestXml(documentUriString);
            StringBuilder outXML = new StringBuilder();
            DCSSDKDefs.DCSSDK_RESULT configUpdateResult = AppStateManager.sdkHandler.dcssdkExecuteCommandOpCodeInXMLForScanner(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_LOAD_CONFIGURATION, inXml, outXML, scannerID);
            Log.i(TYPE_DEBUG.toString(), configUpdateResult.toString());
            TurnOffLEDPattern();
            mainThreadHandler.post(() -> {
                SmsPackageUpdateManager.deleteDirectory(new File(this.getCacheDir().getAbsolutePath() + File.separator + SmsPackageUpdateManager.WORK_DIRECTORY));
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                if (configUpdateResult == DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_SUCCESS) {
                    Log.i("ScannerControl", "Configuration update successful");
                    // Re-assert the scanner session state so a barcode scanned right after
                    // success is still routed by BaseActivity's barcode-received handler to
                    // the Data View screen, even if it was cleared/stale while the update
                    // (which can take several seconds) was running.
                    appStateManager.getScannerState().setCurrentScannerId(scannerID);
                    viewModel.onConfigurationUpdateCompleted(configUpdateResult);
                    renderUiState(viewModel.getUiState());
                    Toast.makeText(UpdateConfigurationActivity.this, "Configuration file updated successfully", Toast.LENGTH_SHORT).show();

                } else {
                    Log.e("ScannerControl", "Config update failed: " + configUpdateResult);
                    viewModel.onConfigurationUpdateCompleted(configUpdateResult);
                    renderUiState(viewModel.getUiState());
                }
            });
        });
    }

    /**
     * Triggers the scanner LED pattern used while configuration update runs.
     */
    private void TurnOnLEDPattern() {
        String inXML = viewModel.buildTurnOnLedPatternRequestXml();
        StringBuilder outXML = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, inXML, outXML, scannerID);
    }

    /**
     * Restores the scanner LED pattern after configuration update completes.
     */
    private void TurnOffLEDPattern() {
        String inXML = viewModel.buildTurnOffLedPatternRequestXml();
        StringBuilder outXML = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, inXML, outXML, scannerID);
    }

    /**
     * Renders the current configuration update state without changing existing behavior.
     */
    private void renderUiState(@NonNull UpdateConfigurationUiState uiState) {
        if (updateConfigLayout != null) {
            if (uiState.isShowUpdateConfigLayout()) {
                updateConfigLayout.setVisibility(VISIBLE);
            } else {
                updateConfigLayout.setVisibility(View.INVISIBLE);
                updateConfigLayout.setVisibility(GONE);
            }
        }

        if (textConfigFileStatus != null && uiState.getSelectedConfigFileName() != null) {
            textConfigFileStatus.setText(uiState.getSelectedConfigFileName());
        }

        if (tblRowConfigSelect != null) {
            tblRowConfigSelect.setVisibility(uiState.isShowSelectConfigRow() ? VISIBLE : GONE);
        }
        if (tblRowConfigUpdate != null) {
            tblRowConfigUpdate.setVisibility(uiState.isShowUpdateConfigRow() ? VISIBLE : GONE);
        }
        if (tblRowConfigUpdateSuccess != null) {
            tblRowConfigUpdateSuccess.setVisibility(uiState.isShowSuccessStatusRow() ? VISIBLE : GONE);
        }
        if (tblRowConfigStatusFailed != null) {
            tblRowConfigStatusFailed.setVisibility(uiState.isShowFailureStatusRow() ? VISIBLE : GONE);
        }
    }


    /**
     * Receives barcode callbacks required by the events delegate.
     */
    @Override
    public void scannerBarcodeEvent(@NonNull byte[] barcodeData, int barcodeType, int scannerID) {

    }

    /**
     * Receives image callbacks required by the events delegate.
     */
    @Override
    public void scannerImageEvent(@NonNull byte[] imageData) {

    }

    /**
     * Receives video callbacks required by the events delegate.
     */
    @Override
    public void scannerVideoEvent(@NonNull byte[] videoData) {
    }

    /**
     * Receives configuration update callbacks required by the events delegate.
     */
    @Override
    public void scannerConfigurationUpdateEvent(@NonNull ConfigurationUpdateEvent configurationUpdateEvent) {
    }

    /**
     * Receives firmware update callbacks required by the events delegate.
     */
    @Override
    public void scannerFirmwareUpdateEvent(@NonNull FirmwareUpdateEvent firmwareUpdateEvent) {

    }
    /**
     * Receives configuration change callbacks for the activity lifecycle.
     */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

    }



}
