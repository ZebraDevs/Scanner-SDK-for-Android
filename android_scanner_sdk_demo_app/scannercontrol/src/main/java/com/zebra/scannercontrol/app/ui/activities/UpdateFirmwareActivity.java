package com.zebra.scannercontrol.app.ui.activities;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;


import androidx.annotation.NonNull;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.Nullable;
import androidx.core.view.GravityCompat;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.Display;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.zebra.barcode.sdk.sms.ConfigurationUpdateEvent;
import com.zebra.commoniolib.usbiomgr;
import com.zebra.scannercontrol.BarCodeView;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.FirmwareUpdateEvent;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityUpdateFirmwareBinding;
import com.zebra.scannercontrol.app.databinding.DialogBleComModeDetectedBinding;
import com.zebra.scannercontrol.app.databinding.DialogFirmwareHelpBinding;
import com.zebra.scannercontrol.app.databinding.DialogFwProgressBinding;
import com.zebra.scannercontrol.app.databinding.DialogFwReconnectScannerBinding;
import com.zebra.scannercontrol.app.databinding.DialogFwRebootingBinding;
import com.zebra.scannercontrol.app.databinding.DialogMultipleDatFilesBinding;
import com.zebra.scannercontrol.app.databinding.DialogNoPluginBinding;
import com.zebra.scannercontrol.app.databinding.DialogPluginPathChangeBinding;
import com.zebra.scannercontrol.app.databinding.DialogPluginScannerMismatchBinding;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.model.ScannerPlugIn;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.helpers.ui.DotsProgressBar;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.UpdateFirmwareViewModel;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;

public class UpdateFirmwareActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener, ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate, ScannerAppEngine.IScannerAppEngineDevEventsDelegate {
    static final int FILE_SELECT_REQUEST_READ_EX_STORAGE = 10;
    final int communicationModeBTLE = 4;
    int scannerID;
    int dialogFWProgessX = 90;
    int dialogFWProgessY = 220;
    int dialogFWReconnectionY = 250;
    int dialogFWReconnectionX = 50;
    int communicationMode = -1;
    int fwMax;

    static boolean fwReboot;
    static boolean processMultiplePlugIn = false;
    static boolean isWaitingForFWUpdateToComplete;

    static final String INTENT_CATEGORY_DEFAULT = "android.intent.category.DEFAULT";
    static final String PACKAGE_NAME_FORMATTER = "package:%s";
    String readWritePermission = "rw";
    String documentUriString;
    private String currentScannerFirmwareVersion;
    private String currentScannerModelNumber;

    static Future<?> cmdExecTask = null;
    static File selectedPlugIn = null;
    static DCSScannerInfo fwUpdatingScanner;
    static Dialog dialogFwProgress;
    static Dialog dialogFwRebooting;
    static Dialog dialogFwReconnectScanner;
    static Dialog dialogFWHelp;

