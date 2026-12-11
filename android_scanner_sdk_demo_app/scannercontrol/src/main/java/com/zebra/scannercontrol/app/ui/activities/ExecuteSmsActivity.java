package com.zebra.scannercontrol.app.ui.activities;

import static com.zebra.scannercontrol.app.helpers.io.LogFile.iLogFormat;
import static com.zebra.scannercontrol.app.helpers.io.LogFile.logFilePath;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.UriPermission;
import android.content.pm.PackageManager;
import android.graphics.Point;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.DocumentsContract;
import android.text.TextUtils;
import android.util.Log;
import android.view.Display;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.navigation.NavigationView;
import com.zebra.barcode.sdk.sms.ConfigHelper;
import com.zebra.barcode.sdk.sms.ConfigurationUpdateEvent;
import com.zebra.barcode.sdk.sms.SmsPackageUpdateManager;
import com.zebra.barcode.sdk.sms.entities.ScannerConfigModel;
import com.zebra.scannercontrol.BarCodeView;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.FirmwareUpdateEvent;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityExecuteSmsBinding;
import com.zebra.scannercontrol.app.databinding.DialogFwProgressBinding;
import com.zebra.scannercontrol.app.databinding.DialogFwReconnectScannerBinding;
import com.zebra.scannercontrol.app.databinding.DialogFwRebootingBinding;
import com.zebra.scannercontrol.app.databinding.DialogSmsProgressBinding;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.helpers.ui.DotsProgressBar;
import com.zebra.scannercontrol.app.helpers.io.LogFile;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.ExecuteSmsViewModel;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * This class is responsible for handling activities related to SMS Package execution
 */
public class ExecuteSmsActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener, ScannerAppEngine.IScannerAppEngineDevEventsDelegate, ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {

    private static final int MY_PERMISSIONS_REQUEST_WRITE_STORAGE = 100;
    private static final int MY_PERMISSIONS_REQUEST_READ_WRITE_URI = 200;
    int scannerID;
    int communicationMode = -1;
    int dialogSMSProgessY = 220;
    int dialogSMSReconnectionX = 50;
    static boolean isWaitingForFWUpdateCompletion;
    static boolean fwReboot;

    private static Uri persistedUri;

    Menu menu;
    MenuItem pairNewScannerMenu;
    Dialog dialogSMSProgress;
    static Dialog dialogFwProgress;
    static Dialog dialogFwRebooting;
    static Dialog dialogFwReconnectScanner;

    TextView txtPercentage, smsFileName, txtReleaseNoteInfo;
    ProgressBar progressBar;
    DotsProgressBar dotProgressBar;
    BarCodeView barCodeView = null;
    FrameLayout frameLayoutBarcode = null;
    private DCSScannerInfo fwUpdatingScanner;
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss", Locale.getDefault());
    LogFile logFile;
    SharedPreferences appPrefs;
    Button btn_execute_sms;
    AlertDialog.Builder alertDialogForValidateFirmwareUpdate;
    NewLogThread newLogThread;

    String comMode;
    String currentFirmware, DOM, modelNumber, serialNumber, configName;
    String SMS_DIR = "/ZebraSMS";
    String SMS_LOG_DIR = "/logs";
    String CUSTOM_SMS_DIR;
    String LOG_DATA;

    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService commandExecutor = Executors.newSingleThreadExecutor();
    private ExecuteSmsViewModel viewModel;
    private ActivityExecuteSmsBinding binding;
    private DialogFwProgressBinding fwProgressBinding;
    private final AppStateManager appStateManager = AppStateManager.getInstance();
    private final Handler pnpHandler = new Handler(Looper.getMainLooper()) {

        @Override
        public void handleMessage(Message msg) {
            if (msg.what == 1) {
                if (dialogFwRebooting != null) {
                    dialogFwRebooting.dismiss();
                    dialogFwRebooting = null;
                    reconnectScanner();
                }
            }
        }
    };

    private interface BooleanResultCallback {
        void onComplete(boolean result);
    }

