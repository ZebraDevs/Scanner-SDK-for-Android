package com.zebra.scannercontrol.app.ui.activities;

import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.zebra.barcode.sdk.sms.ConfigurationUpdateEvent;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.FirmwareUpdateEvent;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityActiveScannerBinding;
import com.zebra.scannercontrol.app.ui.fragments.BarcodeFragment;
import com.zebra.scannercontrol.app.ui.adapters.ActiveScannerAdapter;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.service.receivers.NotificationsReceiver;
import com.zebra.scannercontrol.app.viewmodels.ActiveScannerViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_HIGH_LOW_LOW_BEEP;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VIRTUAL_TETHER_ALARM_STATUS;
import static com.zebra.scannercontrol.app.helpers.Constants.DEBUG_TYPE.TYPE_DEBUG;
import static com.zebra.scannercontrol.app.helpers.Constants.SCAN_SPEED_ANALYTICS_BTLE_IMAGE_NOT_SUPPORT_MESSAGE_CONTENT;
import static com.zebra.scannercontrol.app.helpers.Constants.SCAN_SPEED_ANALYTICS_BTLE_IMAGE_NOT_SUPPORT_MESSAGE_TITLE;

public class ActiveScannerActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener,
        ScannerAppEngine.IScannerAppEngineDevEventsDelegate, ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {
    private static final int HOME_TAB = 0;
    private static final int BARCODE_TAB = 1;
    private static final int ADVANCED_TAB = 2;
    private static final int BLUETOOTH_SCANNER_TYPE = 1;
    private static final int USB_SCANNER_TYPE = 2;
    private static final int SSA_NOT_SUPPORTED_STATUS = 1;
    private static final int SSA_UNSUPPORTED_COMMUNICATION_STATUS = 2;
    private static final int FIND_SCANNER_LED_PATTERN_ON = 88;
    private static final int FIND_SCANNER_LED_PATTERN_OFF = 90;
    private static final int FIND_SCANNER_DURATION_MS = 3000;
    private static final long FIND_SCANNER_FEEDBACK_DELAY_MS = 400L;
    private static final String PROGRESS_DIALOG_MESSAGE = "Please wait...";

    private static int picklistMode;
    private static boolean pagerMotorAvailable;

    private int scannerID;
    private int scannerType;
    private int iBarcodeCount;
    private int ssaStatus = 0;
    private ActiveScannerViewModel viewModel;
    private ActiveScannerAdapter mAdapter;
    private ViewPager viewPager;
    private NavigationView navigationView;
    private MenuItem pairNewScannerMenu;
    private Button btnFindScanner;

    private List<Integer> ssaSupportedAttribs;

    private ActivityActiveScannerBinding binding;
    private CustomProgressDialog batteryProgressDialog;
    private CustomProgressDialog ssaProgressDialog;
    private CustomProgressDialog scaleProgressDialog;
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    public boolean isPagerMotorAvailable() {
        return pagerMotorAvailable;
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityActiveScannerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);

        viewModel = new ViewModelProvider(this).get(ActiveScannerViewModel.class);
        ssaSupportedAttribs = viewModel.getSsaSupportedAttribs();
        iBarcodeCount = viewModel.getBarcodeCount();
        observeBarcodeUiState();
        observeBatteryAvailabilityState();
        observeSsaAvailabilityState();
        observeScaleAvailabilityState();
        observeScannerCommandErrors();
        observeFindScannerState();

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);

        DrawerLayout drawer = binding.drawerLayout;
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!closeDrawerIfOpen()) {
                    minimizeApp();
                }
            }
        });

        navigationView = binding.navView;
        UIEnhancer.enableEdgeForNavigationDrawer(navigationView, this);
        navigationView.setNavigationItemSelectedListener(this);
        Menu menu = navigationView.getMenu();
        pairNewScannerMenu = menu.findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);

        addDevConnectionsDelegate(this);
        getScannerInfoFromIntent();
        // Initilization
        viewPager = binding.appBar.contentActiveScanner.activeScannerPager;

        mAdapter = new ActiveScannerAdapter(getSupportFragmentManager(), viewModel);
        viewPager.setAdapter(mAdapter);

        TabLayout tabLayout = binding.appBar.tablayout;
        tabLayout.setupWithViewPager(viewPager);

        mAdapter.notifyDataSetChanged();
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageSelected(int position) {
                Constants.logAsMessage(TYPE_DEBUG, getClass().getSimpleName(), " Position is --- " + position);
            }

            @Override
            public void onPageScrolled(int arg0, float arg1, int arg2) {
                // Overridden abstract method, Not used here.
            }

            @Override
            public void onPageScrollStateChanged(int arg0) {
                // Overridden abstract method, Not used here.
            }
        });
        if (getIntent().getBooleanExtra(Constants.SHOW_BARCODE_VIEW, false)) {
            viewPager.setCurrentItem(BARCODE_TAB);
        }

        dismissDefaultNotification();
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.no_items, menu);
        return true;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        addDevEventsDelegate(this);
        addDevConnectionsDelegate(this);
        addMissedBarcodes();

        dismissDefaultNotification();
        resetNavigationSelection();


        if (waitingForFWReboot) {
            viewPager.setCurrentItem(ADVANCED_TAB);
            Intent intent = new Intent(this, UpdateFirmwareActivity.class);
            intent.putExtra(Constants.SCANNER_ID, scannerID);
            intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentScannerName());
            intent.putExtra(Constants.FW_REBOOT, true);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            setWaitingForFWReboot(false);
        }
        // If backpressed to Active scanner screen from Execute SMS screen after reboot process, select Advanced tab as default
        if (waitingForFWRebootInSMS) {
            viewPager.setCurrentItem(ADVANCED_TAB);
            setWaitingForFWRebootInSMS(false);
        }

        getScannerInfoFromIntent();

        viewModel.setHandlingIntent(false);
    }

    private void dismissDefaultNotification() {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.cancel(NotificationsReceiver.DEFAULT_NOTIFICATION_ID);
        }
    }

    private void resetNavigationSelection() {
        navigationView.getMenu().findItem(R.id.nav_about).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_pair_device).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_pair_device).setCheckable(false);
        navigationView.getMenu().findItem(R.id.nav_find_cabled_scanner).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_find_cabled_scanner).setCheckable(false);
        navigationView.getMenu().findItem(R.id.nav_devices).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_connection_help).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_settings).setChecked(false);
    }

    @Override
    protected void onPause() {
        super.onPause();
        removeDevEventsDelegate(this);
        removeDevConnectiosDelegate(this);
    }

    @Override
    protected void onDestroy() {
        removeDevEventsDelegate(this);
        removeDevConnectiosDelegate(this);
        viewModel.cancelActiveScannerCommand();
        dismissBatteryProgressDialog();
        dismissSsaProgressDialog();
        dismissScaleProgressDialog();
        super.onDestroy();
    }

    public void minimizeApp() {
        Intent startMain = new Intent(Intent.ACTION_MAIN);
        startMain.addCategory(Intent.CATEGORY_HOME);
        startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(startMain);
    }

    private boolean closeDrawerIfOpen() {
        DrawerLayout drawer = binding.drawerLayout;
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
            return true;
        }
        return false;
    }

    public void startFirmware(View view) {
        executeSimpleScannerCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_START_NEW_FIRMWARE);
    }

    public void abortFirmware(View view) {
        executeSimpleScannerCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_ABORT_UPDATE_FIRMWARE);
    }

    private String getScannerIdXml() {
        return viewModel.buildScannerIdXml(scannerID);
    }

    private void executeSimpleScannerCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode) {
        viewModel.executeScannerCommandAsync(
                scannerID,
                opcode,
                getScannerIdXml(),
                "",
                (scannerId, commandOpcode, commandXml, outXml) ->
                        executeCommand(commandOpcode, commandXml, outXml, scannerId));
    }

    private Intent createScannerIntent(Class<?> targetClass) {
        Intent intent = new Intent(this, targetClass);
        intent.putExtra(Constants.SCANNER_ID, scannerID);
        intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentScannerName());
        return intent;
    }

    public void loadLedActions(View view) {
        Intent intent = createScannerIntent(LEDActivity.class);
        startActivity(intent);
    }

    public void loadBeeperActions(View view) {
        Intent intent = new Intent(this, BeeperActionsActivity.class);
        intent.putExtra(Constants.SCANNER_ID, scannerID);
        intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentScannerName());
        intent.putExtra(Constants.BEEPER_VOLUME, getIntent().getIntExtra(Constants.BEEPER_VOLUME, 0));
        startActivity(intent);
    }

    public void loadVirtualTetherConfiguration(View view) {
        Intent intent = new Intent(this, VirtualTetherSettingsActivity.class);
        intent.putExtra(Constants.SCANNER_ID, scannerID);
        intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentScannerName());
        startActivity(intent);
    }

    public void loadAssert(View view) {
        Intent intent = createScannerIntent(AssertActivity.class);
        startActivity(intent);
    }

    public void symbologiesClicked(View view) {
        Intent intent = createScannerIntent(SymbologiesActivity.class);
        startActivity(intent);
    }

    public void aimOn(View view) {
        executeSimpleScannerCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_DEVICE_AIM_ON);
    }

    public void aimOff(View view) {
        executeSimpleScannerCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_DEVICE_AIM_OFF);
    }

    public void vibrationFeedback(View view) {

        Intent intent = createScannerIntent(VibrationFeedbackActivity.class);
        startActivity(intent);
    }

    public void pullTrigger(View view) {
        executeSimpleScannerCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_DEVICE_PULL_TRIGGER);
    }

    public void releaseTrigger(View view) {
        executeSimpleScannerCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_DEVICE_RELEASE_TRIGGER);
    }

    /**
     * This method is responsible for checking if the connected scanner supports virtual tethering or not
     *
     * @return {@code true} when the connected scanner exposes the virtual tether alarm attribute.
     */
    public boolean virtualTetheringSupported() {

        boolean isVirtualTetheringSupported = false;
        String in_xml = viewModel.buildVirtualTetherSupportXml(scannerID, RMD_ATTR_VIRTUAL_TETHER_ALARM_STATUS);
        StringBuilder outXML = new StringBuilder();
        try {
            viewModel.executeScannerCommandBlocking(
                    scannerID,
                    DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET,
                    in_xml,
                    outXML,
                    (scannerId, commandOpcode, commandXml, outputXml) ->
                            executeCommand(commandOpcode, commandXml, outputXml, scannerId));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Log.w(TAG, "Interrupted while checking virtual tethering support", e);
        } catch (ExecutionException e) {
            Log.e(TAG, "Unable to determine virtual tethering support", e);
        }
        if (viewModel.containsVirtualTetherAttribute(outXML.toString(), RMD_ATTR_VIRTUAL_TETHER_ALARM_STATUS)) {
            isVirtualTetheringSupported = true;
        }
        return isVirtualTetheringSupported;


    }

    //Get the connected scanner communication mode
    //returns communicationMode Scanner communication mode
    public int getScannerCommunicationMode() {
        return getIntent().getIntExtra(Constants.SCANNER_TYPE, -1);
    }

    public int getPickListMode() {
        return picklistMode;
    }


    public int getScannerID() {
        return scannerID;
    }

    private void addMissedBarcodes() {
        if (appStateManager.getScannerState().getBarcodeDataList().size() != iBarcodeCount) {

            for (int i = iBarcodeCount; i < appStateManager.getScannerState().getBarcodeDataList().size(); i++) {
                scannerBarcodeEvent(appStateManager.getScannerState().getBarcodeDataList().get(i).getBarcodeData(), appStateManager.getScannerState().getBarcodeDataList().get(i).getBarcodeType(), appStateManager.getScannerState().getBarcodeDataList().get(i).getFromScannerID());
            }
        }
    }

    /**
     * Updates the barcode fragment when a new barcode is received.
     */
    @Override
    public void scannerBarcodeEvent(@NonNull byte[] barcodeData, int barcodeType, int scannerID) {
        BarcodeFragment barcodeFragment = (BarcodeFragment) mAdapter.getRegisteredFragment(1);
        if (barcodeFragment != null) {
            barcodeFragment.showBarCode(barcodeData, barcodeType, scannerID);
            viewModel.incrementBarcodeCount();
            if (!appStateManager.getScannerState().getFirmwareUpdateInProgress()) {
                viewPager.setCurrentItem(BARCODE_TAB);
            }
        }
    }

    @Override
    public void scannerFirmwareUpdateEvent(@NonNull FirmwareUpdateEvent firmwareUpdateEvent) {
        // Overridden abstract method, Not used here.
    }

    @Override
    public void scannerImageEvent(@NonNull byte[] imageData) {
        // Overridden abstract method, Not used here.
    }

    @Override
    public void scannerVideoEvent(@NonNull byte[] videoData) {
        // Overridden abstract method, Not used here.
    }

    @Override
    public void scannerConfigurationUpdateEvent(@NonNull ConfigurationUpdateEvent configurationUpdateEvent) {
        // Overridden abstract method, Not used here.
    }

    public void clearList(View view) {
        BarcodeFragment barcodeFragment = (BarcodeFragment) mAdapter.getRegisteredFragment(1);
        if (barcodeFragment != null) {
            barcodeFragment.clearList();
            viewModel.resetBarcodeCount();
        }
    }

    private void observeBarcodeUiState() {
        viewModel.getBarcodeCountLiveData().observe(this, count -> {
            iBarcodeCount = count == null ? 0 : count;
            TextView barcodeCount = findViewById(R.id.barcodesListCount);
            if (barcodeCount != null) {
                barcodeCount.setText(getString(R.string.barcodes_scanned_count, iBarcodeCount));
            }
        });

        viewModel.getClearActionEnabledLiveData().observe(this, enabled -> {
            Button btnClear = findViewById(R.id.btnClearList);
            if (btnClear != null) {
                btnClear.setEnabled(Boolean.TRUE.equals(enabled));
            }
        });
    }

    private void observeBatteryAvailabilityState() {
        viewModel.getBatteryAvailabilityLiveData().observe(this, state -> {
            if (state == null) {
                return;
            }
            if (state.isLoading()) {
                if (batteryProgressDialog == null) {
                    batteryProgressDialog = new CustomProgressDialog(this, PROGRESS_DIALOG_MESSAGE);
                    batteryProgressDialog.setCancelable(false);
                }
                if (!batteryProgressDialog.isShowing()) {
                    batteryProgressDialog.show();
                }
                return;
            }

            dismissBatteryProgressDialog();

            Boolean batteryAvailable = state.getBatteryAvailable();
            if (batteryAvailable != null) {
                Intent intent = new Intent(this, BatteryStatistics.class);
                intent.putExtra(Constants.SCANNER_ID, scannerID);
                intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentScannerName());
                intent.putExtra(Constants.BATTERY_STATUS, batteryAvailable);
                startActivity(intent);
                viewModel.resetBatteryAvailabilityState();
                return;
            }

            if (state.getErrorMessage() != null) {
                Toast.makeText(this, state.getErrorMessage(), Toast.LENGTH_SHORT).show();
                viewModel.resetBatteryAvailabilityState();
            }
        });
    }

    private void dismissBatteryProgressDialog() {
        if (batteryProgressDialog != null && batteryProgressDialog.isShowing()) {
            batteryProgressDialog.dismiss();
        }
    }

    private void observeSsaAvailabilityState() {
        viewModel.getSsaAvailabilityLiveData().observe(this, state -> {
            if (state == null) {
                return;
            }
            if (state.isLoading()) {
                if (ssaProgressDialog == null) {
                    ssaProgressDialog = new CustomProgressDialog(this, PROGRESS_DIALOG_MESSAGE);
                    ssaProgressDialog.setCancelable(false);
                }
                if (!ssaProgressDialog.isShowing()) {
                    ssaProgressDialog.show();
                }
                return;
            }

            dismissSsaProgressDialog();

            ArrayList<Integer> supportedAttributes = state.getSupportedAttributes();
            if (supportedAttributes != null) {
                ssaSupportedAttribs = supportedAttributes;
                int resolvedSsaStatus = resolveSsaStatus();
                Intent intent = new Intent(this, SsaSetSymbologyActivity.class);
                intent.putExtra(Constants.SCANNER_ID, scannerID);
                intent.putIntegerArrayListExtra(Constants.SYMBOLOGY_SSA, new ArrayList<>(ssaSupportedAttribs));
                intent.putExtra(Constants.SSA_STATUS, resolvedSsaStatus);
                startActivity(intent);
                viewModel.resetSsaAvailabilityState();
                return;
            }

            if (state.getErrorMessage() != null) {
                Log.e(TAG, state.getErrorMessage());
                viewModel.resetSsaAvailabilityState();
            }
        });
    }

    private void observeScaleAvailabilityState() {
        viewModel.getScaleAvailabilityLiveData().observe(this, state -> {
            if (state == null) {
                return;
            }
            if (state.isLoading()) {
                if (scaleProgressDialog == null) {
                    scaleProgressDialog = new CustomProgressDialog(this, PROGRESS_DIALOG_MESSAGE);
                    scaleProgressDialog.setCancelable(false);
                }
                if (!scaleProgressDialog.isShowing()) {
                    scaleProgressDialog.show();
                }
                return;
            }

            dismissScaleProgressDialog();

            Boolean scaleAvailable = state.getScaleAvailable();
            if (scaleAvailable != null) {
                Intent intent = new Intent(this, ScaleActivity.class);
                intent.putExtra(Constants.SCANNER_ID, scannerID);
                intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentScannerName());
                intent.putExtra(Constants.SCALE_STATUS, scaleAvailable);
                startActivity(intent);
                viewModel.resetScaleAvailabilityState();
                return;
            }

            if (state.getErrorMessage() != null) {
                Toast.makeText(this, state.getErrorMessage(), Toast.LENGTH_SHORT).show();
                viewModel.resetScaleAvailabilityState();
            }
        });
    }

    private void observeScannerCommandErrors() {
        viewModel.getScannerCommandErrorLiveData().observe(this, message -> {
            if (message == null || message.isEmpty()) {
                return;
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            viewModel.consumeScannerCommandError();
        });
    }

    private void observeFindScannerState() {
        viewModel.getFindScannerInProgressLiveData().observe(this, inProgress -> {
            if (Boolean.FALSE.equals(inProgress) && btnFindScanner != null) {
                btnFindScanner.setEnabled(true);
            }
        });
    }

    private void dismissSsaProgressDialog() {
        if (ssaProgressDialog != null && ssaProgressDialog.isShowing()) {
            ssaProgressDialog.dismiss();
        }
    }

    private void dismissScaleProgressDialog() {
        if (scaleProgressDialog != null && scaleProgressDialog.isShowing()) {
            scaleProgressDialog.dismiss();
        }
    }

    /**
     * Synchronizes the barcode count with the shared barcode list.
     */
    public void updateBarcodeCount() {
        if (appStateManager.getScannerState().getBarcodeDataList().size() != viewModel.getBarcodeCount()) {
            viewModel.syncBarcodeCount(appStateManager.getScannerState().getBarcodeDataList().size());
        }

    }

    /**
     * Handles scanner appearance callbacks.
     */
    @Override
    public boolean scannerHasAppeared(int scannerID) {
        return false;
    }

    /**
     * Cancels pending commands when the scanner disappears.
     */
    @Override
    public boolean scannerHasDisappeared(int scannerID) {
        viewModel.cancelActiveScannerCommand();
        return true;
    }

    /**
     * Updates UI state after a scanner connects.
     */
    @Override
    public boolean scannerHasConnected(int scannerID) {
        appStateManager.getScannerState().getBarcodeDataList().clear();
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        return false;
    }

    /**
     * Updates UI and navigation after a scanner disconnects.
     */
    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        appStateManager.getScannerState().getBarcodeDataList().clear();
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);
        if(mBluetoothAdapter.isEnabled()){
            finish();
        }else{
            Intent intent = new Intent(ActiveScannerActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        }
        return true;
    }

    private void disconnectCurrentScannerAndNavigateHome() {
        appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
        appStateManager.setScannerDisconnectedIntention(true);
        disconnect(scannerID);
        appStateManager.getScannerState().getBarcodeDataList().clear();
        finish();
        startActivity(new Intent(ActiveScannerActivity.this, HomeActivity.class));
    }

    private void showDisconnectScannerDialog(@NonNull Runnable onContinue) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.disconnect_current_scanner)
                .setPositiveButton(R.string.continue_txt, (dialog, arg) -> onContinue.run())
                .setNegativeButton(R.string.cancel, (dialog, arg) -> {
                    // Cancel will do nothing other than close the dialog.
                })
                .show();
    }

    /**
     * Handles navigation drawer selections for scanner-related screens.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent;
        if (id == R.id.nav_pair_device) {
            disconnectCurrentScannerAndNavigateHome();
        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_find_cabled_scanner) {
            showDisconnectScannerDialog(() -> {
                disconnect(scannerID);
                appStateManager.getScannerState().getBarcodeDataList().clear();
                appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
                appStateManager.setScannerDisconnectedIntention(true);
                finish();
                startActivity(new Intent(ActiveScannerActivity.this, FindCabledScannerActivity.class));
            });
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
     * Sends the selected pick list mode to the scanner.
     */
    public void setPickListMode(int picklistInt) {
        String in_xml = viewModel.buildPicklistSetXml(scannerID, picklistInt);
        viewModel.executeScannerCommandAsync(
                scannerID,
                DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET,
                in_xml,
                "",
                (scannerId, commandOpcode, commandXml, outXml) ->
                        executeCommand(commandOpcode, commandXml, outXml, scannerId));
    }

    /**
     * Opens the configuration update screen.
     */
    public void loadUpdateConfiguration(View view) {
        Intent intent = new Intent(this, UpdateConfigurationActivity.class);
        intent.putExtra(Constants.SCANNER_ID, scannerID);
        intent.putExtra(Constants.SCANNER_NAME, getIntent().getStringExtra(Constants.SCANNER_NAME));
        intent.putExtra(Constants.SCANNER_TYPE, scannerType);
        startActivity(intent);
    }

    /**
     * Opens the firmware update screen.
     */
    public void loadUpdateFirmware(View view) {
        Intent intent = new Intent(this, UpdateFirmwareActivity.class);
        intent.putExtra(Constants.SCANNER_ID, scannerID);
        intent.putExtra(Constants.SCANNER_NAME, getIntent().getStringExtra(Constants.SCANNER_NAME));
        intent.putExtra(Constants.SCANNER_TYPE, scannerType);
        startActivity(intent);
    }

    /**
     * Opens the SMS execution screen for the scanner.
     */
    public void loadSmsExecution(View view) {
        Intent intent = new Intent(this, ExecuteSmsActivity.class);
        intent.putExtra(Constants.SCANNER_ID, scannerID);
        intent.putExtra(Constants.SCANNER_NAME, getIntent().getStringExtra(Constants.SCANNER_NAME));
        intent.putExtra(Constants.SCANNER_TYPE, scannerType);
        intent.putExtra(Constants.IS_HANDLING_INTENT, viewModel.isHandlingIntent());
        startActivity(intent);
    }

    /**
     * Opens image or video capture when supported by the scanner type.
     */
    public void ImageVideo(View view) {
        if (scannerType != USB_SCANNER_TYPE) {
            showImageVideoNotSupportedDialog();
            return;
        }
        loadImageVideo();
    }

    /**
     * Displays an alert before navigating to the image/video screen.
     */
    private void showImageVideoNotSupportedDialog() {
        new AlertDialog.Builder(ActiveScannerActivity.this)
                .setTitle(R.string.video_not_supported_title)
                .setMessage(R.string.video_not_supported_bluetooth_message)
                .setPositiveButton(R.string.ok, (dialoginterface, i) -> loadImageVideo())
                .show();
    }

    /**
     * Launches the image and video activity.
     */
    private void loadImageVideo() {
        Intent intent = new Intent(this, ImageActivity.class);
        intent.putExtra(Constants.SCANNER_ID, scannerID);
        intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentScannerName());
        intent.putExtra(Constants.SCANNER_TYPE, scannerType);
        startActivity(intent);
    }

    /**
     * Opens battery statistics after checking battery support.
     */
    public void loadBatteryStatistics(View view) {
        String in_xml = getScannerIdXml();
        viewModel.checkBatteryAvailabilityAsync(
                scannerID,
                in_xml,
                (scannerId, opcode, commandXml, outXml) -> executeCommand(opcode, commandXml, outXml, scannerId));

    }

    /**
     * This method is to get and validate scanner information in intent
     */
    public void getScannerInfoFromIntent() {
        viewModel.loadScannerInfo(getIntent());
        if (viewModel.getScannerId() != -1) {
            scannerID = viewModel.getScannerId();
            BaseActivity.lastConnectedScannerID = scannerID;
            scannerType = viewModel.getScannerType();
            picklistMode = viewModel.getPicklistMode();
            pagerMotorAvailable = viewModel.isPagerMotorAvailable();

            appStateManager.getScannerState().setCurrentScannerId(scannerID);
            appStateManager.getScannerState().setCurrentScannerName(viewModel.getScannerName());
            appStateManager.getScannerState().setCurrentScannerAddress(viewModel.getScannerAddress());
        }
    }

    /**
     * Navigate to Scan Speed Analytics views
     *
     * @param view the tapped view that initiated the navigation.
     */
    public void loadScanSpeedAnalytics(View view) {

        //scannerType is used to identify scanner type whether it is bluetooth scanner or usb scanner
        //scannerType =2 for usb scanners and rest is for bluetooth scanners.
        //ssaStatus is used to validate the UI in the SsaSetSymbologyActivity.
        ssaStatus = resolveSsaStatus();

        if (null != appStateManager.getScannerState().getCurrentConnectedScanner() &&
                appStateManager.getScannerState().getCurrentConnectedScanner().getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_BT_LE) {

            AlertDialog.Builder dialog = new AlertDialog.Builder(ActiveScannerActivity.this);
            dialog.setTitle(SCAN_SPEED_ANALYTICS_BTLE_IMAGE_NOT_SUPPORT_MESSAGE_TITLE)
                    .setMessage(SCAN_SPEED_ANALYTICS_BTLE_IMAGE_NOT_SUPPORT_MESSAGE_CONTENT)
                    .setPositiveButton(R.string.ok, (dialoginterface, i) -> {

                        // Scan speed analytics symbology type has set
                        if (SsaSetSymbologyActivity.SSA_SYMBOLOGY_ENABLED_FLAG) {
                            // navigate to scan speed analytics view
                            Intent intent = new Intent(getApplicationContext(), ScanSpeedAnalyticsActivity.class);
                            intent.putExtra(Constants.SCANNER_ID, scannerID);
                            intent.putExtra(Constants.SYMBOLOGY_SSA_ENABLED, SsaSetSymbologyActivity.SSA_ENABLED_SYMBOLOGY_OBJECT);
                            intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentScannerName());
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            intent.putExtra(Constants.SSA_STATUS, ssaStatus);
                            getApplicationContext().startActivity(intent);

                        } else {
                            // Scan speed analytics symbology type has not set
                            // navigate to Scan speed analytics set view
                            String in_xml = viewModel.buildScannerIdXml(scannerID);
                            viewModel.checkSsaAvailabilityAsync(
                                    scannerID,
                                    in_xml,
                                    (scannerId, opcode, commandXml, outXml) ->
                                            executeCommand(opcode, commandXml, outXml, scannerId));
                        }
                    }).show();

        } else {
            // Scan speed analytics symbology type has set
            if (SsaSetSymbologyActivity.SSA_SYMBOLOGY_ENABLED_FLAG) {
                // navigate to scan speed analytics view
                Intent intent = new Intent(this, ScanSpeedAnalyticsActivity.class);
                intent.putExtra(Constants.SCANNER_ID, scannerID);
                intent.putExtra(Constants.SYMBOLOGY_SSA_ENABLED, SsaSetSymbologyActivity.SSA_ENABLED_SYMBOLOGY_OBJECT);
                intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentScannerName());
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.putExtra(Constants.SSA_STATUS, ssaStatus);
                getApplicationContext().startActivity(intent);

            } else {
                // Scan speed analytics symbology type has not set
                // navigate to Scan speed analytics set view
                String in_xml = viewModel.buildScannerIdXml(scannerID);
                viewModel.checkSsaAvailabilityAsync(
                        scannerID,
                        in_xml,
                        (scannerId, opcode, commandXml, outXml) ->
                                executeCommand(opcode, commandXml, outXml, scannerId));
            }
        }

    }

    private int resolveSsaStatus() {
        return viewModel.resolveSsaStatus(
                BLUETOOTH_SCANNER_TYPE,
                SSA_NOT_SUPPORTED_STATUS,
                SSA_UNSUPPORTED_COMMUNICATION_STATUS);
    }

    public void findScanner(View view) {
        btnFindScanner = findViewById(R.id.btn_find_scanner);
        if (btnFindScanner != null) {
            btnFindScanner.setEnabled(false);
        }
        viewModel.startFindScannerAsync(
                scannerID,
                FIND_SCANNER_LED_PATTERN_ON,
                FIND_SCANNER_LED_PATTERN_OFF,
                RMD_ATTR_VALUE_ACTION_HIGH_HIGH_LOW_LOW_BEEP,
                FIND_SCANNER_FEEDBACK_DELAY_MS,
                FIND_SCANNER_DURATION_MS,
                (scannerId, opcode, commandXml, outXml) ->
                        executeCommand(opcode, commandXml, outXml, scannerId));
    }

    public void loadSampleBarcodes(View view) {
        Intent intent = createScannerIntent(SampleBarcodesActivity.class);
        startActivity(intent);
    }


    public void loadScale(View view) {

        String in_xml = viewModel.buildScannerIdXml(scannerID);
        viewModel.checkScaleAvailabilityAsync(
                scannerID,
                in_xml,
                (scannerId, opcode, commandXml, outXml) ->
                        executeCommand(opcode, commandXml, outXml, scannerId));

    }

}
