package com.zebra.scannercontrol.app.ui.activities;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_HIGH_LOW_LOW_BEEP;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LED_OTHER_ON;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.text.HtmlCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.location.Priority;
import com.google.android.material.navigation.NavigationView;
import com.zebra.scannercontrol.BarCodeView;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.IDcsScannerEventsOnReLaunch;
import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.SDKHandler;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityHomeBinding;
import com.zebra.scannercontrol.app.databinding.DialogBluetoothDeniedBinding;
import com.zebra.scannercontrol.app.databinding.DialogGetBtAddressBinding;
import com.zebra.scannercontrol.app.databinding.DialogLaunchInstructionsBinding;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.HomeUiState;
import com.zebra.scannercontrol.app.viewmodels.HomeViewModel;

import java.util.ArrayList;
import java.util.Arrays;

public class HomeActivity extends BaseActivity
        implements IDcsScannerEventsOnReLaunch, NavigationView.OnNavigationItemSelectedListener, ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {

    private static final int MAX_ALPHANUMERIC_CHARACTERS = 12;
    private static final int MAX_BLUETOOTH_ADDRESS_CHARACTERS = 17;
    private static final int PROGRESS_DIALOG_TIMEOUT_MS = 31 * 1000;
    protected static final int REQUEST_CHECK_SETTINGS = 0x1;

    static boolean firstRun = true;
    static boolean isSystemBTShown = false;

    private static final String DEFAULT_EMPTY_STRING = "";
    private static final String COLON_CHARACTER = ":";
    private static final String ACTION_LISTENING_STARTED = "com.zebra.scannercontrol.LISTENING_STARTED";
    private static final String DIALOG_PERMISSION_REQUIRED_TITLE = "Permission required";
    private static final String DIALOG_PERMISSION_REQUIRED_MESSAGE = "Some permissions are need to be allowed to use this app without any problems.";
    private static final String DIALOG_PERMISSION_REQUIRED_ACTION = "Settings";
    private static final String DIALOG_DISCONNECT_TITLE = "This will disconnect your current scanner";
    private static final String DIALOG_DISCONNECT_CANCEL = "Cancel";
    private static final String BLUETOOTH_PERMISSION_SCAN = "android.permission.BLUETOOTH_SCAN";
    private static final String BLUETOOTH_PERMISSION_CONNECT = "android.permission.BLUETOOTH_CONNECT";
    private static final String BLUETOOTH_PERMISSION_ADVERTISE = "android.permission.BLUETOOTH_ADVERTISE";
    private static final String BLUETOOTH_PERMISSION_POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";
    static String btAddress;
    static String userEnteredBluetoothAddress;

    private static final String[] BLE_PERMISSIONS = new String[]{
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
    };

    private static final String[] ANDROID_13_BLE_PERMISSIONS = new String[]{
            BLUETOOTH_PERMISSION_SCAN,
            BLUETOOTH_PERMISSION_CONNECT,
            BLUETOOTH_PERMISSION_ADVERTISE,
            BLUETOOTH_PERMISSION_POST_NOTIFICATIONS
    };

    private static final String[] ANDROID_12_BLE_PERMISSIONS = new String[]{
            BLUETOOTH_PERMISSION_SCAN,
            BLUETOOTH_PERMISSION_CONNECT,
            BLUETOOTH_PERMISSION_ADVERTISE
    };

    TextView txtScannerConfiguration;
    TextView txtInstruction;
    TextView txtBarcodeType;

    Menu menu;
    MenuItem pairNewScannerMenu;
    Dialog dialog;
    Dialog dialogBTAddress;
    Dialog dialogDenied;
    AlertDialog alertDialog;
    AlertDialog progressDialog;

    private FrameLayout llBarcode;
    private NavigationView navigationView;
    ArrayList<String> permissionsList;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable dismissProgressRunnable = this::dismissProgressDialogInternal;
    BluetoothAdapter mBluetoothAdapterLaunch;
    private final ActivityResultLauncher<String[]> permissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> handlePermissionResult(getRequiredPermissions()));
    private final ActivityResultLauncher<Intent> enableBluetoothLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            isSystemBTShown = false;
                            txtBarcodeType.setVisibility(VISIBLE);
                            txtInstruction.setText(R.string.instruction);
                            generatePairingBarcode();
                            initialize();
                        } else {
                            initDeniedDialog();
                        }
                    }
            );
    private HomeViewModel viewModel;
    private ActivityHomeBinding binding;
    private SharedPreferences appPrefs;
    private final AppStateManager appStateManager = AppStateManager.getInstance();
    /**
     * Initializes the home screen, navigation drawer, and permission flow.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        UIEnhancer.configureOrientation(this);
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
                    isSystemBTShown = false;
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                }
            }
        });

        txtScannerConfiguration = binding.appBar.contentHome.scanToConnectScannerConfig;
        txtBarcodeType = binding.appBar.contentHome.scanToConnectBarcodeType;
        txtInstruction = binding.appBar.contentHome.instruction;
        navigationView = binding.navView;
        UIEnhancer.enableEdgeForNavigationDrawer(navigationView, this);
        navigationView.setNavigationItemSelectedListener(this);
        menu = navigationView.getMenu();
        pairNewScannerMenu = menu.findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);
        appPrefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);

        mBluetoothAdapterLaunch =  ((BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE)).getAdapter();
        permissionsList = new ArrayList<>(Arrays.asList(getRequiredPermissions()));
        askForPermissions(permissionsList);

        AppStateManager.sdkHandler.setiDcsScannerEventsOnReLaunch(this);
        SDKHandler.setBoolExceptionThrowEnable(appPrefs.getBoolean(Constants.PREF_THROW_OR_LOG_EXCEPTIONS, false));
        AppStateManager.sdkHandler.setBoolRemovePopupPairRequest(appPrefs.getBoolean(Constants.PREF_REMOVE_POPUP_PAIR_REQUEST,false));
    }

    /**
     * Requests all missing runtime permissions needed by the home screen.
     */
    private void askForPermissions(ArrayList<String> permissionsList) {
        String[] newPermissionStr = permissionsList.toArray(new String[0]);
        if (newPermissionStr.length > 0) {
            permissionsLauncher.launch(newPermissionStr);
        } else {
            showPermissionDialog();
        }


    }

    /**
     * Returns the runtime permissions required for the current Android version.
     */
    private String[] getRequiredPermissions() {
        return viewModel.getRequiredPermissionsForSdk(
                Build.VERSION.SDK_INT,
                BLE_PERMISSIONS,
                ANDROID_12_BLE_PERMISSIONS,
                ANDROID_13_BLE_PERMISSIONS);
    }

    /**
     * Processes the permission request result and continues app initialization.
     */
    private void handlePermissionResult(@NonNull String[] requiredPermissions) {
        permissionsList = new ArrayList<>();
        int deniedPermissionsCount = 0;

        for (String permission : requiredPermissions) {
            if (shouldShowPermissionRationale(permission)) {
                permissionsList.add(permission);
            } else if (!hasPermission(HomeActivity.this, permission)) {
                deniedPermissionsCount++;
            }
        }

        if (!permissionsList.isEmpty()) {
            //Some permissions are denied and can be asked again.
            askForPermissions(permissionsList);
        } else if (deniedPermissionsCount > 0) {
            //Show alert dialog
            showPermissionDialog();
        } else {
            //All permissions granted
            initialize();
        }
    }

    private boolean shouldShowPermissionRationale(String permission) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && shouldShowRequestPermissionRationale(permission);
    }


    /**
     * Shows a settings prompt when required permissions have been denied.
     */
    private void showPermissionDialog() {
        if (alertDialog == null) {
            alertDialog = new AlertDialog.Builder(this)
                    .setTitle(DIALOG_PERMISSION_REQUIRED_TITLE)
                    .setCancelable(false)
                    .setMessage(DIALOG_PERMISSION_REQUIRED_MESSAGE)
                    .setPositiveButton(DIALOG_PERMISSION_REQUIRED_ACTION, (dialog, which) -> {
                        openAppSettings();
                        dialog.dismiss();
                    })
                    .create();
        }

        if (!alertDialog.isShowing()) {
            alertDialog.show();
        }
    }

    /**
     * Opens the app details page in system settings.
     */
    public void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }

    /**
     * Returns whether a specific permission is currently granted.
     */
    private boolean hasPermission(Context context, String permissionStr) {
        return ContextCompat.checkSelfPermission(context, permissionStr) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Requests device location settings required for scanner discovery.
     */
    private void requestDeviceLocationSettings() {
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, 2000L)
                .setMinUpdateIntervalMillis(500L)
                .build();
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);
        builder.setAlwaysShow(true);
        LocationServices.getSettingsClient(this)
                .checkLocationSettings(builder.build())
                .addOnSuccessListener(unused -> {
                    // Settings already satisfied.
                })
                .addOnFailureListener(exception -> {
                    if (exception instanceof ResolvableApiException) {
                        try {
                            ((ResolvableApiException) exception)
                                    .startResolutionForResult(HomeActivity.this, REQUEST_CHECK_SETTINGS);
                        } catch (IntentSender.SendIntentException sendIntentException) {
                            Log.e(TAG, sendIntentException.toString());
                        }
                    } else if (exception instanceof ApiException) {
                        int statusCode = ((ApiException) exception).getStatusCode();
                        if (statusCode != LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE
                                && statusCode != LocationSettingsStatusCodes.SUCCESS) {
                            Log.w(TAG, "Unexpected location settings status code: " + statusCode);
                        }
                    }
                });
    }

    /**
     * Prompts the user to enable Bluetooth when required.
     */
    private void checkBluetoothStatus(){
        if(mBluetoothAdapterLaunch!=null && !mBluetoothAdapterLaunch.isEnabled() && !isSystemBTShown) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            enableBluetoothLauncher.launch(enableBtIntent);
            isSystemBTShown = true;
        }
    }

    /**
     * Initializes SDK state and prepares the barcode container.
     */
    @SuppressLint("MissingPermission")
    private void initialize() {
        initializeDcsSdk();
        llBarcode = binding.appBar.contentHome.scanToConnectBarcode;
        addDevConnectionsDelegate(this);
        setTitle("Pair New Scanner");
        broadcastSCAisListening();
    }

    /**
     * Broadcasts that the app is listening for scanner control actions.
     */
    private void broadcastSCAisListening() {
        Intent intent = new Intent(ACTION_LISTENING_STARTED);
        sendBroadcast(intent);
    }

    /**
     * Sizes and adds the generated barcode to the UI.
     */
    private void updateBarcodeView(LinearLayout.LayoutParams layoutParams, BarCodeView barCodeView) {
        llBarcode.removeAllViews();
        applyBarcodeSize(barCodeView);
        llBarcode.addView(barCodeView, layoutParams);
    }

    /**
     * Applies a device-appropriate size to the barcode view.
     */
    private void applyBarcodeSize(BarCodeView barCodeView) {
        Display display = getWindowManager().getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        int width = size.x;

        int orientation = this.getResources().getConfiguration().orientation;
        HomeViewModel.BarcodeSize barcodeSize =
                viewModel.calculateBarcodeSize(width, orientation, getDeviceScreenSize());
        barCodeView.setSize(barcodeSize.getWidth(), barcodeSize.getHeight());
    }

    /**
     * Calculates the approximate physical screen size in inches.
     */
    private double getDeviceScreenSize() {
        double screenInches = 0;
        WindowManager windowManager = getWindowManager();
        Display display = windowManager.getDefaultDisplay();

        int mWidthPixels;
        int mHeightPixels;

        try {
            Point realSize = new Point();
            Display.class.getMethod("getRealSize", Point.class).invoke(display, realSize);
            mWidthPixels = realSize.x;
            mHeightPixels = realSize.y;
            DisplayMetrics dm = new DisplayMetrics();
            getWindowManager().getDefaultDisplay().getMetrics(dm);
            double x = Math.pow(mWidthPixels / dm.xdpi, 2);
            double y = Math.pow(mHeightPixels / dm.ydpi, 2);
            screenInches = Math.sqrt(x + y);
        } catch (Exception e) {
            Log.w(TAG, "Unable to determine device screen size", e);
        }
        return screenInches;
    }

    /**
     * Enables scanner detection and configures supported operational modes.
     */
    private void initializeDcsSdk() {
        AppStateManager.sdkHandler.dcssdkEnableAvailableScannersDetection(true);
        if(mBluetoothAdapterLaunch.isEnabled()){
            AppStateManager.sdkHandler.dcssdkSetOperationalMode(DCSSDKDefs.DCSSDK_MODE.DCSSDK_OPMODE_BT_NORMAL);
            AppStateManager.sdkHandler.dcssdkSetOperationalMode(DCSSDKDefs.DCSSDK_MODE.DCSSDK_OPMODE_BT_LE);
        }
        AppStateManager.sdkHandler.dcssdkSetOperationalMode(DCSSDKDefs.DCSSDK_MODE.DCSSDK_OPMODE_SNAPI);
        AppStateManager.sdkHandler.dcssdkSetOperationalMode(DCSSDKDefs.DCSSDK_MODE.DCSSDK_OPMODE_USB_CDC);
    }

    private boolean closeDrawerIfOpen() {
        DrawerLayout drawer = binding.drawerLayout;
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
            return true;
        }
        return false;
    }

    /**
     * Handles action bar item selections for the home screen.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Handles navigation drawer actions from the home screen.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();
        Intent intent;
        if (id == R.id.nav_pair_device) {
            if (appStateManager.getAnyScannerConnectedStatus()) {
                AlertDialog.Builder dlg = new AlertDialog.Builder(this);
                dlg.setTitle(DIALOG_DISCONNECT_TITLE);
                dlg.setPositiveButton("Continue", (dialog, arg) -> {

                    disconnect(appStateManager.getScannerState().getCurrentConnectedScannerID());
                    appStateManager.getScannerState().getBarcodeDataList().clear();
                    appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
                    finish();
                    Intent intent_home = new Intent(HomeActivity.this, HomeActivity.class);
                    startActivity(intent_home);
                });

                dlg.setNegativeButton(DIALOG_DISCONNECT_CANCEL, (dialog, arg) -> { });
                dlg.show();

            }
        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_find_cabled_scanner) {
            intent = new Intent(this, FindCabledScannerActivity.class);
            startActivity(intent);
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

        closeDrawerIfOpen();

        return true;
    }

    /**
     * Unregisters connection delegates while the home screen is paused.
     */
    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
    }

    /**
     * Checks location and Bluetooth requirements when the screen starts.
     */
    @Override
    protected void onStart() {
        super.onStart();
        requestDeviceLocationSettings();
        checkBluetoothStatus();
    }

    /**
     * Refreshes the pairing UI and scanner connection handling on resume.
     */
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: HOME--------------------------------------------");
        addDevConnectionsDelegate(this);
        clearNavigationSelection();
        String sourceString = "";
        txtBarcodeType.setText(HtmlCompat.fromHtml(sourceString, HtmlCompat.FROM_HTML_MODE_LEGACY));
        txtScannerConfiguration.setText("");
        boolean dntShowMessage = appPrefs.getBoolean(Constants.PREF_DONT_SHOW_INSTRUCTIONS, false);
        int barcode = appPrefs.getInt(Constants.PREF_PAIRING_BARCODE_TYPE, 0);
        boolean setDefaults = appPrefs.getBoolean(Constants.PREF_PAIRING_BARCODE_CONFIG, true);
        int protocolInt = appPrefs.getInt(Constants.PREF_COMMUNICATION_PROTOCOL_TYPE, 0);
        llBarcode = binding.appBar.contentHome.scanToConnectBarcode;
        HomeUiState homeUiState = viewModel.createHomeUiState(
                barcode,
                setDefaults,
                protocolInt,
                mBluetoothAdapterLaunch.isEnabled(),
                viewModel.shouldShowLaunchInstructionsDialog(firstRun, dntShowMessage, dialogBTAddress != null));
        sourceString = homeUiState.getBarcodeTypeText();
        txtBarcodeType.setText(Html.fromHtml(homeUiState.getBarcodeTypeText()));
        txtScannerConfiguration.setText(Html.fromHtml(homeUiState.getScannerConfigurationText()));
        selectedProtocol = homeUiState.getSelectedProtocol();
        setCommunicationProtocol(selectedProtocol);
        selectedConfig = homeUiState.getSelectedConfig();
        generatePairingBarcode();
        if (homeUiState.shouldShowLaunchInstructionsDialog()) {
            dialog = new Dialog(HomeActivity.this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            DialogLaunchInstructionsBinding launchInstructionsBinding =
                    DialogLaunchInstructionsBinding.inflate(getLayoutInflater());
            dialog.setContentView(launchInstructionsBinding.getRoot());

            CheckBox chkDontShow = launchInstructionsBinding.chkDontShow;
            chkDontShow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @SuppressLint("ApplySharedPref")
                @Override
                public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) {
                        appPrefs.edit().putBoolean(Constants.PREF_DONT_SHOW_INSTRUCTIONS, true).commit(); // Commit is required here. So suppressing warning.
                    }
                }
            });
            TextView continueButton = launchInstructionsBinding.btnContinue;
            continueButton.setOnClickListener(v -> {
                dialog.dismiss();
                dialog = null;
            });

            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null)
                window.setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            firstRun = false;
        }


        txtBarcodeType.setText(HtmlCompat.fromHtml(sourceString, HtmlCompat.FROM_HTML_MODE_LEGACY));

        if(appStateManager.getScannerState().getScannerConnectedAfterSMS() && appStateManager.getScannerState().getCurrentConnectedScannerID() != -1) {
            scannerHasConnected(appStateManager.getScannerState().getCurrentConnectedScannerID());
        }

        if(homeUiState.shouldShowSnapiInstructions()){
            showSnapiInstructions();
        }else{
            txtBarcodeType.setVisibility(VISIBLE);
        }

    }

    private void clearNavigationSelection() {
        navigationView.getMenu().findItem(R.id.nav_about).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_pair_device).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_devices).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_connection_help).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_settings).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_find_cabled_scanner).setChecked(false);
    }

    private void showSnapiInstructions() {
        txtBarcodeType.setVisibility(GONE);
        String joinedString = String.join("\n\n",
                getString(R.string.instruction_snapi),
                getString(R.string.instruction_snapi_unplug),
                getString(R.string.instruction_bt_reconnect));
        txtInstruction.setText(joinedString);
        txtScannerConfiguration.setText(R.string.com_protocol_snapi);
    }

    private void generatePairingBarcode() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
        BarCodeView barCodeView = AppStateManager.sdkHandler.dcssdkGetPairingBarcode(selectedProtocol, selectedConfig);
        if (barCodeView != null) {
            updateBarcodeView(layoutParams, barCodeView);
        } else {
            // SDK was not able to determine Bluetooth MAC. So call the dcssdkGetPairingBarcode with BT Address.

            btAddress = getDeviceBTAddress();
            if (btAddress.isEmpty()) {
                llBarcode.removeAllViews();
            } else {
                AppStateManager.sdkHandler.dcssdkSetBTAddress(btAddress);
                barCodeView = AppStateManager.sdkHandler.dcssdkGetPairingBarcode(selectedProtocol, selectedConfig, btAddress);
                if (barCodeView != null) {
                    updateBarcodeView(layoutParams, barCodeView);
                }
            }
        }
    }

    private String getDeviceBTAddress() {
        String bluetoothMAC = appPrefs.getString(Constants.PREF_BT_ADDRESS, "");
        if (bluetoothMAC.isEmpty()) {
            if (dialogBTAddress == null) {
                dialogBTAddress = new Dialog(HomeActivity.this);
                dialogBTAddress.requestWindowFeature(Window.FEATURE_NO_TITLE);
                DialogGetBtAddressBinding btAddressBinding = DialogGetBtAddressBinding.inflate(getLayoutInflater());
                dialogBTAddress.setContentView(btAddressBinding.getRoot());

                final TextView cancelContinueButton = btAddressBinding.cancelContinue;
                final TextView abtPhoneButton = btAddressBinding.abtPhone;
                final TextView skipButton = btAddressBinding.skip;
                abtPhoneButton.setOnClickListener(v -> {
                    Intent statusSettings = new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS);
                    startActivity(statusSettings);
                });
                cancelContinueButton.setOnClickListener(new View.OnClickListener() {
                    @SuppressLint("ApplySharedPref")
                    @Override
                    public void onClick(View view) {
                        if (cancelContinueButton.getText().equals(getResources().getString(R.string.cancel))) {
                            if (dialogBTAddress != null) {
                                dialogBTAddress.dismiss();
                                Intent intent = new Intent(HomeActivity.this, SettingsActivity.class);
                                startActivity(intent);
                            }

                        } else {
                            AppStateManager.sdkHandler.dcssdkSetSTCEnabledState(true);
                            appPrefs.edit().putString(Constants.PREF_BT_ADDRESS, userEnteredBluetoothAddress).commit();// Commit is required here. So suppressing warning.
                            if (dialogBTAddress != null) {
                                dialogBTAddress.dismiss();
                                dialogBTAddress = null;
                            }
                            startHomeActivityAgain();
                        }
                    }
                });

                skipButton.setOnClickListener(view -> {
                    AppStateManager.sdkHandler.dcssdkSetSTCEnabledState(false);
                    Intent intent = new Intent(HomeActivity.this, ScannersActivity.class);
                    startActivity(intent);
                });

                final EditText editTextBluetoothAddress = btAddressBinding.textBtAddress;
                editTextBluetoothAddress.addTextChangedListener(new TextWatcher() {
                    String previousMac = null;

                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        String enteredMacAddress = editTextBluetoothAddress.getText().toString().toUpperCase();
                        String cleanMacAddress = clearNonMacCharacters(enteredMacAddress);
                        String formattedMacAddress = formatMacAddress(cleanMacAddress);

                        int selectionStart = editTextBluetoothAddress.getSelectionStart();
                        formattedMacAddress = handleColonDeletion(enteredMacAddress, formattedMacAddress, selectionStart);
                        int lengthDiff = formattedMacAddress.length() - enteredMacAddress.length();

                        setMacEdit(cleanMacAddress, formattedMacAddress, selectionStart, lengthDiff);

                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        userEnteredBluetoothAddress = s.toString();
                        if (userEnteredBluetoothAddress.length() > MAX_BLUETOOTH_ADDRESS_CHARACTERS)
                            return;

                        if (isValidBTAddress(userEnteredBluetoothAddress)) {

                            Drawable dr = ResourcesCompat.getDrawable(getResources(), R.drawable.tick, getTheme());
                            if (dr != null) {
                                dr.setBounds(0, 0, dr.getIntrinsicWidth(), dr.getIntrinsicHeight());
                            }
                            editTextBluetoothAddress.setCompoundDrawables(null, null, dr, null);
                            cancelContinueButton.setText(getResources().getString(R.string.continue_txt));

                        } else {
                            editTextBluetoothAddress.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
                            cancelContinueButton.setText(getResources().getString(R.string.cancel));

                        }
                    }

                    /**
                     * Strips all characters from a string except A-F and 0-9
                     * (Keep Bluetooth address allowed characters only).
                     *
                     * @param inputMacString User input string.
                     * @return String containing bluetooth MAC-allowed characters.
                     */
                    private String clearNonMacCharacters(String inputMacString) {
                        return inputMacString.replaceAll("[^A-Fa-f0-9]", DEFAULT_EMPTY_STRING);
                    }

                    /**
                     * Adds a colon character to an unformatted bluetooth MAC address after
                     * every second character (strips full MAC trailing colon)
                     *
                     * @param cleanMacAddress Unformatted MAC address.
                     * @return Properly formatted MAC address.
                     */
                    private String formatMacAddress(String cleanMacAddress) {
                        int groupedCharacters = 0;
                        StringBuilder formattedMacAddress = new StringBuilder();

                        for (int i = 0; i < cleanMacAddress.length(); ++i) {
                            formattedMacAddress.append(cleanMacAddress.charAt(i));
                            ++groupedCharacters;

                            if (groupedCharacters == 2) {
                                formattedMacAddress.append(COLON_CHARACTER);
                                groupedCharacters = 0;
                            }
                        }

                        String formattedMacAddressString = formattedMacAddress.toString();

                        // Removes trailing colon for complete MAC address
                        if (cleanMacAddress.length() == MAX_ALPHANUMERIC_CHARACTERS)
                            formattedMacAddressString = formattedMacAddressString.substring(0, formattedMacAddressString.length() - 1);

                        return formattedMacAddressString;
                    }

                    /**
                     * Upon users colon deletion, deletes bluetooth MAC character preceding deleted colon as well.
                     *
                     * @param enteredMacAddress     User input MAC.
                     * @param formattedMacAddress   Formatted MAC address.
                     * @param selectionStartPosition MAC EditText field cursor position.
                     * @return Formatted MAC address.
                     */
                    private String handleColonDeletion(String enteredMacAddress, String formattedMacAddress, int selectionStartPosition) {
                        if (previousMac != null && previousMac.length() > 1) {
                            int previousColonCount = colonCount(previousMac);
                            int currentColonCount = colonCount(enteredMacAddress);

                            if (currentColonCount < previousColonCount) {
                                try {
                                    formattedMacAddress = formattedMacAddress.substring(0, selectionStartPosition - 1) + formattedMacAddress.substring(selectionStartPosition);
                                } catch (Exception e) {
                                    Log.w(TAG, "Unable to format Bluetooth MAC address after colon deletion", e);
                                }
                                String cleanMacAddress = clearNonMacCharacters(formattedMacAddress);
                                formattedMacAddress = formatMacAddress(cleanMacAddress);
                            }
                        }
                        return formattedMacAddress;
                    }

                    /**
                     * Gets bluetooth MAC address current colon count.
                     *
                     * @param formattedMacAddress Formatted MAC address.
                     * @return Current number of colons in MAC address.
                     */
                    private int colonCount(String formattedMacAddress) {
                        return formattedMacAddress.replaceAll("[^:]", DEFAULT_EMPTY_STRING).length();
                    }

                    /**
                     * Removes TextChange listener, sets MAC EditText field value,
                     * sets new cursor position and re-initiates the listener.
                     *
                     * @param cleanMacAddress       Clean MAC address.
                     * @param formattedMacAddress   Formatted MAC address.
                     * @param selectionStartPosition MAC EditText field cursor position.
                     * @param characterDifferenceLength     Formatted/Entered MAC number of characters difference.
                     */
                    private void setMacEdit(String cleanMacAddress, String formattedMacAddress, int selectionStartPosition, int characterDifferenceLength) {
                        editTextBluetoothAddress.removeTextChangedListener(this);
                        if (cleanMacAddress.length() <= MAX_ALPHANUMERIC_CHARACTERS) {
                            editTextBluetoothAddress.setText(formattedMacAddress);

                            editTextBluetoothAddress.setSelection(selectionStartPosition + characterDifferenceLength);
                            previousMac = formattedMacAddress;
                        } else {
                            editTextBluetoothAddress.setText(previousMac);
                            editTextBluetoothAddress.setSelection(previousMac.length());
                        }
                        editTextBluetoothAddress.addTextChangedListener(this);
                    }

                });

                dialogBTAddress.setCancelable(false);
                dialogBTAddress.setCanceledOnTouchOutside(false);
                dialogBTAddress.show();
                Window window = dialogBTAddress.getWindow();
                if (window != null)
                    window.setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                bluetoothMAC = appPrefs.getString(Constants.PREF_BT_ADDRESS, "");
            } else {
                dialogBTAddress.show();
            }
        }
        return bluetoothMAC;
    }

    private void startHomeActivityAgain() {
        Intent i = new Intent(this, HomeActivity.class);
        i.setAction(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        startActivity(i);
    }

    /**
     * Validates whether the supplied text is a Bluetooth MAC address.
     */
    public boolean isValidBTAddress(String text) {
        return viewModel.isValidBluetoothAddress(text);
    }

    /**
     * Reloads the barcode and resizes dialogs when configuration changes.
     */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        reloadBarcode();
        if (dialog != null) {
            Window window = dialog.getWindow();
            if (window != null)
                window.setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        }
    }

    private void reloadBarcode() {
        generatePairingBarcode();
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
     * Opens the active scanner screen after a successful connection.
     */
    @Override
    public boolean scannerHasConnected(int scannerID) {
        // check is waiting to beep from Beacon Activity
        if(waitingForBeaconBeep){
            String inXML = "<inArgs><scannerID>" + scannerID + "</scannerID><cmdArgs><arg-int>" +
                    RMD_ATTR_VALUE_ACTION_HIGH_HIGH_LOW_LOW_BEEP + "</arg-int></cmdArgs></inArgs>";
            StringBuilder outXML = new StringBuilder();
            executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, inXML, outXML, scannerID);

            appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            appStateManager.setScannerDisconnectedIntention(true);
            disconnect(scannerID);
            appStateManager.getScannerState().getBarcodeDataList().clear();
            return false;
        } else if(waitingForBeaconLED){ // check is waiting to LED from Beacon Activity
            String inXML = "<inArgs><scannerID>" + scannerID + "</scannerID><cmdArgs><arg-int>" +
                    RMD_ATTR_VALUE_ACTION_LED_OTHER_ON + "</arg-int></cmdArgs></inArgs>";
            StringBuilder outXML = new StringBuilder();
            executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, inXML, outXML, scannerID);

            appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            appStateManager.setScannerDisconnectedIntention(true);
            disconnect(scannerID);
            appStateManager.getScannerState().getBarcodeDataList().clear();
            return false;
        } else {
            SsaSetSymbologyActivity.resetScanSpeedAnalyticSettings();
            if(!mBluetoothAdapterLaunch.isEnabled()){
                isSystemBTShown = true;
            }
            Intent intent = new Intent(HomeActivity.this, ActiveScannerActivity.class);
            pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);

            for (DCSScannerInfo scannerInfo : appStateManager.getScannerState().getScannerInfoList()) {
                if (scannerInfo.getScannerID() == scannerID) {
                    intent.putExtra(Constants.SCANNER_NAME, scannerInfo.getScannerName());
                    intent.putExtra(Constants.SCANNER_TYPE, scannerInfo.getConnectionType().value);
                    intent.putExtra(Constants.SCANNER_ADDRESS, scannerInfo.getScannerHWSerialNumber());
                    intent.putExtra(Constants.SCANNER_ID, scannerInfo.getScannerID());
                    intent.putExtra(Constants.AUTO_RECONNECTION, scannerInfo.isAutoCommunicationSessionReestablishment());
                    intent.putExtra(Constants.CONNECTED, true);
                    intent.putExtra(Constants.PICKLIST_MODE, getPickListMode(scannerID));
                    intent.putExtra(Constants.BEEPER_VOLUME, getBeeperVolume(scannerID));

                    if (viewModel.shouldTreatScannerAsPagerMotorAvailable(scannerInfo.getScannerModel())) { // remove this condition when CS4070 get the capability
                        intent.putExtra(Constants.PAGER_MOTOR_STATUS, true);
                    } else {
                        intent.putExtra(Constants.PAGER_MOTOR_STATUS, isPagerMotorAvailable(scannerID));
                    }

                    appStateManager.setAnyScannerConnectedStatus(true);
                    appStateManager.getScannerState().setCurrentConnectedScannerID(scannerID);
                    appStateManager.getScannerState().setCurrentConnectedScanner(scannerInfo);
                    appStateManager.getScannerState().setCurrentScannerType(scannerInfo.getConnectionType().value);
                    appStateManager.getScannerState().setLastConnectedScanner(appStateManager.getScannerState().getCurrentConnectedScanner());
                    if (!appStateManager.getScannerState().getSMSExecutionInProgress()) {
                        startActivity(intent);
                    }
                    break;
                }
            }
        }
        return true;
    }

    private int getBeeperVolume(int scannerID) {
        String in_xml = "<inArgs><scannerID>" + scannerID + "</scannerID><cmdArgs><arg-xml><attrib_list>140</attrib_list></arg-xml></cmdArgs></inArgs>";
        StringBuilder outXML = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, in_xml, outXML, scannerID);

        int beeperVolume = extractFirstValueFromXml(outXML.toString());
        return viewModel.mapBeeperVolumeAttributeToProgress(beeperVolume);
    }

    private boolean isPagerMotorAvailable(int scannerID) {
        boolean isFound = false;
        String in_xml = "<inArgs><scannerID>" + scannerID + "</scannerID><cmdArgs><arg-xml><attrib_list>613</attrib_list></arg-xml></cmdArgs></inArgs>";
        StringBuilder outXML = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, in_xml, outXML, scannerID);
        if (outXML.toString().contains("<id>613</id>")) {
            isFound = true;
        }
        return isFound;
    }

    private int getPickListMode(int scannerID) {
        String in_xml = "<inArgs><scannerID>" + scannerID + "</scannerID><cmdArgs><arg-xml><attrib_list>402</attrib_list></arg-xml></cmdArgs></inArgs>";
        StringBuilder outXML = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, in_xml, outXML, scannerID);

        return extractFirstValueFromXml(outXML.toString());
    }

    private int extractFirstValueFromXml(@NonNull String xml) {
        try {
            return viewModel.extractFirstValueFromXml(xml);
        } catch (Exception e) {
            Log.e(TAG, "Unable to parse XML attribute response", e);
        }
        return 0;
    }

    /**
     * Clears scanner connection state when a scanner disconnects.
     */
    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);
        appStateManager.setAnyScannerConnectedStatus(false);
        appStateManager.getScannerState().setCurrentConnectedScannerID(-1);
        appStateManager.getScannerState().setLastConnectedScanner(appStateManager.getScannerState().getCurrentConnectedScanner());
        appStateManager.getScannerState().setCurrentConnectedScanner(null);
        return false;
    }

    /**
     * Returns whether the last connected scanner should be auto-reconnected.
     */
    @Override
    public boolean onLastConnectedScannerDetect(BluetoothDevice device) {
        return appPrefs.getBoolean(Constants.PREF_SCANNER_CONNECTION, false);
    }

    /**
     * Shows progress while reconnecting to the last connected scanner.
     */
    @Override
    public void onConnectingToLastConnectedScanner(BluetoothDevice device) {
        dismissProgressDialogInternal();
        ProgressBar progressBar = new ProgressBar(this);
        progressBar.setIndeterminate(true);
        progressDialog = new AlertDialog.Builder(HomeActivity.this)
                .setView(progressBar)
                .setMessage(getString(R.string.progress_connecting_on_launch) + getBluetoothDeviceName(device))
                .setCancelable(false)
                .create();
        progressDialog.show();

        mainHandler.removeCallbacks(dismissProgressRunnable);
        mainHandler.postDelayed(dismissProgressRunnable, PROGRESS_DIALOG_TIMEOUT_MS);
    }

    /**
     * Dismisses any progress UI when scanner disconnection is reported.
     */
    @Override
    public void onScannerDisconnect() {
        dismissProgressDialog();
    }

    /**
     * Dismisses any pending connection progress dialog when the screen stops.
     */
    @Override
    protected void onStop() {
        super.onStop();
        dismissProgressDialog();
    }

    /**
     * Safely returns the Bluetooth device name when permission is available.
     */
    private String getBluetoothDeviceName(BluetoothDevice device) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            return DEFAULT_EMPTY_STRING;
        }

        try {
            String deviceName = device.getName();
            return deviceName != null ? deviceName : DEFAULT_EMPTY_STRING;
        } catch (SecurityException exception) {
            Log.w(TAG, "Unable to read Bluetooth device name", exception);
            return DEFAULT_EMPTY_STRING;
        }
    }

    /**
     * Dismisses the launch-time Bluetooth connection progress dialog.
     */
    private void dismissProgressDialog() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            dismissProgressDialogInternal();
        } else {
            mainHandler.post(this::dismissProgressDialogInternal);
        }
    }

    private void dismissProgressDialogInternal() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
            progressDialog = null;
        }
    }

    /**
     * Displays the SNAPI barcode after a short delay on the main thread.
     */
    private void getSnapiBarcode() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
        BarCodeView barCodeView = AppStateManager.sdkHandler.dcssdkGetUSBSNAPIWithImagingBarcode();
        applyBarcodeSize(barCodeView);
        mainHandler.postDelayed(() -> llBarcode.addView(barCodeView, layoutParams), 500L);


    }

    /**
     * Shows the Bluetooth denied dialog with retry and dismiss options.
     */
    private void initDeniedDialog() {
        dialogDenied = new Dialog(HomeActivity.this);
        dialogDenied.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialogDenied.setCancelable(false);
        DialogBluetoothDeniedBinding deniedBinding = DialogBluetoothDeniedBinding.inflate(getLayoutInflater());
        dialogDenied.setContentView(deniedBinding.getRoot());

        // Set the width of the dialog
        Window window = dialogDenied.getWindow();
        if (window != null) {
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
            layoutParams.copyFrom(window.getAttributes());
            layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
            layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
            window.setAttributes(layoutParams);
        }

        TextView btn_retry_bt = deniedBinding.btnRetryBt;
        TextView btn_dismiss = deniedBinding.btnDismiss;

        btn_retry_bt.setOnClickListener(view -> {
            isSystemBTShown = false;
            dialogDenied.dismiss();
            dialogDenied = null;
            checkBluetoothStatus();
        });

        btn_dismiss.setOnClickListener(view -> {
            showSnapiInstructions();
            getSnapiBarcode();
            isSystemBTShown = false;
            dialogDenied.dismiss();
            dialogDenied = null;
        });

        dialogDenied.show();
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacks(dismissProgressRunnable);
        dismissProgressDialogInternal();
        dismissDialog(dialog);
        dismissDialog(dialogBTAddress);
        dismissDialog(dialogDenied);
        if (alertDialog != null && alertDialog.isShowing()) {
            alertDialog.dismiss();
        }
        super.onDestroy();
    }

    private void dismissDialog(Dialog targetDialog) {
        if (targetDialog != null && targetDialog.isShowing()) {
            targetDialog.dismiss();
        }
    }

}