    /**
     * Initializes the SMS execution screen, scanner state, and navigation UI.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExecuteSmsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(ExecuteSmsViewModel.class);
        viewModel.loadScannerInfo(getIntent(), appStateManager.getScannerState().getCurrentConnectedScanner());
        alertDialogForValidateFirmwareUpdate = new AlertDialog.Builder(this);
        btn_execute_sms = binding.appBar.contentExecuteSms.btnExecuteSms;
        appPrefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);
        //get selected directory from shared preferences
        CUSTOM_SMS_DIR = appPrefs.getString(Constants.CUSTOM_SMS_DIR, "0");

        if(!getIntent().getBooleanExtra(Constants.IS_HANDLING_INTENT,false)){
            logFile = new LogFile(this);
            iLogFormat = appPrefs.getInt(Constants.LOG_FORMAT,0);
        }

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        Toolbar subActionBar = binding.appBar.subActionbar;
        setSupportActionBar(subActionBar);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle(R.string.title_activity_execute_sms);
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

        scannerID = getIntent().getIntExtra(Constants.SCANNER_ID, -1);
        communicationMode = getIntent().getIntExtra(Constants.SCANNER_TYPE, -1);
        comMode = viewModel.getConnectionMode();
        if(viewModel.hasValidScanner()){
            fetchAssertInfo();
        }else {
            Toast.makeText(this, "No Scanner Available!", Toast.LENGTH_SHORT).show();
        }


        addDevEventsDelegate(this);
        addDevConnectionsDelegate(this);

        requestRuntimePermissionToCreateDirs(ExecuteSmsActivity.this);
        new Handler().postDelayed(this::isSMSPackageAvailable, 500);

        smsFileName = binding.appBar.contentExecuteSms.txtSmsPackageName;
        txtReleaseNoteInfo = binding.appBar.contentExecuteSms.txtFwReleaseNotes;

        isWaitingForFWUpdateCompletion = false;
        fwUpdatingScanner = appStateManager.getScannerState().getCurrentConnectedScanner();
        fwReboot = getIntent().getBooleanExtra(Constants.FW_REBOOT, false);


    }


    /**
     * Builds and sends an XML request to fetch asset information from the scanner.
     */
    private void fetchAssertInfo() {
        if (viewModel.hasValidScanner()) {
            fetchAssetInfoAsync(viewModel.buildFetchAssetInfoRequestXml());
        } else {
            Toast.makeText(this, Constants.INVALID_SCANNER_ID_MSG, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Runs the given action immediately on the main thread or posts it there when needed.
     */
    private void runOnMainThreadIfNeeded(Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run();
        } else {
            mainThreadHandler.post(action);
        }
    }

    /**
     * Executes a boolean-returning background task with UI-thread callbacks.
     */
    private void executeBooleanTask(@NonNull Runnable onPreExecute,
                                    @NonNull Callable<Boolean> backgroundWork,
                                    @NonNull BooleanResultCallback onPostExecute) {
        runOnMainThreadIfNeeded(onPreExecute);
        commandExecutor.execute(() -> {
            boolean result = false;
            try {
                result = backgroundWork.call();
            } catch (Exception e) {
                Log.e(TAG, "Background command execution failed", e);
            }
            final boolean finalResult = result;
            mainThreadHandler.post(() -> onPostExecute.onComplete(finalResult));
        });
    }

    /**
     * Executes the selected SMS package asynchronously.
     */
    private void executeSmsPackageAsync(String inXml) {
        executeBooleanTask(this::turnOnLEDPattern,
                () -> executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_EXECUTE_SMS_PACKAGE, inXml, null, scannerID),
                execCommandStatus -> {
                    if (!execCommandStatus) {
                        Toast.makeText(ExecuteSmsActivity.this, "SMS package execution failed..!", Toast.LENGTH_SHORT).show();
                        updateLogEndTags("SMS Package execution failed... Invalid Package");
                    } else {
                        addLogTags("SMS Package Execution Successful");
                    }
                    turnOffLEDPattern();
                });
    }

    /**
     * Sends an asynchronous firmware abort request to the scanner.
     */
    private void abortFirmwareUpdateAsync(String inXml) {
        final CustomProgressDialog progressDialog = new CustomProgressDialog(ExecuteSmsActivity.this, "Please wait...");
        executeBooleanTask(() -> {
                    progressDialog.setCancelable(false);
                    progressDialog.show();
                },
                () -> executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_ABORT_UPDATE_FIRMWARE, inXml, null, scannerID),
                result -> {
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    if (!result) {
                        Toast.makeText(ExecuteSmsActivity.this, "Cannot perform the action", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /**
     * Fetches asset information asynchronously and parses the response.
     */
    private void fetchAssetInfoAsync(String inXml) {
        final CustomProgressDialog progressDialog = new CustomProgressDialog(ExecuteSmsActivity.this, "Execute Command...");
        executeBooleanTask(() -> {
                    progressDialog.setCancelable(false);
                    progressDialog.show();
                },
                () -> {
                    StringBuilder sb = new StringBuilder();
                    boolean result = executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, inXml, sb, scannerID);
                    if (result) {
                        parseAssetInfoResponse(sb.toString());
                    }
                    return result;
                },
                result -> {
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                });
    }

    /**
     * Parses scanner asset details from the returned XML response.
     */
    private void parseAssetInfoResponse(String responseXml) {
        viewModel.parseAssetInfoResponse(responseXml);
    }

    /**
     * Returns whether the provided URI points to an SMS package file.
     */
    private boolean isSmsPackageUri(Uri smsPackageUri) {
        return viewModel.isSmsPackageUri(smsPackageUri);
    }

    /**
     * Clears intent-handling state and writes a final log entry.
     */
    private void clearHandlingIntentWithLog(String message) {
        updateLogEndTags(message);
        getIntent().putExtra(Constants.IS_HANDLING_INTENT, false);
    }

    /**
     * Opens the document tree picker at the requested initial location.
     */
    private void openDocumentTree(String initialUriPath) {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT_TREE")
                .putExtra("android.provider.extra.INITIAL_URI",
                        DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", initialUriPath));
        startActivityForResult(intent, MY_PERMISSIONS_REQUEST_READ_WRITE_URI);
    }

    /**
     * Cleans up delegates, executor state, and logging when the activity is destroyed.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.i(TAG, "onDestroy Removing Update FW IScannerAppEngineDevEventsDelegate from list");
        removeDevConnectiosDelegate(this);
        removeDevEventsDelegate(this);
        isWaitingForFWUpdateCompletion = false;
        appStateManager.getScannerState().setFirmwareUpdateInProgress(false);
        appStateManager.getScannerState().setSMSExecutionInProgress(false);
        commandExecutor.shutdown();
        if(newLogThread!=null){
            newLogThread.threadStop();
        }
    }

    /**
     * Refreshes SMS package display and reboot state when the screen resumes.
     */
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadScannerInfo(getIntent(), appStateManager.getScannerState().getCurrentConnectedScanner());
        comMode = viewModel.getConnectionMode();
        displaySmsPackageName();
        fwReboot = getIntent().getBooleanExtra(Constants.FW_REBOOT, false);

        if (!fwReboot && isWaitingForFWUpdateCompletion) {
            Log.i(TAG, "Waiting for fw update to be completed");
        }  else if (fwReboot) {
            appStateManager.getScannerState().setFirmwareUpdateInProgress(false);
        }
    }

    /**
     * Displays the selected SMS package name and optionally starts execution.
     */
    private void displaySmsPackageName(){
        if (persistedUri != null) {
            Uri smsPackageUri = getSmsPackageUri(persistedUri);
            if (isSmsPackageUri(smsPackageUri)) {
                String name = getSmsPackageName(persistedUri);
                smsFileName.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                smsFileName.setSelected(true);
                smsFileName.setSingleLine(true);
                smsFileName.setText(name);

                handleSMSExecution();
            }
        }
    }

    /**
     * Verifies that an SMS package is available for intent-driven execution.
     */
    private void isSMSPackageAvailable(){
        if(viewModel.isHandlingIntent(getIntent())){
            if(persistedUri != null){
                Uri smsPackageUri = getSmsPackageUri(persistedUri);
                if(!isSmsPackageUri(smsPackageUri)) {
                    clearHandlingIntentWithLog("SMS Package File Not Found!");
                }
            }else{
                clearHandlingIntentWithLog("SMS Package File Not Found!");
            }
        }
    }

    /**
     * Triggers SMS execution automatically when launched from an intent flow.
     */
    private void handleSMSExecution(){
        if(viewModel.isHandlingIntent(getIntent())) {
            btn_execute_sms.performClick();
            getIntent().putExtra(Constants.IS_HANDLING_INTENT, false);
        }
    }

    /**
     * Returns the SMS package file name from the persisted directory URI.
     */
    public String getSmsPackageName(Uri persistentUri) {
        return viewModel.getSmsPackageName(this, persistentUri);
    }

    /**
     * Creates the base SMS package directory structure if needed.
     */
    private boolean createDirectoryStructure(Context context) {
        if (createDirectory(SMS_DIR)) {
            return true;
        }
        Toast.makeText(context, "Error occurred during directory structure creation...", Toast.LENGTH_SHORT).show();
        return false;
    }

    /**
     * Creates the SMS log directory structure if needed.
     */
    private boolean createLogDirectoryStructure(Context context) {
        if (createDirectory(SMS_DIR + SMS_LOG_DIR)) {
            return true;
        }
        Toast.makeText(context, "Error occurred during directory structure creation...", Toast.LENGTH_SHORT).show();
        return false;
    }

    /**
     * Creates a single directory path if it does not already exist.
     */
    private boolean createDirectory(String filePath) {
        String toLocation;
        if(CUSTOM_SMS_DIR.equals("0")) {
            //default
            toLocation = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getPath() + filePath;
        }else{
            //selected from user in settings page
            toLocation = Environment.getExternalStorageDirectory().getPath()+ CUSTOM_SMS_DIR + filePath;
        }
        File directory = new File(toLocation);
        if (!directory.exists()) {
            return (directory.mkdir());
        } else {
            return true;
        }
    }

    /**
     * Handles activity results such as persisted document tree selection.
     */
    @Override
    public void onActivityResult(int paramInt1, int paramInt2, Intent paramIntent) {
        super.onActivityResult(paramInt1, paramInt2, paramIntent);
        if (paramInt1 == MY_PERMISSIONS_REQUEST_READ_WRITE_URI && paramInt2 == -1) {
            Uri dataUri = paramIntent != null ? paramIntent.getData() : null;
            if (dataUri != null) {
                persistedUri = dataUri;
                getContentResolver().takePersistableUriPermission(dataUri,
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                displaySmsPackageName();
            }
        }
    }

    /**
     * Restores or requests persisted storage access for the SMS directory.
     */
    public void requestPersistentUriPermissions()  {
        if (!getContentResolver().getPersistedUriPermissions().isEmpty()) {

            //sort list by persistent time, to take last selected dir location permission
            List<UriPermission> permissions = getContentResolver().getPersistedUriPermissions();
            Collections.sort(permissions, (o1, o2) -> (String.valueOf(o2.getPersistedTime())).compareTo(String.valueOf(o1.getPersistedTime())));
            UriPermission p = permissions.get(0);

            if (p.getUri().toString().contains("ZebraSMS")) {
                persistedUri = p.getUri();
            } else if (!CUSTOM_SMS_DIR.equals("0")) {
                persistedUri = null;
                String fileLocation = p.getUri().toString().split("tree/")[1];
                try {
                    String fileLocationDecoded = new URI(fileLocation).getPath();

                    if(getIntent().getBooleanExtra(Constants.IS_HANDLING_INTENT,false)){
                        clearHandlingIntentWithLog("Folder Permission Not Provided");
                    }

                    openDocumentTree(fileLocationDecoded + SMS_DIR);
                } catch (URISyntaxException e) {
                    Log.e(TAG, e.toString());
                }
            } else {

                if(getIntent().getBooleanExtra(Constants.IS_HANDLING_INTENT,false)){
                    clearHandlingIntentWithLog("Folder Permission Not Provided");
                }

                openDocumentTree("primary:Download/ZebraSMS");
            }
        } else {

            if(getIntent().getBooleanExtra(Constants.IS_HANDLING_INTENT,false)){
                clearHandlingIntentWithLog("Folder Permission Not Provided");
            }
            openDocumentTree("primary:Download/ZebraSMS");
        }
    }

    /**
     * Executes the selected SMS package when the user presses the action button.
     */
    public void executeSms(View view) {
        if(persistedUri != null){
            Uri smsPackageUri = getSmsPackageUri(persistedUri);
            newLogThread = new NewLogThread();
            newLogThread.start();
            if (isSmsPackageUri(smsPackageUri)) {
                String in_xml = "<inArgs><cmdArgs><arg-string>" + smsPackageUri + "</arg-string></cmdArgs></inArgs>";
                executeSmsPackageAsync(in_xml);

            }else{
                SmsPackageUpdateManager smsPackageUpdateManager = SmsPackageUpdateManager.getInstance();
                String unzipLocation = this.getCacheDir().getAbsolutePath() + File.separator + SmsPackageUpdateManager.WORK_DIRECTORY;
                if(smsPackageUpdateManager.isAlreadyExtracted(unzipLocation)) {
                    String in_xml = "<inArgs><cmdArgs><arg-string>" + "</arg-string></cmdArgs></inArgs>";
                    executeSmsPackageAsync(in_xml);
                }else{
                    updateLogEndTags("SMS Package File Not Found");
                    Toast.makeText(ExecuteSmsActivity.this, "SMS Package file not found", Toast.LENGTH_SHORT).show();
                }
            }

        }else{
            Toast.makeText(ExecuteSmsActivity.this, "SMS Package Directory not selected", Toast.LENGTH_SHORT).show();
            requestPersistentUriPermissions();
        }
    }

    /**
     * Returns the SMS package URI from the persisted directory.
     */
    public Uri getSmsPackageUri(Uri persistentUri) {
        return viewModel.getSmsPackageUri(this, persistentUri);
    }

    /**
     * Handles navigation drawer actions for SMS-related flows.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent;
        if (id == R.id.nav_pair_device) {
            disconnect(scannerID);
            appStateManager.getScannerState().getBarcodeDataList().clear();
            updateScannerID(AppStateManager.SCANNER_ID_NONE);
            finish();
            intent = new Intent(ExecuteSmsActivity.this, HomeActivity.class);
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
                updateScannerID(AppStateManager.SCANNER_ID_NONE);
                finish();
                Intent intent1 = new Intent(ExecuteSmsActivity.this, FindCabledScannerActivity.class);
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
     * Handles runtime permission results needed for SMS directories.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == MY_PERMISSIONS_REQUEST_WRITE_STORAGE) {
            if (grantResults[0] == PackageManager.PERMISSION_DENIED) {
                Toast.makeText(ExecuteSmsActivity.this, "You denied storage permission which is needed to create directory structure..", Toast.LENGTH_SHORT).show();
            } else if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (createDirectoryStructure(ExecuteSmsActivity.this)  && createLogDirectoryStructure(ExecuteSmsActivity.this)) {
                    requestPersistentUriPermissions();
                }
            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    /**
     * Updates the globally tracked current scanner ID.
     */
    public static void updateScannerID(int scannerID) {
        AppStateManager.getInstance().getScannerState().setCurrentScannerId(scannerID);
    }

    /**
     * Requests the runtime permissions needed to create SMS directories.
     */
    private void requestRuntimePermissionToCreateDirs(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU && ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

            if(getIntent().getBooleanExtra(Constants.IS_HANDLING_INTENT,false)){
                updateLogEndTags("Folder Permission Not Provided");
            }
            if (ActivityCompat.shouldShowRequestPermissionRationale((Activity) context, Manifest.permission.READ_EXTERNAL_STORAGE)) {
                return;
            } else {
                ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, MY_PERMISSIONS_REQUEST_WRITE_STORAGE);
            }
        } else {
            if (createDirectoryStructure(ExecuteSmsActivity.this) && createLogDirectoryStructure(ExecuteSmsActivity.this)) {
                requestPersistentUriPermissions();
            }

        }
    }

    @Override
    public void scannerBarcodeEvent(@NonNull byte[] barcodeData, int barcodeType, int scannerID) {
    }

    @Override
    public void scannerFirmwareUpdateEvent(FirmwareUpdateEvent firmwareUpdateEvent) {
        switch(firmwareUpdateEvent.getEventType()){
            case SCANNER_UF_SESS_START:
                Log.i(TAG, "SCANNER_UF_SESS_START");
                addLogTags("Firmware update Initialized");
                txtReleaseNoteInfo.setText("Firmware update started...");
                onFWInfoCollected(firmwareUpdateEvent.getPluginPath());
                appStateManager.getScannerState().setFirmwareUpdateInProgress(true);
                onSessionStart();
                updateButton(getResources().getString(R.string.firmware_updating));
                onProgressStart(firmwareUpdateEvent.getMaxRecords());
                appStateManager.getScannerState().setSMSExecutionInProgress(true);
                break;
            case SCANNER_UF_DL_START:
                Log.i(TAG, "SCANNER_UF_DL_START");
                if(!txtReleaseNoteInfo.getText().toString().contains("Firmware downloading...")){
                    txtReleaseNoteInfo.append("\nFirmware downloading...");
                }
                break;
            case SCANNER_UF_DL_PROGRESS:
                Log.i(TAG, "SCANNER_UF_DL_PROGRESS");
                if(firmwareUpdateEvent.getCurrentRecord() != 0) {
                    onProgressUpdate(firmwareUpdateEvent.getCurrentRecord(), firmwareUpdateEvent.getMaxRecords());
                }
                break;
            case SCANNER_UF_DL_END:
                Log.i(TAG, "SCANNER_UF_DL_END");
                if(!txtReleaseNoteInfo.getText().toString().contains("Firmware downloaded...")) {
                    txtReleaseNoteInfo.append("\nFirmware downloaded...");
                }
                break;
            case SCANNER_UF_SESS_END:
                Log.i(TAG, "SCANNER_UF_SESS_END");
                addLogTags("Firmware Update Succeeded");
                txtReleaseNoteInfo.append("\nFirmware updated successfully...");
                onSessionEnd();
                isWaitingForFWUpdateCompletion = true;
                updateButton(getResources().getString(R.string.firmware_updated));
                onRebootStarted();
                appStateManager.getScannerState().setSMSExecutionInProgress(false);
                break;
            case SCANNER_UF_STATUS:
                Log.i(TAG, "SCANNER_UF_STATUS");
                updateLogEndTags("Firmware Update Aborted");
                onUpdateFirmwareState(firmwareUpdateEvent.getStatus());
                break;
            default:
                break;
        }
    }

    @Override
    public void scannerImageEvent(@NonNull byte[] imageData) {
    }

    @Override
    public void scannerVideoEvent(@NonNull byte[] videoData) {
    }

    /**
     * Handles scanner configuration update events and updates SMS execution UI state.
     */
    @Override
    public void scannerConfigurationUpdateEvent(ConfigurationUpdateEvent configurationUpdateEvent) {
        switch (configurationUpdateEvent.getEventType()) {
            case SCANNER_UC_SESS_START:
                addLogTags("Configuration update Initialized");
                appStateManager.getScannerState().setSMSExecutionInProgress(true);
                onConfigProgressStart(configurationUpdateEvent.getMaxRecords());
                break;
            case SCANNER_UC_PROGRESS:
                onConfigProgressUpdate(configurationUpdateEvent.getCurrentRecord(),configurationUpdateEvent.getMaxRecords());
                break;
            case SCANNER_UC_SESS_END:
                updateLogEndTags("Configuration update succeeded");
                onConfigSessionEnd();
                break;
            case SCANNER_UC_STATUS:
                updateLogEndTags("Configuration Update Failed!");
                persistedUri = null;
                Log.i(TAG,"\nConfiguration Update failed - "+ getFlashResponseErrorDescription(configurationUpdateEvent.getStatus()));
                break;
            default:
                break;
        }
    }

    /**
     * Starts the configuration progress UI with the provided maximum value.
     */
    public void onConfigProgressStart(int max) {
        runOnUiThread(() -> {
            dialogSMSProgress = new Dialog(ExecuteSmsActivity.this);
            dialogSMSProgress.requestWindowFeature(Window.FEATURE_NO_TITLE);
            DialogSmsProgressBinding smsProgressBinding = DialogSmsProgressBinding.inflate(getLayoutInflater());
            dialogSMSProgress.setContentView(smsProgressBinding.getRoot());
            progressBar = smsProgressBinding.progressBar;
            progressBar.setMax(max);
            Window window = dialogSMSProgress.getWindow();
            if (window != null) {
                dialogSMSProgress.getWindow().setLayout(getX(), getY());
            }
            dialogSMSProgress.setCancelable(false);
            dialogSMSProgress.setCanceledOnTouchOutside(false);
            if (!isFinishing()) {
                Log.i(TAG, "Show Progress dialog start");
                dialogSMSProgress.show();
                txtPercentage = smsProgressBinding.txtPercentage;
                txtPercentage.setText("0%");
            }
            if(!txtReleaseNoteInfo.getText().toString().contains("Configuration Update started...")){
                txtReleaseNoteInfo.append("\nConfiguration Update downloading...");
            }
            updateButton(getResources().getString(R.string.configuration_updating));
        });

    }

    /**
     * Updates the configuration progress UI for the current step.
     */
    public void onConfigProgressUpdate(int current, int max) {
        runOnUiThread(() -> {
            if (progressBar != null) {
                progressBar.setProgress(current);
                double percentage = (current * 100.0 / max);
                int iPercentage = (int) percentage;
                if (txtPercentage != null) {
                    txtPercentage.setText(String.format("%s%%", iPercentage));
                }
            }
            if (dialogSMSProgress != null && !dialogSMSProgress.isShowing() && !isFinishing()) {
                Log.i(TAG, "Show Progress dialog progress");
                dialogSMSProgress.show();
            }
            if(!txtReleaseNoteInfo.getText().toString().contains("Configuration Update In Progress...")){
                txtReleaseNoteInfo.append("\nConfiguration Update In Progress...");
            }
        });
    }

    /**
     * Completes the configuration session and updates the UI state.
     */
    public void onConfigSessionEnd() {
        runOnUiThread(() -> {
            if (dialogSMSProgress != null) {
                if (txtPercentage != null) {
                    txtPercentage.setText("100%");
                }
                Log.i(TAG, "Show Progress dialog end");
                displaySupportedModels();
                dialogSMSProgress.dismiss();
                updateButton(getResources().getString(R.string.configuration_updated));
                appStateManager.getScannerState().setSMSExecutionInProgress(false);
            }
            if(!txtReleaseNoteInfo.getText().toString().contains("Configuration Update Completed...")){
                txtReleaseNoteInfo.append("\nConfiguration Update Completed...");
            }
        });
    }

    /**
     * Displays the supported scanner models for the loaded SMS package.
     */
    public void displaySupportedModels(){
        ConfigHelper.getInstance();
        ArrayList<ScannerConfigModel> models = ConfigHelper.scannerConfig.getSCNCNFGMetaData().getModels();
        StringBuilder releaseNoteInfo = new StringBuilder();
        releaseNoteInfo.append("SUPPORTED MODELS\n");
        for(ScannerConfigModel scannerConfigModel : models){
            releaseNoteInfo.append("\n");
            releaseNoteInfo.append(scannerConfigModel.getModelValue());
        }
        txtReleaseNoteInfo.setText(releaseNoteInfo);
    }

    /**
     * Returns the dialog width used for progress and reboot dialogs.
     */
    private int getX() {
        final float scale = this.getResources().getDisplayMetrics().density;
        int x = (int) (dialogSMSReconnectionX * scale + 0.5f);
        Point size = new Point();
        this.getWindowManager().getDefaultDisplay().getSize(size);
        int width = size.x;
        return width - x;
    }

    /**
     * Returns the dialog height used for progress and reboot dialogs.
     */
    private int getY() {
        final float scale = this.getResources().getDisplayMetrics().density;
        return (int) (dialogSMSProgessY * scale + 0.5f);
    }

    /**
     * Displays collected firmware package information in the UI.
     */
    public void onFWInfoCollected(String info) {
        runOnUiThread(() -> {
            binding.appBar.contentExecuteSms.layoutExecuteSms.setVisibility(View.VISIBLE);
            UpdatePlugInName(info);
        });
    }

    /**
     * Starts the firmware update progress UI with the provided maximum value.
     */
    public void onProgressStart(int max) {
        runOnUiThread(() -> {
            progressBar = fwProgressBinding.progressBar;
            progressBar.setMax(max);

            Window window = dialogFwProgress.getWindow();
            if (window != null) {
                dialogFwProgress.getWindow().setLayout(getX(), getY());
            }
            dialogFwProgress.setCancelable(false);
            dialogFwProgress.setCanceledOnTouchOutside(false);
            if (!isFinishing()) {
                Log.i(TAG, "Show Progress dialog");
                dialogFwProgress.show();
                txtPercentage = fwProgressBinding.txtPercentage;
                txtPercentage.setText("0%");
            }
        });

    }

    /**
     * Updates the firmware progress UI for the current download step.
     */
    public void onProgressUpdate(int current, int max) {
        runOnUiThread(() -> {
            if (progressBar != null) {
                progressBar.setProgress(current);
                double percentage = (current * 100.0 / max);
                int iPercentage = (int) percentage;
                if (txtPercentage != null) {
                    txtPercentage.setText(String.format("%s%%", iPercentage));
                }
            }
            if (dialogFwProgress != null && !dialogFwProgress.isShowing() && !isFinishing()) {
                Log.i(TAG, "Show Progress dialog");
                dialogFwProgress.show();
            }
        });
    }

    /**
     * Ends the firmware update session and dismisses the progress dialog.
     */
    public void onSessionEnd() {
        runOnUiThread(() -> {
            if (dialogFwProgress != null) {
                if (txtPercentage != null) {
                    txtPercentage.setText("100%");
                }
                dialogFwProgress.dismiss();
                dialogFwProgress = null;
                fwProgressBinding = null;
            }
        });
    }

    /**
     * Updates the UI for a firmware update failure state.
     */
    public void onUpdateFirmwareState(DCSSDKDefs.DCSSDK_RESULT dcssdk_result) {
        turnOffLEDPattern();
        if (!isFinishing() && dialogFwProgress != null) {
            dialogFwProgress.dismiss();
            dialogFwProgress = null;
            fwProgressBinding = null;
        }

        if (dcssdk_result != DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_FIRMWARE_UPDATE_ABORTED) {
            if (dcssdk_result == DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_FAILURE) {
                runOnUiThread(() -> UpdateStatus(View.VISIBLE, null));
            } else {
                final String failureReason  = getFlashResponseErrorDescription(dcssdk_result);
                runOnUiThread(() -> UpdateStatus(View.VISIBLE, failureReason));
            }
        } else{
            runOnUiThread(() -> {
                UpdateStatus(View.VISIBLE, null);
                txtReleaseNoteInfo.append("\nFirmware aborted...");
                binding.appBar.contentExecuteSms.tblRowSmsExecutionSuccess.setVisibility(View.GONE);
            });
        }


    }

    /**
     * Returns a user-friendly flash response error description.
     */
    private String getFlashResponseErrorDescription(DCSSDKDefs.DCSSDK_RESULT statusCode) {
        switch (statusCode) {
            case DCSSDK_RESULT_FIRMWARE_UPDATE_FAILED_LOW_BATTERY_LEVEL:
                return this.getResources().getString(R.string.update_failed_low_battery_level);
            case DCSSDK_RESULT_FIRMWARE_UPDATE_FAILED_COMMANDS_ARE_OUT_OF_SYNC:
                return this.getResources().getString(R.string.update_failed_commands_are_out_of_sync);
            case DCSSDK_RESULT_FIRMWARE_UPDATE_FAILED_HAS_OVERLAPPING_ADDRESS:
                return this.getResources().getString(R.string.update_failed_has_overlapping_address);
            case DCSSDK_RESULT_FIRMWARE_UPDATE_FAILED_LOAD_COUNT_ERROR:
                return this.getResources().getString(R.string.update_failed_load_count_error);
            case DCSSDK_RESULT_INVALID_CONFIG_FILE:
                return this.getResources().getString(R.string.config_failed_invalid_config_file);
            case DCSSDK_RESULT_INCOMPATIBLE_CONFIG_FILE:
                return this.getResources().getString(R.string.config_failed_incompatible_config_file);
            default:
                return this.getResources().getString(R.string.update_failed_unknown_error);
        }
    }

    /**
     * Updates SMS status rows and optional failure reason in the UI.
     */
    private void UpdateStatus(int visibility, String reason) {
        binding.appBar.contentExecuteSms.tblRowSmsStatus.setVisibility(visibility);

        if (null == reason) {
            binding.appBar.contentExecuteSms.tblRowSmsStatusReason.setVisibility(View.GONE);
        } else {
            binding.appBar.contentExecuteSms.tblRowSmsStatusReason.setVisibility(View.VISIBLE);
            binding.appBar.contentExecuteSms.txtSmsStatusReason.setText(reason);
        }

    }

    /**
     * Turns on the scanner LED pattern for SMS execution feedback.
     */
    private void turnOnLEDPattern() {
        String inXML = "<inArgs><scannerID>" + scannerID + "</scannerID><cmdArgs><arg-int>" +
                85 + "</arg-int></cmdArgs></inArgs>";
        StringBuilder outXML = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, inXML, outXML, scannerID);
    }

    /**
     * Turns off the scanner LED pattern after SMS execution feedback.
     */
    private void turnOffLEDPattern() {
        String inXML = "<inArgs><scannerID>" + scannerID + "</scannerID><cmdArgs><arg-int>" +
                90 + "</arg-int></cmdArgs></inArgs>";
        StringBuilder outXML = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, inXML, outXML, scannerID);
    }

    /**
     * Creates the firmware update progress dialog and cancel handling.
     */
    public void onSessionStart() {
        runOnUiThread(() -> {
            dialogFwProgress = new Dialog(ExecuteSmsActivity.this);
            dialogFwProgress.requestWindowFeature(Window.FEATURE_NO_TITLE);
            fwProgressBinding = DialogFwProgressBinding.inflate(getLayoutInflater());
            dialogFwProgress.setContentView(fwProgressBinding.getRoot());
            fwProgressBinding.btnCancel.setOnClickListener(v -> {

                alertDialogForValidateFirmwareUpdate.setMessage(R.string.msg_firmware_update_validation)
                        .setCancelable(false)
                        .setPositiveButton(R.string.alert_action_title_yes, (dialog, id) -> {
                            String in_xml = "<inArgs><scannerID>" + scannerID + "</scannerID></inArgs>";
                            abortFirmwareUpdateAsync(in_xml);
                            updateLogEndTags("Firmware update cancelled by user");
                        })
                        .setNegativeButton(R.string.alert_action_title_no, (dialog, id) -> dialog.cancel());
                AlertDialog alert = alertDialogForValidateFirmwareUpdate.create();
                alert.setTitle(R.string.title_firmware_update_validation);
                alert.show();
            });
        });
    }

    /**
     * Displays the SMS or firmware package file name in the UI.
     */
    private void UpdatePlugInName(String plugInName) {
        File file = new File(plugInName);
        String fileName = file.getName();
        TextView textView = binding.appBar.contentExecuteSms.txtSmsPackageName;
        if(plugInName.contains("%")) {
            textView.setText(Uri.parse(plugInName).getPath());
        } else {
            textView.setText(fileName);
        }
    }

    /**
     * Starts the reboot handling flow after a successful firmware update.
     */
    public void onRebootStarted() {
        addLogTags("Scanner Reboot Success");
        isWaitingForFWUpdateCompletion = true;
        getIntent().putExtra(Constants.FW_REBOOT, true);

        showRebooting();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            disconnect(fwUpdatingScanner.getScannerID());
            appStateManager.getScannerState().getBarcodeDataList().clear();
            appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            appStateManager.getScannerState().setSMSExecutionInProgress(true);
        }, 2000);
    }

    /**
     * Receives scanner appearance callbacks and restores communication when needed.
     */
    @Override
    public boolean scannerHasAppeared(int scannerID) {
        if (fwUpdatingScanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_SNAPI) {
            AppStateManager.sdkHandler.dcssdkEstablishCommunicationSession(fwUpdatingScanner.getScannerID());
        } else if (fwUpdatingScanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_CDC) {
            AppStateManager.sdkHandler.dcssdkEstablishCommunicationSession(fwUpdatingScanner.getScannerID());
        }
        return true;
    }

    /**
     * Receives scanner disappearance callbacks required by the delegate.
     */
    @Override
    public boolean scannerHasDisappeared(int scannerID) {
        return false;
    }

    /**
     * Updates UI and scanner state after the scanner reconnects.
     */
    @Override
    public boolean scannerHasConnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        if (isWaitingForFWUpdateCompletion && dialogFwRebooting != null) {
            dialogFwRebooting.dismiss();
            dialogFwRebooting = null;
        }
        if (isWaitingForFWUpdateCompletion && dialogFwReconnectScanner != null) {
            dialogFwReconnectScanner.dismiss();
            dialogFwReconnectScanner = null;
        }
        appStateManager.getScannerState().setScannerConnectedAfterSMS(true);
        appStateManager.getScannerState().setSMSExecutionInProgress(false);
        appStateManager.getScannerState().setCurrentConnectedScannerID(scannerID);
        return false;
    }

    /**
     * Handles disconnect behavior during normal and reboot flows.
     */
    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);
        if (isWaitingForFWUpdateCompletion) {
            pnpHandler.sendMessageDelayed(pnpHandler.obtainMessage(1), 180000);
        } else {
            updateLogEndTags("Scanner Disconnected... failed to update SMS Package");
            appStateManager.getScannerState().getBarcodeDataList().clear();
            finish();
        }

        return true;
    }

    /**
     * Returns to the active scanner screen when a scanner is still connected.
     */
    @Override
    public void onBackPressed() {
        if(appStateManager.getAnyScannerConnectedStatus()){
            Intent intent = new Intent(ExecuteSmsActivity.this, ActiveScannerActivity.class);
            intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentConnectedScanner().getScannerName());
            intent.putExtra(Constants.SCANNER_ADDRESS, appStateManager.getScannerState().getCurrentConnectedScanner().getScannerHWSerialNumber());
            intent.putExtra(Constants.SCANNER_ID, appStateManager.getScannerState().getCurrentConnectedScanner().getScannerID());
            intent.putExtra(Constants.SCANNER_TYPE, appStateManager.getScannerState().getCurrentScannerType());
            intent.putExtra(Constants.AUTO_RECONNECTION, appStateManager.getScannerState().getCurrentConnectedScanner().isAutoCommunicationSessionReestablishment());
            intent.putExtra(Constants.CONNECTED, true);
            startActivity(intent);
        }else {
            super.onBackPressed();
        }
    }

    /**
     * Updates the SMS execution button area to show current progress state.
     */
    public void updateButton(String updateBtnText) {
        runOnUiThread(() -> {
            binding.appBar.contentExecuteSms.tblRowSmsExecutionSuccess.setVisibility(View.VISIBLE);
            binding.appBar.contentExecuteSms.txtSmsSuccess.setText(updateBtnText);
            binding.appBar.contentExecuteSms.tblRowExecuteSms.setVisibility(View.GONE);
        });
    }

    /**
     * Shows the rebooting dialog while waiting for the scanner to restart.
     */
    private void showRebooting() {
        runOnUiThread(() -> {
            Log.i(TAG, "Show Rebooting dialog");
            if (!isFinishing()) {
                dialogFwRebooting = new Dialog(ExecuteSmsActivity.this);
                dialogFwRebooting.requestWindowFeature(Window.FEATURE_NO_TITLE);
                DialogFwRebootingBinding rebootingBinding = DialogFwRebootingBinding.inflate(getLayoutInflater());
                dialogFwRebooting.setContentView(rebootingBinding.getRoot());
                rebootingBinding.btnCancel.setOnClickListener(v -> {
                    updateLogEndTags("Rebooting cancelled by user");
                    dialogFwRebooting.dismiss();
                    dialogFwRebooting = null;
                    finish();
                });

                dotProgressBar = rebootingBinding.progressBar;
                dotProgressBar.setDotsCount(6);

                Window window = dialogFwRebooting.getWindow();
                if (window != null) {
                    dialogFwRebooting.getWindow().setLayout(getX(), getY());
                }
                dialogFwRebooting.setCancelable(false);
                dialogFwRebooting.setCanceledOnTouchOutside(false);
                Log.i(TAG, "Showing dot progress dialog");
                dialogFwRebooting.show();
            } else {
                finish();
            }
        });
    }

    /**
     * Shows the reconnect dialog with a pairing barcode after reboot.
     */
    private void reconnectScanner() {
        getIntent().putExtra(Constants.FW_REBOOT, false);
        setWaitingForFWRebootInSMS(true);

        if (!isFinishing()) {
            dialogFwReconnectScanner = new Dialog(ExecuteSmsActivity.this);
            dialogFwReconnectScanner.requestWindowFeature(Window.FEATURE_NO_TITLE);
            DialogFwReconnectScannerBinding reconnectBinding = DialogFwReconnectScannerBinding.inflate(getLayoutInflater());
            dialogFwReconnectScanner.setContentView(reconnectBinding.getRoot());
            reconnectBinding.btnCancel.setOnClickListener(v -> {
                updateLogEndTags("Rebooting cancelled by user");
                dialogFwReconnectScanner.dismiss();
                dialogFwReconnectScanner = null;
                finish();
            });
            frameLayoutBarcode = reconnectBinding.scanToConnectBarcode;
            barCodeView = null;

            if (fwUpdatingScanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_SNAPI) {
                barCodeView = AppStateManager.sdkHandler.dcssdkGetUSBSNAPIWithImagingBarcode();
            } else {
                barCodeView = AppStateManager.sdkHandler.dcssdkGetPairingBarcode(BaseActivity.selectedProtocol, BaseActivity.selectedConfig);
                if (barCodeView == null) {
                    barCodeView = AppStateManager.sdkHandler.dcssdkGetPairingBarcode(BaseActivity.selectedProtocol, BaseActivity.selectedConfig, HomeActivity.btAddress);
                }
            }
            if (barCodeView != null && frameLayoutBarcode != null) {
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
                Display display = getWindowManager().getDefaultDisplay();
                Point size = new Point();
                display.getSize(size);
                int width = size.x;
                int x = width * 7 / 10;
                int y = x / 3;
                barCodeView.setSize(x, y);
                frameLayoutBarcode.addView(barCodeView, layoutParams);
            }
            dialogFwReconnectScanner.setCancelable(false);
            dialogFwReconnectScanner.setCanceledOnTouchOutside(false);
            dialogFwReconnectScanner.show();

            Window window = dialogFwReconnectScanner.getWindow();
            if (window != null) {
                window.setLayout(LinearLayout.LayoutParams.MATCH_PARENT, getY());
            }
        } else {
            finish();
        }
    }

    /**
     * Returns a plain-text summary of the current scanner asset details.
     */
    public String getTxtAssetDetails(){
        return viewModel.getTxtAssetDetails();
    }

    /**
     * Returns an XML-formatted summary of the current scanner asset details.
     */
    public String getXmlAssetDetails(){
        return viewModel.getXmlAssetDetails();
    }

    /**
     * Adds a log entry describing a successful SMS or firmware step.
     */
    public void addLogTags(String logMessage){
        LOG_DATA = viewModel.createProgressLogData(iLogFormat, sdf.format(new Date()), logMessage);
        newLogThread.updateTags(LOG_DATA);
        Log.i(TAG,LOG_DATA);
    }

    /**
     * Writes the final log entries and stops background log processing.
     */
    public void updateLogEndTags(String logMessage){
        LOG_DATA = viewModel.createEndLogData(iLogFormat, sdf.format(new Date()), logMessage);
        newLogThread.updateTags(LOG_DATA);
        Log.i(TAG,LOG_DATA);
        newLogThread.threadStop();
    }

    /**
     * Background thread that writes SMS execution log updates to disk.
     */
    public class NewLogThread extends Thread{
        boolean isUpdateTags = true;
        String logData = "";
        boolean bStartEndThread = true;

        /**
         * Writes pending log updates while the thread remains active.
         */
        @Override
        public void run() {
            super.run();
            while (bStartEndThread){ //Thread will be live until the while loop is false
                if(isUpdateTags){ //LogFile will execute only when isUpdateTags is True
                    if(logFilePath == null){
                        LogFile.initiateLogFile(iLogFormat,
                                "" + scannerID,
                                viewModel.getModelNumber(),
                                viewModel.getSerialNumber(),
                                viewModel.getDom(),
                                viewModel.getCurrentFirmware(),
                                viewModel.getConfigName(),
                                viewModel.getConnectionMode());
                    }else{
                        try {
                            LogFile.writeTxtOrXmlContentToFile(logData,logFilePath);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    isUpdateTags = false;
                }
            }
        }

        /**
         * Queues new log content for the background thread to persist.
         */
        public void updateTags(String sLogData){
            logData =  sLogData;
            isUpdateTags = true;
        }

        /**
         * Stops the logging thread and clears the current log file path.
         */
        public void threadStop(){
            bStartEndThread = false;
            logFilePath = null;
        }
    }




}