    Menu menu;
    MenuItem pairNewScannerMenu;
    ProgressBar progressBar;
    DotsProgressBar dotProgressBar;
    TextView txtPercentage;
    BarCodeView barCodeView = null;
    FrameLayout llBarcode = null;
    AlertDialog.Builder alertDialogForValidateFirmwareUpdate;
    Uri documentUri;
    private usbiomgr usbCommonIOManager;
    private ActivityUpdateFirmwareBinding binding;
    private UpdateFirmwareViewModel viewModel;
    private final ExecutorService backgroundExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final AppStateManager appStateManager = AppStateManager.getInstance();
    private Handler pnpHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            if (msg.what == 1) {
                if (dialogFwRebooting != null) {
                    dialogFwRebooting.dismiss();
                    dialogFwRebooting = null;
                    ShowReconnectScanner();
                }
            }
        }
    };

    public static int dpToPx(int dp) {
        return (int) (dp * Resources.getSystem().getDisplayMetrics().density);
    }

    public static int pxToDp(int px) {
        return (int) (px / Resources.getSystem().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUpdateFirmwareBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(UpdateFirmwareViewModel.class);
        viewModel.loadScannerInfo(getIntent());
        alertDialogForValidateFirmwareUpdate = new AlertDialog.Builder(this);
        UIEnhancer.configureOrientation(this);

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        setSupportActionBar(binding.appBar.subActionbar);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(R.string.title_activity_update_firmware);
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
        isWaitingForFWUpdateToComplete = false;
        viewModel.setWaitingForFwUpdateToComplete(false);
        fwUpdatingScanner = appStateManager.getScannerState().getCurrentConnectedScanner();
        Log.i("ScannerControl", "Adding Update FW IScannerAppEngineDevEventsDelegate into list");
        addDevConnectionsDelegate(this);
        addDevEventsDelegate(this);
        communicationMode = viewModel.getCommunicationMode();
        ShowBLEModeDialog(communicationMode);
        fwReboot = viewModel.isFwReboot();
        getScannerFirmwareVersion();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isWaitingForFWUpdateToComplete) {
            Log.i("ScannerControl", "onPause Removing Update FW IScannerAppEngineDevEventsDelegate from list");
            removeDevEventsDelegate(this);
        }

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.i("ScannerControl", "onDestroy Removing Update FW IScannerAppEngineDevEventsDelegate from list");
        removeDevConnectiosDelegate(this);
        removeDevEventsDelegate(this);
        appStateManager.getScannerState().setFirmwareUpdateInProgress(false);
        backgroundExecutor.shutdown();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dialogFWHelp != null && dialogFWHelp.isShowing()) {
            dialogFWHelp.dismiss();
            dialogFWHelp = null;
        }
        viewModel.refreshFwRebootFromIntent(getIntent());
        fwReboot = viewModel.isFwReboot();



        if (!fwReboot && isWaitingForFWUpdateToComplete) {
            Log.i("ScannerControl", "Waiting for fw update to be completed");
        }  else if (fwReboot) {
            appStateManager.getScannerState().setFirmwareUpdateInProgress(false);
            if(appStateManager.getAppSettings().getSelectedFirmware() != null){
                documentUri =appStateManager.getAppSettings().getSelectedFirmware();
                runUiUpdaterAsync(fwReboot);
            }
        }
        else {
            if (dialogFwProgress == null && dialogFwRebooting == null ) {
                if (appStateManager.getScannerState().getCurrentConnectedScanner() != null) {

                    boolean fileAccess =false;
                    ParcelFileDescriptor parcelFileDescriptor = null;
                    try {
                        parcelFileDescriptor = getApplicationContext().getContentResolver().openFileDescriptor(appStateManager.getAppSettings().getSelectedFirmware(), readWritePermission);
                        FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
                        InputStream inputStream = new FileInputStream(fileDescriptor);
                        inputStream.close();
                        fileAccess =true;
                    } catch (SecurityException se) {
                        Toast toast = Toast.makeText(getApplicationContext(), "App functionality might be limited due to not granting storage access permission.", Toast.LENGTH_LONG);
                        toast.show();
                    } catch (Exception e) {
                        fileAccess =false;
                    }finally {
                        closeSafely(parcelFileDescriptor);
                    }

                    if (fileAccess) {
                        binding.appBar.contentUpdateFirmware.tblRowSelectFirmware.setVisibility(View.GONE);
                        runUiUpdaterAsync(fwReboot);
                        binding.appBar.contentUpdateFirmware.tblRowFwUpdate.setVisibility(View.VISIBLE);
                    } else {
                        binding.appBar.contentUpdateFirmware.tblRowFwUpdate.setVisibility(View.GONE);
                    }

                }
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == FILE_SELECT_REQUEST_READ_EX_STORAGE) {

            if (data != null) {

                appStateManager.getAppSettings().setFirmwareFile(new File(String.valueOf(data.getData())));
                documentUri =data.getData();
                if(viewModel.isUnsupportedProviderUri(documentUri)){

                    runOnUiThread(() -> {
                        binding.appBar.contentUpdateFirmware.layoutUpdateFirmware.setVisibility(View.GONE);
                        ShowPlugInPathChangeDialog();
                    });

                } else{
                    documentUriString = documentUri.toString();
                    viewModel.setDocumentUriString(documentUriString);
                    appStateManager.getAppSettings().setSelectedFirmware(documentUri);
                    runUiUpdaterAsync(fwReboot);
                }

            }
        } else {
            binding.appBar.contentUpdateFirmware.tblRowFwUpdate.setVisibility(View.GONE);
        }

    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.firmware, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.

        switch (item.getItemId()) {
            case R.id.firmware_help: {
                if (!isFinishing()) {
                    dialogFWHelp = new Dialog(UpdateFirmwareActivity.this);
                    dialogFWHelp.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    DialogFirmwareHelpBinding helpBinding = DialogFirmwareHelpBinding.inflate(getLayoutInflater());
                    dialogFWHelp.setContentView(helpBinding.getRoot());
                    dialogFWHelp.setCancelable(false);
                    dialogFWHelp.setCanceledOnTouchOutside(false);
                    dialogFWHelp.show();
                    helpBinding.url.setMovementMethod(LinkMovementMethod.getInstance());
                    helpBinding.btnOk.setOnClickListener(v -> {
                        dialogFWHelp.dismiss();
                        dialogFWHelp = null;
                    });
                }
                return true;
            }
            case android.R.id.home:{
                super.onBackPressed();
                appStateManager.getAppSettings().setSelectedFirmware(null);
                appStateManager.getAppSettings().setFirmwareFile(null);
                return true;
            }
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    /**
     * This method is used to check file existence with given Uri
     * @param firmwarePath Uri to be checked
     * @return true if file exist
     */
    private boolean isFileExists(Uri firmwarePath) {


        if (null != firmwarePath) {
            ParcelFileDescriptor parcelFileDescriptor = null;
            try {
                parcelFileDescriptor = getApplicationContext().getContentResolver().openFileDescriptor(firmwarePath, readWritePermission);
                FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
                InputStream inputStream = new FileInputStream(fileDescriptor);
                inputStream.close();
                return true;
            } catch (Exception e) {
                return false;
            }finally {
                closeSafely(parcelFileDescriptor);
            }
        }else {
            return false;
        }
    }
    private boolean ShowFirmwareInfo(boolean bFwReboot) {
        List<ScannerPlugIn> matchingPlugins = new ArrayList<ScannerPlugIn>();
        File fileDownloadDir =appStateManager.getAppSettings().getFirmwareFile();
        if (viewModel.isPlugInUri(appStateManager.getAppSettings().getSelectedFirmware())) {

            String scannerModel = getScannerModelNumber(scannerID); // 533

            String unzipLocation = this.getCacheDir().getAbsolutePath() + File.separator;
            String metaDataFilePath = extractMetaData(unzipLocation, appStateManager.getAppSettings().getSelectedFirmware());
            List<String> metaSupportedModels = viewModel.getSupportedModels(metaDataFilePath);

            if (metaSupportedModels.contains(scannerModel)) {
                final String plugInRev = viewModel.getPlugInRev(metaDataFilePath);
                ScannerPlugIn matchingPlugin = new ScannerPlugIn(fileDownloadDir, metaSupportedModels, plugInRev);
                matchingPlugins.add(matchingPlugin);
            }


            if (matchingPlugins.isEmpty()) {
                // Plug-in model mis match
                runOnUiThread(() -> {
                    binding.appBar.contentUpdateFirmware.layoutUpdateFirmware.setVisibility(View.GONE);
                    ShowPlugInScannerMismatchDialog();
                });
            } else if (matchingPlugins.size() == 1) {
                // Only one matching plug-in available
                ProcessPlugIn(matchingPlugins.get(0).getPath(), bFwReboot);
            } else {
                // Plug-in model mis match
                runOnUiThread(() -> {
                    binding.appBar.contentUpdateFirmware.layoutUpdateFirmware.setVisibility(View.GONE);
                    ShowPlugInScannerMismatchDialog();
                });
            }
        } else if (viewModel.isDatUri(appStateManager.getAppSettings().getSelectedFirmware())) {
            String unzipLocation = this.getCacheDir().getAbsolutePath() + File.separator;
            copyDatFile(unzipLocation, appStateManager.getAppSettings().getSelectedFirmware());
            ProcessPlugIn(fileDownloadDir, bFwReboot);
        } else {
            // No DAT or Plug-in files in Download folder
            runOnUiThread(() -> {
                binding.appBar.contentUpdateFirmware.layoutUpdateFirmware.setVisibility(View.GONE);
                ShowNoPlugInFoundDialog();
            });
        }

        return true;
    }

    private void ShowMultipleFWFilesFoundDialog(boolean isPlugIn) {
        if (!isFinishing()) {
            final Dialog dialog = new Dialog(UpdateFirmwareActivity.this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            DialogMultipleDatFilesBinding multipleBinding = DialogMultipleDatFilesBinding.inflate(getLayoutInflater());
            dialog.setContentView(multipleBinding.getRoot());
            if (isPlugIn) {
                multipleBinding.txtMsg.setText(R.string.multiple_plug_in_files_msg_1);
                multipleBinding.txtTitle.setText(R.string.multiple_plugin_files);
            }
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
            multipleBinding.btnOk.setOnClickListener(v -> dialog.dismiss());
        }
    }

    /**
     * Display dialog for ble mode suggesting that firmware update will be much faster with bluetooth classic
     *
     * @param communicationMode Communication mode of the scanner
     */
    private void ShowBLEModeDialog(int communicationMode) {
        if (!isFinishing() && communicationMode == communicationModeBTLE && !fwReboot) {

            final Dialog firmwareUpdateClassicModeDialog = new Dialog(UpdateFirmwareActivity.this);
            firmwareUpdateClassicModeDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            DialogBleComModeDetectedBinding bleBinding = DialogBleComModeDetectedBinding.inflate(getLayoutInflater());
            firmwareUpdateClassicModeDialog.setContentView(bleBinding.getRoot());

            bleBinding.txtMessageBleMode.setText(R.string.ble_communication_mode_detected);
            firmwareUpdateClassicModeDialog.setCancelable(false);
            firmwareUpdateClassicModeDialog.setCanceledOnTouchOutside(false);
            firmwareUpdateClassicModeDialog.show();
            bleBinding.btnOk.setOnClickListener(v -> firmwareUpdateClassicModeDialog.dismiss());

        }
    }

    private void ProcessPlugIn(File plugInFile, final boolean bFwReboot) {
        try {
            if (viewModel.isPlugInFile(plugInFile)) {
                // This is a plug-in file
                String unzipLocation = this.getCacheDir().getAbsolutePath() + File.separator;
                String metaDataFilePath = extractMetaData(unzipLocation, appStateManager.getAppSettings().getSelectedFirmware());
                String scannerModel = getScannerModelNumber(scannerID); // 533
                Uri metaDataFileUri = Uri.parse(metaDataFilePath);
                List<String> metaSupportedModels = viewModel.getSupportedModels(metaDataFilePath);
                if (metaSupportedModels.contains(scannerModel)) {
                    // Matching model found in meta.xml
                    runOnUiThread(() -> binding.appBar.contentUpdateFirmware.layoutUpdateFirmware.setVisibility(View.VISIBLE));
                    final String scannerFirmwareVersion = getScannerFirmwareVersion(scannerID); // 20012
                    final String plugInName = viewModel.getPlugInName(metaDataFilePath);
                    final String plugInRev = viewModel.getPlugInRev(metaDataFilePath);
                    final String plugInDate = viewModel.getPlugInDate(metaDataFilePath);
                    final String matchingPlugInFwName = viewModel.getMatchingFwName(viewModel.getPlugInFwNames(metaDataFilePath), scannerFirmwareVersion);
                    final String pngFilePath = extractPng(unzipLocation, appStateManager.getAppSettings().getSelectedFirmware());
                    final String releaseNotePath = extractReleaseNote(unzipLocation, appStateManager.getAppSettings().getSelectedFirmware());
                    // selectedPlugIn = plugInFile;
                    selectedPlugIn = new File(appStateManager.getAppSettings().getSelectedFirmware().getPath());
                    runOnUiThread(() -> {
                        UpdateImage(pngFilePath);
                        UpdateReleaseNote(releaseNotePath);
                        UpdatePlugInName(plugInName);
                        binding.appBar.contentUpdateFirmware.tblRowSelectFirmware.setVisibility(View.GONE);
                        if (bFwReboot) {
                            TurnOffLEDPattern();
                            isWaitingForFWUpdateToComplete = false;
                            if (matchingPlugInFwName.equals(scannerFirmwareVersion)) { // Update success
                                UpdateScannerFirmwareVersion(scannerFirmwareVersion, true);
                                UpdateToFirmwareVersion(plugInRev, plugInDate, matchingPlugInFwName, true);
                                UpdateButton();
                                appStateManager.getAppSettings().setSelectedFirmware(null);
                                appStateManager.getAppSettings().setFirmwareFile(null);
                            } else { // Update failed
                                UpdateScannerFirmwareVersion(scannerFirmwareVersion, false);
                                UpdateToFirmwareVersion(plugInRev, plugInDate, matchingPlugInFwName, false);
                                UpdateStatus(View.VISIBLE, null);
                            }
                        } else {
                            UpdateScannerFirmwareVersion(scannerFirmwareVersion, false);
                            UpdateToFirmwareVersion(plugInRev, plugInDate, matchingPlugInFwName, false);
                        }
                    });
                } else {
                    // Plug-in model mis match
                    runOnUiThread(() -> {
                        binding.appBar.contentUpdateFirmware.layoutUpdateFirmware.setVisibility(View.GONE);
                        ShowPlugInScannerMismatchDialog();
                    });
                }
            } else {
                // This is a DAT file
                runOnUiThread(() -> binding.appBar.contentUpdateFirmware.layoutUpdateFirmware.setVisibility(View.VISIBLE));
                final String scannerFirmwareVersion = getScannerFirmwareVersion(scannerID); // 20012
                final String plugInName = plugInFile.getName();
                // selectedPlugIn = plugInFile;
                runOnUiThread(() -> {
                    UpdatePlugInName(plugInName);

                    if (bFwReboot) {
                        TurnOffLEDPattern();
                        isWaitingForFWUpdateToComplete = false;
                        UpdateScannerFirmwareVersion(scannerFirmwareVersion, true);
                        UpdateToFirmwareVersion(plugInName, true);
                        UpdateButton();

                    } else {
                        UpdateScannerFirmwareVersion(scannerFirmwareVersion, false);
                        UpdateToFirmwareVersion(plugInName, false);
                    }
                });
            }
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        appStateManager.getAppSettings().setSelectedFirmware(null);
        appStateManager.getAppSettings().setFirmwareFile(null);
    }

    private void UpdateStatus(int visibility, String reason) {
        binding.appBar.contentUpdateFirmware.tblRowFwStatus.setVisibility(visibility);

        if (null == reason) {
            binding.appBar.contentUpdateFirmware.tblRowFwStatusReason.setVisibility(View.GONE);
        } else {
            binding.appBar.contentUpdateFirmware.tblRowFwStatusReason.setVisibility(View.VISIBLE);
            binding.appBar.contentUpdateFirmware.txtFirmwareStatusReason.setText(reason);
        }

    }

    private void UpdateButton() {
        binding.appBar.contentUpdateFirmware.tblRowFwUpdateSuccess.setVisibility(View.VISIBLE);
        binding.appBar.contentUpdateFirmware.tblRowFwUpdate.setVisibility(View.GONE);
        binding.appBar.contentUpdateFirmware.tblRowSelectFirmware.setVisibility(View.GONE);
    }

    private void UpdateToFirmwareVersion(String plugInRev, String plugInDate, String plugInCombinedFwName, boolean afterFWUpdate) {
        binding.appBar.contentUpdateFirmware.txtToFwVersion.setText(
                viewModel.formatToFirmwareVersionLine(plugInRev, plugInDate, plugInCombinedFwName, afterFWUpdate));
    }

    private void UpdateToFirmwareVersion(String datFileName, boolean afterFWUpdate) {
        binding.appBar.contentUpdateFirmware.txtToFwVersion.setText(
                viewModel.formatToFirmwareVersionLine(datFileName, afterFWUpdate));
    }

    private void UpdateScannerFirmwareVersion(String scannerFirmwareVersion, boolean afterFWUdate) {
        binding.appBar.contentUpdateFirmware.txtFromFwVersion.setText(
                viewModel.formatScannerFirmwareVersionLine(scannerFirmwareVersion, afterFWUdate));
    }

    private void UpdatePlugInName(String plugInName) {
        TextView textView = binding.appBar.contentUpdateFirmware.txtFwPluginName;
        textView.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        textView.setSelected(true);
        textView.setSingleLine(true);
        textView.setText(viewModel.resolvePlugInDisplayName(plugInName));
    }

    private void UpdateImage(String pngFilePath) {
        binding.appBar.contentUpdateFirmware.imageScanner.setImageBitmap(BitmapFactory.decodeFile(pngFilePath));
    }

    private void UpdateReleaseNote(String releaseNotePath) {
        BufferedReader reader = null;
        StringBuilder text = new StringBuilder();
        try {
            reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(releaseNotePath)));
            String mLine;
            while ((mLine = reader.readLine()) != null) {
                text.append(mLine);
                text.append('\n');
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    //log the exception
                }
            }
        }
        binding.appBar.contentUpdateFirmware.txtFwReleaseNotes.setText(text);
    }

    private String extractPng(String extractPath, Uri zipPath) {
        InputStream is;
        ZipInputStream zis = null;
        String unzipFile = "";

        try(ParcelFileDescriptor parcelFileDescriptor = getApplicationContext().getContentResolver().openFileDescriptor(zipPath,readWritePermission)){
            String filename;
            FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
            is = new FileInputStream(fileDescriptor);

            zis = new ZipInputStream(new BufferedInputStream(is));
            ZipEntry ze;
            byte[] buffer = new byte[1024];
            int count;

            while ((ze = zis.getNextEntry()) != null) {
                filename = ze.getName();
                if (filename.endsWith(".png") || filename.endsWith(".PNG")) {
                    unzipFile = extractPath + filename;

                    File targetDirectory = new File(extractPath);
                    File file = new File(unzipFile);
                    String canonicalDestinationPath = file.getCanonicalPath();

                    if (!canonicalDestinationPath.startsWith(targetDirectory.getCanonicalPath())) {
                        throw new IOException("Entry is outside of the target directory");
                    }

                    try (FileOutputStream fout = new FileOutputStream(file) ) {

                        // cteni zipu a zapis
                        while ((count = zis.read(buffer)) != -1) {
                            fout.write(buffer, 0, count);
                        }
                    }
                }
                zis.closeEntry();
            }

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        } finally {
            closeSafely(zis);
        }
        return unzipFile;
    }

    private String extractReleaseNote(String extractPath, Uri zipPath) {
        InputStream is;
        ZipInputStream zis = null;
        String unzipFile = "";

        try(ParcelFileDescriptor parcelFileDescriptor = getApplicationContext().getContentResolver().openFileDescriptor(zipPath,readWritePermission)){
            String filename;
            FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
            is = new FileInputStream(fileDescriptor);
            zis = new ZipInputStream(new BufferedInputStream(is));
            ZipEntry ze;
            byte[] buffer = new byte[1024];
            int count;

            while ((ze = zis.getNextEntry()) != null) {
                filename = ze.getName();
                if (filename.endsWith(".txt") || filename.endsWith(".TXT")) {
                    unzipFile = extractPath + filename;

                    File targetDirectory = new File(extractPath);
                    File file = new File(unzipFile);
                    String canonicalDestinationPath = file.getCanonicalPath();

                    if (!canonicalDestinationPath.startsWith(targetDirectory.getCanonicalPath())) {
                        throw new IOException("Entry is outside of the target directory");
                    }

                    try (FileOutputStream fout = new FileOutputStream(file)) {
                        // cteni zipu a zapis
                        while ((count = zis.read(buffer)) != -1) {
                            fout.write(buffer, 0, count);
                        }
                    }
                }
                zis.closeEntry();
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        } finally {
            closeSafely(zis);
        }
        return unzipFile;
    }


    private void ShowPlugInScannerMismatchDialog() {
        if (!isFinishing()) {
            final Dialog dialog = new Dialog(UpdateFirmwareActivity.this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            DialogPluginScannerMismatchBinding mismatchBinding = DialogPluginScannerMismatchBinding.inflate(getLayoutInflater());
            dialog.setContentView(mismatchBinding.getRoot());
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
            mismatchBinding.btnOk.setOnClickListener(v -> dialog.dismiss());
        }
    }

    private void ShowPlugInPathChangeDialog() {
        if (!isFinishing()) {
            final Dialog dialog = new Dialog(UpdateFirmwareActivity.this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            DialogPluginPathChangeBinding pathChangeBinding = DialogPluginPathChangeBinding.inflate(getLayoutInflater());
            dialog.setContentView(pathChangeBinding.getRoot());
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
            pathChangeBinding.btnOk.setOnClickListener(v -> dialog.dismiss());
        }
    }
    private String extractMetaData(String extractPath, Uri zipPath) {
        InputStream is = null;
        ZipInputStream zis = null;
        String unzipFile = "";

        try(ParcelFileDescriptor parcelFileDescriptor = getApplicationContext().getContentResolver().openFileDescriptor(zipPath,readWritePermission)){
            String filename;
            FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
            is = new FileInputStream(fileDescriptor);
            zis = new ZipInputStream(new BufferedInputStream(is));
            ZipEntry ze;
            byte[] buffer = new byte[1024];
            int count;

            while ((ze = zis.getNextEntry()) != null) {
                filename = ze.getName();
                if (filename.equalsIgnoreCase("Metadata.xml")) {
                    unzipFile = extractPath + filename;

                    File targetDirectory = new File(extractPath);
                    File file = new File(unzipFile);
                    String canonicalDestinationPath = file.getCanonicalPath();

                    if (!canonicalDestinationPath.startsWith(targetDirectory.getCanonicalPath())) {
                        throw new IOException("Entry is outside of the target directory");
                    }

                    try (FileOutputStream fout = new FileOutputStream(unzipFile) ) {
                        // cteni zipu a zapis
                        while ((count = zis.read(buffer)) != -1) {
                            fout.write(buffer, 0, count);
                        }
                    }
                }
            }

        } catch (IOException | SecurityException e) {
            e.printStackTrace();
            return "";
        } finally {
            closeSafely(is);
            closeSafely(zis);
        }
        return unzipFile;
    }


    private String copyDatFile(String extractPath, Uri zipPath) {

        String datFilePath ="";
        FileInputStream inStream = null;
        FileOutputStream outStream = null;

        try(ParcelFileDescriptor parcelFileDescriptor = getApplicationContext().getContentResolver().openFileDescriptor(zipPath,readWritePermission)){
            FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
            datFilePath =extractPath+ getFileName(zipPath);
            inStream = new FileInputStream(fileDescriptor);
            outStream = new FileOutputStream(datFilePath);
            FileChannel inChannel = inStream.getChannel();
            FileChannel outChannel = outStream.getChannel();
            inChannel.transferTo(0, inChannel.size(), outChannel);

        } catch (IOException | SecurityException e) {
            e.printStackTrace();
            return "";
        } finally {
            closeSafely(inStream);
            closeSafely(outStream);
        }

        return datFilePath;
    }

    public String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME));
                }
            }catch (NullPointerException e) {
                e.printStackTrace();
            } finally {
                closeSafely(cursor);
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    private String getScannerFirmwareVersion(int scannerID) {
        String in_xml = viewModel.buildFirmwareVersionAttributeRequestXml(scannerID);
        StringBuilder outXML = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, in_xml, outXML, scannerID);
        return viewModel.resolveScannerFirmwareVersion(outXML);
    }

    private String getScannerModelNumber(int scannerID) {
        String in_xml = viewModel.buildModelNumberAttributeRequestXml(scannerID);
        StringBuilder outxML = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, in_xml, outxML, scannerID);
        return viewModel.resolveScannerModelNumber(outxML);
    }

    private void ShowNoPlugInFoundDialog() {
        if (!isFinishing()) {
            final Dialog dialog = new Dialog(UpdateFirmwareActivity.this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            DialogNoPluginBinding noPluginBinding = DialogNoPluginBinding.inflate(getLayoutInflater());
            dialog.setContentView(noPluginBinding.getRoot());
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
            noPluginBinding.btnOk.setOnClickListener(v -> dialog.dismiss());
        }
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
            intent = new Intent(UpdateFirmwareActivity.this, HomeActivity.class);
            startActivity(intent);

        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_find_cabled_scanner) {
            AlertDialog.Builder dlg = new AlertDialog.Builder(this);
            dlg.setTitle("This will disconnect your current scanner");
            //dlg.setIcon(android.R.drawable.ic_dialog_alert);
            dlg.setPositiveButton("Continue", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int arg) {

                    disconnect(scannerID);
                    appStateManager.getScannerState().getBarcodeDataList().clear();
                    appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
                    finish();
                    Intent intent = new Intent(UpdateFirmwareActivity.this, FindCabledScannerActivity.class);
                    startActivity(intent);
                }
            });

            dlg.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int arg) {

                }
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

        binding.drawerLayout.closeDrawer(GravityCompat.START);
        binding.drawerLayout.setSelected(true);
        return true;
    }

    @Override
    public boolean scannerHasAppeared(int scannerID) {
        if (fwUpdatingScanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_SNAPI) {
            AppStateManager.sdkHandler.dcssdkEstablishCommunicationSession(fwUpdatingScanner.getScannerID());
        } else if (fwUpdatingScanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_CDC) {
            AppStateManager.sdkHandler.dcssdkEstablishCommunicationSession(fwUpdatingScanner.getScannerID());
        }
        return true;
    }

    @Override
    public boolean scannerHasDisappeared(int scannerID) {
        return false;
    }

    @Override
    public boolean scannerHasConnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        if (isWaitingForFWUpdateToComplete && dialogFwRebooting != null) {
            dialogFwRebooting.dismiss();
            dialogFwRebooting = null;
        }
        if (isWaitingForFWUpdateToComplete && dialogFwReconnectScanner != null) {
            dialogFwReconnectScanner.dismiss();
            dialogFwReconnectScanner = null;
        }
        return false;
    }

    private void ShowReconnectScanner() {
        if (!isFinishing()) {
            dialogFwReconnectScanner = new Dialog(UpdateFirmwareActivity.this);
            dialogFwReconnectScanner.requestWindowFeature(Window.FEATURE_NO_TITLE);
            DialogFwReconnectScannerBinding reconnectBinding = DialogFwReconnectScannerBinding.inflate(getLayoutInflater());
            dialogFwReconnectScanner.setContentView(reconnectBinding.getRoot());
            reconnectBinding.btnCancel.setOnClickListener(v -> {
                dialogFwReconnectScanner.dismiss();
                dialogFwReconnectScanner = null;
                finish();
            });
            llBarcode = reconnectBinding.scanToConnectBarcode;
            barCodeView = null;

            if (fwUpdatingScanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_SNAPI) {
                barCodeView = AppStateManager.sdkHandler.dcssdkGetUSBSNAPIWithImagingBarcode();
            } else {
                barCodeView = AppStateManager.sdkHandler.dcssdkGetPairingBarcode(BaseActivity.selectedProtocol, BaseActivity.selectedConfig);
                if (barCodeView == null) {
                    barCodeView = AppStateManager.sdkHandler.dcssdkGetPairingBarcode(BaseActivity.selectedProtocol, BaseActivity.selectedConfig, HomeActivity.btAddress);
                }
            }
            //dialogFwReconnectScanner.getWindow().setLayout(getXReconnection(), getYReconnection());
            if (barCodeView != null && llBarcode != null) {
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
                Display display = getWindowManager().getDefaultDisplay();
                Point size = new Point();
                display.getSize(size);
                int width = size.x;
                int height = size.y;
                int x = width * 7 / 10;
                int y = x / 3;
                barCodeView.setSize(x, y);
                llBarcode.addView(barCodeView, layoutParams);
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

    private int getY() {
        final float scale = this.getResources().getDisplayMetrics().density;
        int y = (int) (dialogFWProgessY * scale + 0.5f);
        return y;
    }

    private int getYReconnection() {
        final float scale = this.getResources().getDisplayMetrics().density;
        int y = (int) (dialogFWReconnectionY * scale + 0.5f);
        return y;
    }

    private int getXReconnection() {
        final float scale = this.getResources().getDisplayMetrics().density;
        int x = (int) (dialogFWReconnectionX * scale + 0.5f);
        Point size = new Point();
        this.getWindowManager().getDefaultDisplay().getSize(size);
        int width = size.x;
        return width - x;
    }

    private int getX() {
        final float scale = this.getResources().getDisplayMetrics().density;
        int x = (int) (dialogFWReconnectionX * scale + 0.5f);
        Point size = new Point();
        this.getWindowManager().getDefaultDisplay().getSize(size);
        int width = size.x;
        return width - x;
    }


    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);
        if (isWaitingForFWUpdateToComplete) {
            getIntent().putExtra(Constants.FW_REBOOT, false);
            setWaitingForFWReboot(true);
            pnpHandler.sendMessageDelayed(pnpHandler.obtainMessage(1), 180000);
        } else {
            appStateManager.getScannerState().getBarcodeDataList().clear();
            finish();
        }

        if (dialogFwProgress != null) {
            dialogFwProgress.dismiss();
            dialogFwProgress = null;
        }
        return true;
    }

    private void showRebooting() {
        disconnect(scannerID);
        appStateManager.getScannerState().getBarcodeDataList().clear();
        appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Log.i("ScannerControl", "Show Rebooting dialog");
                if (!isFinishing()) {
                    dialogFwRebooting = new Dialog(UpdateFirmwareActivity.this);
                    dialogFwRebooting.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    DialogFwRebootingBinding rebootingBinding = DialogFwRebootingBinding.inflate(getLayoutInflater());
                    dialogFwRebooting.setContentView(rebootingBinding.getRoot());
                    rebootingBinding.btnCancel.setOnClickListener(v -> {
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
                    Log.i("ScannerControl", "Showing dot progress dialog");
                    dialogFwRebooting.show();
                } else {
                    finish();
                }
            }
        });
    }


    public void updateFirmware(View view) {
        appStateManager.getScannerState().setFirmwareUpdateInProgress(true);
        UpdateStatus(View.GONE, null);
        TurnOnLEDPattern();
        String in_xml = viewModel.buildFirmwareUpdateRequestXml(String.valueOf(documentUri));
        cmdExecTask = runSdkCommandAsync(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_UPDATE_FIRMWARE, in_xml, null);
    }

    private void TurnOnLEDPattern() {
        String inXML = viewModel.buildTurnOnLedPatternRequestXml();
        StringBuilder outXML = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, inXML, outXML, scannerID);
    }

    private void TurnOffLEDPattern() {
        String inXML = viewModel.buildTurnOffLedPatternRequestXml();
        StringBuilder outXML = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, inXML, outXML, scannerID);
    }

    @Override
    public void scannerBarcodeEvent(byte[] barcodeData, int barcodeType, int scannerID) {

    }

    @Override
    public void scannerImageEvent(byte[] imageData) {

    }

    @Override
    public void scannerVideoEvent(byte[] videoData) {
    }

    @Override
    public void scannerConfigurationUpdateEvent(ConfigurationUpdateEvent configurationUpdateEvent) {
        //Overridden abstract method not used here
    }

    @Override
    public void scannerFirmwareUpdateEvent(FirmwareUpdateEvent firmwareUpdateEvent) {
        Log.i("ScannerControl", "scannerFirmwareUpdateEvent type = " + firmwareUpdateEvent.getEventType());
        if (firmwareUpdateEvent.getEventType() == DCSSDKDefs.DCSSDK_FU_EVENT_TYPE.SCANNER_UF_SESS_START) {
            dialogFwProgress = new Dialog(UpdateFirmwareActivity.this);
            dialogFwProgress.requestWindowFeature(Window.FEATURE_NO_TITLE);
            DialogFwProgressBinding progressBinding = DialogFwProgressBinding.inflate(getLayoutInflater());
            dialogFwProgress.setContentView(progressBinding.getRoot());
            final int scannerIDFWSessionStarted = firmwareUpdateEvent.getScannerInfo().getScannerID();
            progressBinding.btnCancel.setOnClickListener(v -> {

                //Setting message manually and performing action on button click
                alertDialogForValidateFirmwareUpdate.setMessage(R.string.msg_firmware_update_validation)
                        .setCancelable(false)
                        .setPositiveButton(R.string.alert_action_title_yes, (dialog, id) -> {
                            //  Action for 'Yes' Button
                            String in_xml = viewModel.buildAbortFirmwareUpdateRequestXml(scannerIDFWSessionStarted);
                            cmdExecTask = runSdkCommandAsync(scannerIDFWSessionStarted, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_ABORT_UPDATE_FIRMWARE, in_xml, null);

                        })
                        .setNegativeButton(R.string.alert_action_title_no, (dialog, id) -> {
                            //  Action for 'No' Button
                            dialog.cancel();

                        });
                //Creating dialog box
                AlertDialog alert = alertDialogForValidateFirmwareUpdate.create();
                //Setting the title manually
                alert.setTitle(R.string.title_firmware_update_validation);
                alert.show();

            });

            progressBar = progressBinding.progressBar;
            progressBar.setMax(firmwareUpdateEvent.getMaxRecords());
            fwMax = firmwareUpdateEvent.getMaxRecords();

            Window window = dialogFwProgress.getWindow();
            if (window != null) {
                window.setLayout(getX(), getY());
            }
            dialogFwProgress.setCancelable(false);
            dialogFwProgress.setCanceledOnTouchOutside(false);
            if (!isFinishing()) {
                Log.i("ScannerControl", "Show Progress dialog");
                dialogFwProgress.show();
                txtPercentage = progressBinding.txtPercentage;
                txtPercentage.setText("0%");
            }

        }
        if (firmwareUpdateEvent.getEventType() == DCSSDKDefs.DCSSDK_FU_EVENT_TYPE.SCANNER_UF_DL_PROGRESS) {
            if (progressBar != null) {
                progressBar.setProgress(firmwareUpdateEvent.getCurrentRecord());
                double percentage = (firmwareUpdateEvent.getCurrentRecord() * 100.0 / fwMax);
                int iPercentage = (int) percentage;
                if (txtPercentage != null) {
                    txtPercentage.setText(String.format("%s%%", Integer.toString(iPercentage)));
                }
            }
            if (dialogFwProgress != null && !dialogFwProgress.isShowing() && !isFinishing()) {
                Log.i("ScannerControl", "Show Progress dialog");
                dialogFwProgress.show();
            }
        }

        if (firmwareUpdateEvent.getEventType() == DCSSDKDefs.DCSSDK_FU_EVENT_TYPE.SCANNER_UF_SESS_END) {
            if (dialogFwProgress != null) {
                if (txtPercentage != null) {
                    txtPercentage.setText("100%");
                }
                dialogFwProgress.dismiss();
                dialogFwProgress = null;
                String in_xml = viewModel.buildStartNewFirmwareRequestXml(firmwareUpdateEvent.getScannerInfo().getScannerID());
                StringBuilder outXML = new StringBuilder();
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    e.printStackTrace();
                }
                executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_START_NEW_FIRMWARE, in_xml, outXML, firmwareUpdateEvent.getScannerInfo().getScannerID());
                isWaitingForFWUpdateToComplete = true;
                viewModel.setWaitingForFwUpdateToComplete(true);
                getIntent().putExtra(Constants.FW_REBOOT, true);
                showRebooting();
            }
        }

        if (firmwareUpdateEvent.getEventType() == DCSSDKDefs.DCSSDK_FU_EVENT_TYPE.SCANNER_UF_STATUS) {
            TurnOffLEDPattern();
            isWaitingForFWUpdateToComplete = false;
            viewModel.setWaitingForFwUpdateToComplete(false);
            if (!isFinishing() && dialogFwProgress != null) {
                dialogFwProgress.dismiss();
                dialogFwProgress = null;
            }
            if (firmwareUpdateEvent.getStatus() != DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_FIRMWARE_UPDATE_ABORTED) {
                if (firmwareUpdateEvent.getStatus() == DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_FAILURE) {
                    runOnUiThread(() -> UpdateStatus(View.VISIBLE, null));
                } else {
                    final String failureReason  = getFlashResponseErrorDescription(firmwareUpdateEvent.getStatus());
                    runOnUiThread(() -> UpdateStatus(View.VISIBLE, failureReason));
                }

            }
        }
    }

    /**
     * Retrieves the flash response error description for the given status code
     *
     * @param statusCode status code for the flash response error
     * @return Corresponding flash response error description
     */
    private String getFlashResponseErrorDescription(DCSSDKDefs.DCSSDK_RESULT statusCode) {
        String errorDescription = "";
        switch (statusCode) {
            case DCSSDK_RESULT_FIRMWARE_UPDATE_FAILED_LOW_BATTERY_LEVEL:
                errorDescription = this.getResources().getString(R.string.update_failed_low_battery_level);
                break;
            case DCSSDK_RESULT_FIRMWARE_UPDATE_FAILED_COMMANDS_ARE_OUT_OF_SYNC:
                errorDescription = this.getResources().getString(R.string.update_failed_commands_are_out_of_sync);
                break;
            case DCSSDK_RESULT_FIRMWARE_UPDATE_FAILED_HAS_OVERLAPPING_ADDRESS:
                errorDescription = this.getResources().getString(R.string.update_failed_has_overlapping_address);
                break;
            case DCSSDK_RESULT_FIRMWARE_UPDATE_FAILED_LOAD_COUNT_ERROR:
                errorDescription = this.getResources().getString(R.string.update_failed_load_count_error);
                break;
        }
        return errorDescription;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

        if (dialogFwProgress != null) {
            Window window = dialogFwProgress.getWindow();
            if (window != null) {
                window.setLayout(getX(), getY());
            }
        }
        if (dialogFwRebooting != null) {
            Window window = dialogFwRebooting.getWindow();
            if (window != null) {
                window.setLayout(getX(), getY());
            }
        }
        if (dialogFwReconnectScanner != null) {
            if (barCodeView != null && llBarcode != null) {
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
                Display display = getWindowManager().getDefaultDisplay();
                Point size = new Point();
                display.getSize(size);
                int width = size.x;
                int height = size.y;
                int x = width * 7 / 10;
                int y = x / 3;
                barCodeView.setSize(x, y);
                llBarcode.removeAllViews();
                llBarcode.addView(barCodeView, layoutParams);
            }
            Window window = dialogFwReconnectScanner.getWindow();
            if (window != null) {
                window.setLayout(LinearLayout.LayoutParams.MATCH_PARENT, getY());
            }
        }

    }

    /**
     * select firmware file
     * @param view user interface
     */
    public void selectFirmware(View view) {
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
     * Get the scanner firmware version
     */
    private void getScannerFirmwareVersion() {
        int scannerID = viewModel.getScannerId();

        if (scannerID != INVALID_SCANNER_ID) {
            String in_xml = viewModel.buildFirmwareVersionRequestXml();
            runFirmwareVersionFetchAsync(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, in_xml);
        } else {
            Toast.makeText(this, Constants.INVALID_SCANNER_ID_MSG, Toast.LENGTH_SHORT).show();
        }
    }

    private Future<?> runSdkCommandAsync(final int scannerId,
                                         final DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode,
                                         final String inXml,
                                         final StringBuilder outXML) {
        final CustomProgressDialog progressDialog = new CustomProgressDialog(UpdateFirmwareActivity.this, "Please wait...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        return backgroundExecutor.submit(() -> {
            final boolean result = executeCommand(opcode, inXml, outXML, scannerId);
            mainThreadHandler.post(() -> {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                if (!result) {
                    Toast.makeText(UpdateFirmwareActivity.this, "Cannot perform the action", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void runUiUpdaterAsync(final boolean bFwReboot) {
        Log.d("Firmware", "onResume() reboot true 3");
        Log.d("Firmware", "onResume() reboot true 4");
        final CustomProgressDialog progressDialog = new CustomProgressDialog(UpdateFirmwareActivity.this, "Please wait...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        backgroundExecutor.submit(() -> {
            Log.d("Firmware", "onResume() reboot true 5");
            final boolean result = ShowFirmwareInfo(bFwReboot);
            mainThreadHandler.post(() -> {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
                if (!result) {
                    Toast.makeText(UpdateFirmwareActivity.this, "Cannot perform the action", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void runFirmwareVersionFetchAsync(final int scannerId,
                                              final DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode,
                                              final String inXml) {
        final CustomProgressDialog progressDialog = new CustomProgressDialog(UpdateFirmwareActivity.this, "Execute Command...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        backgroundExecutor.submit(() -> {
            StringBuilder sb = new StringBuilder();
            boolean result = executeCommand(opcode, inXml, sb, scannerId);
            if (opcode == DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET && result) {
                viewModel.parseAndStoreScannerInfo(sb);
                currentScannerFirmwareVersion = viewModel.getCurrentScannerFirmwareVersion();
                currentScannerModelNumber = viewModel.getCurrentScannerModelNumber();
            }
            mainThreadHandler.post(() -> {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            });
        });
    }


    private boolean closeSafely (Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
                return true;
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        } else {
            return false;
        }
    }
}
