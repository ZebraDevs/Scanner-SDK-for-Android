package com.zebra.scannercontrol.app.ui.activities;

import android.Manifest;
import static com.zebra.scannercontrol.DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_BT_NORMAL;
import static com.zebra.scannercontrol.DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_CDC;
import static com.zebra.scannercontrol.DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_SNAPI;
import static com.zebra.scannercontrol.app.helpers.Constants.DEBUG_TYPE.TYPE_DEBUG;
import static com.zebra.scannercontrol.app.helpers.Constants.PREFERENCES_FILE;
import static com.zebra.scannercontrol.app.helpers.Constants.VIRTUAL_TETHER_AUDIO_ALARM_PATTERN;
import static com.zebra.scannercontrol.app.helpers.Constants.VIRTUAL_TETHER_EVENT_NOTIFY;
import static com.zebra.scannercontrol.app.helpers.Constants.VIRTUAL_TETHER_HOST_BACKGROUND_MODE_NOTIFICATION;
import static com.zebra.scannercontrol.app.helpers.Constants.VIRTUAL_TETHER_HOST_NOTIFICATION_CHANNEL_ID;
import static com.zebra.scannercontrol.app.helpers.Constants.logAsMessage;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.barcode.sdk.sms.ConfigurationUpdateEvent;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.FirmwareUpdateEvent;
import com.zebra.scannercontrol.IDcsSdkApiDelegate;
import com.zebra.scannercontrol.SDKHandler;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityMainBinding;
import com.zebra.scannercontrol.app.helpers.model.AvailableScanner;

import com.zebra.scannercontrol.app.helpers.model.Barcode;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.core.LifecycleCallbacksInSca;
import com.zebra.scannercontrol.app.helpers.hardware.ManagedVibrator;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.service.VirtualTetherAlarmService;
import com.zebra.scannercontrol.app.viewmodels.BaseActivityViewModel;

import java.util.ArrayList;
import java.util.List;

public class BaseActivity extends AppCompatActivity implements ScannerAppEngine, IDcsSdkApiDelegate {
    protected static final String TAG = BaseActivity.class.getSimpleName();
    public static final String HW_SERIAL_NUMBER = "hwSerialNumber";

    protected static DCSSDKDefs.DCSSDK_BT_PROTOCOL selectedProtocol;
    protected static DCSSDKDefs.DCSSDK_BT_SCANNER_CONFIG selectedConfig;
    private static ArrayList<IScannerAppEngineDevConnectionsDelegate> mDevConnDelegates = new ArrayList<>();
    private static ArrayList<IScannerAppEngineDevEventsDelegate> mDevEventsDelegates = new ArrayList<>();
    private static List<DCSScannerInfo> mScannerInfoList;
    private static ArrayList<DCSScannerInfo> mOfflineScannerInfoList;
    public static int lastConnectedScannerID = 0;
    static boolean waitingForFWReboot = false;
    static boolean waitingForFWRebootInSMS = false;
    static boolean waitingForBeaconBeep = false;
    static boolean waitingForBeaconLED = false;
    boolean virtualTetherEnable = false;
    ManagedVibrator vibrator;
    SharedPreferences appPrefs;
    private BaseActivityViewModel viewModel;
    BluetoothAdapter mBluetoothAdapter;
    private final AppStateManager appStateManager = AppStateManager.getInstance();
    /**
     * Initializes shared SDK state and restores app-level scanner settings.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(BaseActivityViewModel.class);
        UIEnhancer.configureOrientation(this);
        mScannerInfoList = appStateManager.getScannerState().getScannerInfoList();
        mOfflineScannerInfoList = new ArrayList<>();

        appPrefs = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        virtualTetherEnable =  appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_SCANNER_SETTINGS, false);

        if (AppStateManager.sdkHandler == null) {
            AppStateManager.sdkHandler = new SDKHandler(this, true, appPrefs.getBoolean(Constants.PREF_THROW_OR_LOG_EXCEPTIONS, false));
        }
        appStateManager.getAppSettings().setVirtualTetherEventOccurred(getIntent().getBooleanExtra(VIRTUAL_TETHER_EVENT_NOTIFY, false));
        AppStateManager.sdkHandler.dcssdkSetDelegate(this);
        initializeDcsSdkWithAppSettings();

        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

    }

    /**
     * Method to pass the selected communication protocol to sdk
     *
     * @param protocol Communication protocol
     */
    public void setCommunicationProtocol(DCSSDKDefs.DCSSDK_BT_PROTOCOL protocol) {
        AppStateManager.sdkHandler.dcssdkSetCommunicationProtocol(protocol);
    }


    @Override
    protected void onResume() {
        super.onResume();
        AppStateManager.sdkHandler.dcssdkSetDelegate(this);
        //Register a dynamic receiver to handle the various RFID Reader Events when the app is in foreground
        //Actions to be handled should be registered here
        IntentFilter filter = new IntentFilter(Constants.ACTION_SCANNER_CONNECTED);
        filter.addAction(Constants.ACTION_SCANNER_DISCONNECTED);
        filter.addAction(Constants.ACTION_SCANNER_AVAILABLE);
        filter.addAction(Constants.ACTION_SCANNER_CONN_FAILED);

        //Use a positive priority
        filter.setPriority(2);

        ContextCompat.registerReceiver(this, onNotification, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    /**
     * Unregisters the foreground notification receiver when the activity pauses.
     */
    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(onNotification);
    }

    /**
     * Restores SDK subscriptions and app preferences from saved settings.
     */
    @Override
    public void initializeDcsSdkWithAppSettings() {
        // Restore preferences

        vibrator = new ManagedVibrator(getApplicationContext());
        appStateManager.getAppSettings().setOperationalMode(appPrefs.getInt(Constants.PREF_OPMODE, DCSSDK_CONNTYPE_BT_NORMAL.value));

        appStateManager.getAppSettings().setScannerDetectionEnabled(appPrefs.getBoolean(Constants.PREF_SCANNER_DETECTION, true));
        appStateManager.getAppSettings().setScannerConnectionNotificationEnabled(appPrefs.getBoolean(Constants.PREF_SCANNER_CONNECTION,false));
        appStateManager.getAppSettings().setClassicFilterEnabled(appPrefs.getBoolean(Constants.PREF_SCANNER_CLASSIC_FILTER, false));
        appStateManager.getAppSettings().setEventImageEnabled(appPrefs.getBoolean(Constants.PREF_EVENT_IMAGE, true));
        appStateManager.getAppSettings().setEventVideoEnabled(appPrefs.getBoolean(Constants.PREF_EVENT_VIDEO, true));
        appStateManager.getAppSettings().setEventBinaryDataEnabled(appPrefs.getBoolean(Constants.PREF_EVENT_BINARY_DATA, true));

        appStateManager.getAppSettings().setEventActiveEnabled(appPrefs.getBoolean(Constants.PREF_EVENT_ACTIVE, true));
        appStateManager.getAppSettings().setEventAvailableEnabled(appPrefs.getBoolean(Constants.PREF_EVENT_AVAILABLE, true));
        appStateManager.getAppSettings().setEventBarcodeEnabled(appPrefs.getBoolean(Constants.PREF_EVENT_BARCODE, true));

        appStateManager.getAppSettings().setNotificationAvailableEnabled(appPrefs.getBoolean(Constants.PREF_NOTIFY_AVAILABLE, false));
        appStateManager.getAppSettings().setNotificationActiveEnabled(appPrefs.getBoolean(Constants.PREF_NOTIFY_ACTIVE, false));
        appStateManager.getAppSettings().setNotificationBarcodeEnabled(appPrefs.getBoolean(Constants.PREF_NOTIFY_BARCODE, false));

        appStateManager.getAppSettings().setNotificationImageEnabled(appPrefs.getBoolean(Constants.PREF_NOTIFY_IMAGE, false));
        appStateManager.getAppSettings().setNotificationVideoEnabled(appPrefs.getBoolean(Constants.PREF_NOTIFY_VIDEO, false));
        appStateManager.getAppSettings().setNotificationBinaryDataEnabled(appPrefs.getBoolean(Constants.PREF_NOTIFY_BINARY_DATA, false));



        AppStateManager.sdkHandler.dcssdkSubsribeForEvents(buildNotificationsMask());
    }

    private int buildNotificationsMask() {
        return viewModel.buildNotificationsMask();
    }

    /**
     * Stores whether the app is waiting for a firmware reboot flow to finish.
     */
    void setWaitingForFWReboot(boolean _waitingForFWReboot) {
        waitingForFWReboot = _waitingForFWReboot;
        Log.i("*************", "setWaitingForFWReboot " + waitingForFWReboot);
    }

    /**
     * Stores whether the SMS flow is waiting for a firmware reboot.
     */
    void setWaitingForFWRebootInSMS(boolean _waitingForFWRebootInSMS) {
        waitingForFWRebootInSMS = _waitingForFWRebootInSMS;
        Log.i("*************", "setWaitingForFWRebootInSMS " + waitingForFWRebootInSMS);
    }

    /* ###################################################################### */
    /* ########## Utility functions ######################################### */
    /* ###################################################################### */
    /**
     * Receives SDK message-box requests for subclasses to handle if needed.
     */
    @Override
    public void showMessageBox(@NonNull String message) {
        //TODO - Handle the callback from SDK Handler
    }

    /**
     * Receives background notification requests from the SDK.
     */
    @Override
    public int showBackgroundNotification(@NonNull String text) {
        //TODO - Handle the callback from SDK Handler
        return 0;
    }

    /**
     * Receives background notification dismissal requests from the SDK.
     */
    @Override
    public int dismissBackgroundNotifications() {
        //TODO - Handle the callback from SDK Handler
        return 0;
    }

    /**
     * Checks if the application is being sent in the background (i.e behind
     * another application's Activity).
     *
     * @param context the context
     * @return <code>true</code> if another application will be above this one.
     */

    @Override
    public boolean isInBackgroundMode(@NonNull final Context context) {
        LifecycleCallbacksInSca lifecycleCallbacks = LifecycleCallbacksInSca.get();
        return lifecycleCallbacks != null && lifecycleCallbacks.isBackground();
    }

    /* ###################################################################### */
    /* ########## API calls for UI View Controllers ######################### */
    /* ###################################################################### */
    /**
     * Registers a device-list delegate for scanner list updates.
     */
    @Override
    public void addDevListDelegate(@NonNull IScannerAppEngineDevListDelegate delegate) {
        appStateManager.getDevListDelegates().add(delegate);
    }

    /**
     * Registers a device-connection delegate for scanner connection events.
     */
    @Override
    public void addDevConnectionsDelegate(@NonNull IScannerAppEngineDevConnectionsDelegate delegate) {
        if (mDevConnDelegates == null)
            mDevConnDelegates = new ArrayList<>();
        mDevConnDelegates.add(delegate);
    }

    /**
     * Registers a device-events delegate for barcode, image, and video events.
     */
    @Override
    public void addDevEventsDelegate(@NonNull IScannerAppEngineDevEventsDelegate delegate) {
        if (mDevEventsDelegates == null)
            mDevEventsDelegates = new ArrayList<>();
        mDevEventsDelegates.add(delegate);
    }

    @Override
    public void removeDevListDelegate(@NonNull IScannerAppEngineDevListDelegate delegate) {
        appStateManager.getDevListDelegates().remove(delegate);
    }

    @Override
    public void removeDevConnectiosDelegate(@NonNull IScannerAppEngineDevConnectionsDelegate delegate) {
        if (mDevConnDelegates != null)
            mDevConnDelegates.remove(delegate);
    }

    @Override
    public void removeDevEventsDelegate(@NonNull IScannerAppEngineDevEventsDelegate delegate) {
        if (mDevEventsDelegates != null)
            mDevEventsDelegates.remove(delegate);
    }

    @Override
    @NonNull
    public List<DCSScannerInfo> getActualScannersList() {
        return mScannerInfoList != null ? mScannerInfoList : new ArrayList<>();
    }

    @Override
    @Nullable
    public DCSScannerInfo getScannerInfoByIdx(int dev_index) {
        if (mScannerInfoList != null)
            return mScannerInfoList.get(dev_index);
        else
            return null;
    }

    @Override
    @Nullable
    public DCSScannerInfo getScannerByID(int scannerId) {
        if (mScannerInfoList != null) {
            for (DCSScannerInfo scannerInfo : mScannerInfoList) {
                if (scannerInfo != null && scannerInfo.getScannerID() == scannerId)
                    return scannerInfo;
            }
        }
        return null;
    }

    @Override
    public void raiseDeviceNotificationsIfNeeded() {

    }

    /* ###################################################################### */
    /* ########## Interface for DCS SDK ##################################### */
    /* ###################################################################### */
    /**
     * Refreshes the flat scanner list from the SDK's available and active scanners.
     */
    @Override
    public void updateScannersList() {
        if (AppStateManager.sdkHandler != null) {
            mScannerInfoList.clear();
            ArrayList<DCSScannerInfo> scannerTreeList = new ArrayList<>();
            AppStateManager.sdkHandler.dcssdkGetAvailableScannersList(scannerTreeList);
            AppStateManager.sdkHandler.dcssdkGetActiveScannersList(scannerTreeList);
            createFlatScannerList(scannerTreeList);
        }
    }

    /**
     * Flattens scanner topology data into a single scanner list.
     */
    private void createFlatScannerList(ArrayList<DCSScannerInfo> scannerTreeList) {
        for (DCSScannerInfo s :
                scannerTreeList) {
            addToScannerList(s);
        }
    }

    /**
     * Adds a scanner and any auxiliary scanners into the flat list.
     */
    private void addToScannerList(DCSScannerInfo s) {
        mScannerInfoList.add(s);
        if (s.getAuxiliaryScanners() != null) {
            for (DCSScannerInfo aux :
                    s.getAuxiliaryScanners().values()) {
                addToScannerList(aux);
            }
        }
    }


    /**
     * Establishes a communication session with the specified scanner.
     */
    @Override
    @NonNull
    public DCSSDKDefs.DCSSDK_RESULT connect(int scannerId) {
        if (AppStateManager.sdkHandler != null) {
            appStateManager.setScannerDisconnectedIntention(false);
            resetVirtualTetherHostConfigurations();
            if (ScannersActivity.curAvailableScanner != null) {
                AppStateManager.sdkHandler.dcssdkTerminateCommunicationSession(ScannersActivity.curAvailableScanner.getScannerId());

            }
            return AppStateManager.sdkHandler.dcssdkEstablishCommunicationSession(scannerId);
        } else {
            return DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_FAILURE;
        }
    }

    /**
     * Terminates the communication session for the specified scanner.
     */
    @Override
    public void disconnect(int scannerId) {
        if (AppStateManager.sdkHandler != null) {
            appStateManager.setScannerDisconnectedIntention(true);
            appStateManager.setAnyScannerConnectedStatus(false);
            AppStateManager.sdkHandler.dcssdkTerminateCommunicationSession(scannerId);
            ScannersActivity.curAvailableScanner = null;
            updateScannersList();
        }
    }

    /**
     * Enables or disables automatic reconnection for a scanner session.
     */
    @Override
    @NonNull
    public DCSSDKDefs.DCSSDK_RESULT setAutoReconnectOption(int scannerId, boolean enable) {
        if (AppStateManager.sdkHandler != null) {
            return AppStateManager.sdkHandler.dcssdkEnableAutomaticSessionReestablishment(enable, scannerId);
        }
        return DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_FAILURE;
    }

    /**
     * Enables or disables scanner discovery through the SDK.
     */
    @Override
    public void enableScannersDetection(boolean enable) {
        if (AppStateManager.sdkHandler != null) {
            AppStateManager.sdkHandler.dcssdkEnableAvailableScannersDetection(enable);
        }
    }

    /**
     * Enables or disables Bluetooth scanner discovery.
     */
    @Override
    public void enableBluetoothScannerDiscovery(boolean enable) {
        if (AppStateManager.sdkHandler != null) {
            AppStateManager.sdkHandler.dcssdkEnableBluetoothScannersDiscovery(enable);
        }
    }

    /**
     * Configures appearance and disappearance notifications for scanners.
     */
    @Override
    public void configureNotificationAvailable(boolean enable) {
        if (AppStateManager.sdkHandler != null) {
            if (enable) {
                AppStateManager.sdkHandler.dcssdkSubsribeForEvents(DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SCANNER_APPEARANCE.value |
                        DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SCANNER_DISAPPEARANCE.value);
            } else {
                AppStateManager.sdkHandler.dcssdkUnsubsribeForEvents(DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SCANNER_APPEARANCE.value |
                        DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SCANNER_DISAPPEARANCE.value);
            }
        }
    }

    /**
     * Configures active session notifications for scanners.
     */
    @Override
    public void configureNotificationActive(boolean enable) {
        if (AppStateManager.sdkHandler != null) {
            if (enable) {
                AppStateManager.sdkHandler.dcssdkSubsribeForEvents(DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SESSION_ESTABLISHMENT.value |
                        DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SESSION_TERMINATION.value);
            } else {
                AppStateManager.sdkHandler.dcssdkUnsubsribeForEvents(DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SESSION_ESTABLISHMENT.value |
                        DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_SESSION_TERMINATION.value);
            }
        }
    }

    /**
     * Configures barcode event notifications.
     */
    @Override
    public void configureNotificationBarcode(boolean enable) {
        if (AppStateManager.sdkHandler != null) {
            if (enable) {
                AppStateManager.sdkHandler.dcssdkSubsribeForEvents(DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_BARCODE.value);
            } else {
                AppStateManager.sdkHandler.dcssdkUnsubsribeForEvents(DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_BARCODE.value);
            }
        }
    }

    /**
     * Configures image event notifications.
     */
    @Override
    public void configureNotificationImage(boolean enable) {
        if (AppStateManager.sdkHandler != null) {
            if (enable) {
                AppStateManager.sdkHandler.dcssdkSubsribeForEvents(DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_IMAGE.value);
            } else {
                AppStateManager.sdkHandler.dcssdkUnsubsribeForEvents(DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_IMAGE.value);
            }
        }
    }

    /**
     * Configures video event notifications.
     */
    @Override
    public void configureNotificationVideo(boolean enable) {
        if (AppStateManager.sdkHandler != null) {
            if (enable) {
                AppStateManager.sdkHandler.dcssdkSubsribeForEvents(DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_VIDEO.value);
            } else {
                AppStateManager.sdkHandler.dcssdkUnsubsribeForEvents(DCSSDKDefs.DCSSDK_EVENT.DCSSDK_EVENT_VIDEO.value);
            }
        }
    }

    /**
     * Sets the SDK operational mode for scanner communication.
     */
    @Override
    public void configureOperationalMode(@NonNull DCSSDKDefs.DCSSDK_MODE mode) {
        if (AppStateManager.sdkHandler != null) {
            AppStateManager.sdkHandler.dcssdkSetOperationalMode(mode);
        }
    }

    /**
     * Executes a scanner command using XML input and output payloads.
     */
    @Override
    public boolean executeCommand(@NonNull DCSSDKDefs.DCSSDK_COMMAND_OPCODE opCode,
                                  @Nullable String inXML,
                                  @Nullable StringBuilder outXML,
                                  int scannerID) {
        if (AppStateManager.sdkHandler != null) {
            if (outXML == null) {
                outXML = new StringBuilder();
            }
            DCSSDKDefs.DCSSDK_RESULT result = AppStateManager.sdkHandler.dcssdkExecuteCommandOpCodeInXMLForScanner(opCode, inXML, outXML, scannerID);
            return result == DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_SUCCESS;
        }
        return false;
    }

    /**
     * Executes an SSI command using XML input and output payloads.
     */
    @Override
    public boolean executeSSICommand(@NonNull DCSSDKDefs.DCSSDK_COMMAND_OPCODE opCode,
                                     @Nullable String inXML,
                                     @Nullable StringBuilder outXML,
                                     int scannerID) {
        if (AppStateManager.sdkHandler != null) {
            if (outXML == null) {
                outXML = new StringBuilder();
            }
            DCSSDKDefs.DCSSDK_RESULT result = AppStateManager.sdkHandler.dcssdkExecuteSSICommandOpCodeInXMLForScanner(opCode, inXML, outXML, scannerID);
            return result == DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_SUCCESS;
        }
        return false;
    }


    /* ###################################################################### */
    /* ########## IDcsSdkApiDelegate Protocol implementation ################ */
    /* ###################################################################### */
    /**
     * Handles SDK callbacks when a scanner becomes available.
     */
    @Override
    public void dcssdkEventScannerAppeared(DCSScannerInfo availableScanner) {
        dataHandler.obtainMessage(Constants.SCANNER_APPEARED, availableScanner).sendToTarget();
        appStateManager.setScannerDisconnectedIntention(false);
    }

    /**
     * Handles SDK callbacks when a scanner disappears.
     */
    @Override
    public void dcssdkEventScannerDisappeared(int scannerID) {
        dataHandler.obtainMessage(Constants.SCANNER_DISAPPEARED, scannerID).sendToTarget();

    }

    /**
     * Handles SDK callbacks when a scanner session is established.
     */
    @Override
    public void dcssdkEventCommunicationSessionEstablished(DCSScannerInfo activeScanner) {
        dataHandler.obtainMessage(Constants.SESSION_ESTABLISHED, activeScanner).sendToTarget();
        resetVirtualTetherHostConfigurations();
        reconnectScannerAfterVirtualTetherHostEvent();
    }

    /**
     * Handles SDK callbacks when a scanner session is terminated.
     */
    @Override
    public void dcssdkEventCommunicationSessionTerminated(int scannerID) {
        dataHandler.obtainMessage(Constants.SESSION_TERMINATED, scannerID).sendToTarget();
        Log.d("BaseActivity","dcssdkEventCommunicationSessionTerminated Triggered!");
        if(mBluetoothAdapter.isEnabled()) {
            Log.d("BaseActivity","Virtual Tether Alarm Triggered!");
            virtualTetherHostAlarm(scannerID);
        }
    }

    /**
     * Handles SDK barcode events and forwards them to the main handler.
     */
    @Override
    public void dcssdkEventBarcode(byte[] barcodeData, int barcodeType, int fromScannerID) {

        Barcode barcode = new Barcode(barcodeData, barcodeType, fromScannerID);
        dataHandler.obtainMessage(Constants.BARCODE_RECEIVED, barcode).sendToTarget();
    }

    /**
     * Handles SDK firmware update events.
     */
    @Override
    public void dcssdkEventFirmwareUpdate(FirmwareUpdateEvent firmwareUpdateEvent) {
        dataHandler.obtainMessage(Constants.FW_UPDATE_EVENT, firmwareUpdateEvent).sendToTarget();
    }

    /**
     * Handles SDK callbacks when an auxiliary scanner appears.
     */
    @Override
    public void dcssdkEventAuxScannerAppeared(DCSScannerInfo newTopology, DCSScannerInfo auxScanner) {
        dataHandler.obtainMessage(Constants.AUX_SCANNER_CONNECTED, auxScanner).sendToTarget();
    }

    /**
     * Handles SDK configuration update events.
     */
    @Override
    public void dcssdkEventConfigurationUpdate(ConfigurationUpdateEvent configurationUpdateEvent) {
        dataHandler.obtainMessage(Constants.CONFIG_UPDATE_EVENT, configurationUpdateEvent).sendToTarget();
    }


    @Override
    public void dcssdkEventImage(byte[] imageData, int fromScannerID) {
        dataHandler.obtainMessage(Constants.IMAGE_RECEIVED, imageData).sendToTarget();
    }

    @Override
    public void dcssdkEventVideo(byte[] videoFrame, int fromScannerID) {
        dataHandler.obtainMessage(Constants.VIDEO_RECEIVED, videoFrame).sendToTarget();
    }

    @Override
    public void dcssdkEventBinaryData(byte[] binaryData, int fromScannerID) {
        // todo: implement this
        logAsMessage(TYPE_DEBUG, TAG, "BinaryData Event received no.of bytes : " + binaryData.length + " for Scanner ID : " + fromScannerID);
    }

    /**
     * Method to retrieve barcodes
     *
     * @param scannerId data tobe used to retrieve barcodes
     */
    public ArrayList<Barcode> getBarcodeData(int scannerId) {
        ArrayList<Barcode> barcodes = new ArrayList<>();
        for (Barcode barcode : appStateManager.getScannerState().getBarcodeDataList()) {
            if (barcode.getFromScannerID() == scannerId) {
                barcodes.add(barcode);
            }
        }
        return barcodes;
    }

    public void clearBarcodeData() {
        appStateManager.getScannerState().getBarcodeDataList().clear();
    }

    /**
     * Handle the events about virtual tether host configurations
     *
     * @param scannerID disappeared scanner id
     */
    public void virtualTetherHostAlarm(int scannerID) {
        if (!shouldHandleVirtualTetherHostAlarm()) {
            return;
        }

        if (appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_FEEDBACK, false)) {
            boolean startVirtualTetherInForeground = false;
            Intent intent = new Intent(this, VirtualTetherSettingsActivity.class);
            intent.putExtra(Constants.SCANNER_ID, scannerID);

            if (appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_VIBRATION_ALARM, false)) {
                if (isInBackgroundMode(getApplicationContext())) {
                    createNotificationChannel();
                    vibrateVirtualTetherAlarm();
                    showVirtualTetherBackgroundNotification(scannerID);
                } else if (isCurrentScannerAvailable(scannerID)) {
                    activateVirtualTetherForeground(intent);
                    vibrateVirtualTetherAlarm();
                    startVirtualTetherInForeground = true;
                }
            }

            if (appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_AUDIO_ALARM, false)) {
                if (isInBackgroundMode(getApplicationContext())) {
                    createNotificationChannel();
                    startVirtualTetherAudioAlarm(true, scannerID);
                    showVirtualTetherBackgroundNotification(scannerID);
                } else if (isCurrentScannerAvailable(scannerID)) {
                    activateVirtualTetherForeground(intent);
                    startVirtualTetherAudioAlarm(false, scannerID);
                    startVirtualTetherInForeground = true;
                }
            }

            if (appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_POPUP_MESSAGE, false)) {
                if (isInBackgroundMode(getApplicationContext())) {
                    createNotificationChannel();
                    showVirtualTetherBackgroundNotification(scannerID);
                } else if (isCurrentScannerAvailable(scannerID)) {
                    activateVirtualTetherForeground(intent);
                    startVirtualTetherInForeground = true;
                }
            }

            if (appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_SCREEN_FLASH, false)) {
                if (isInBackgroundMode(getApplicationContext())) {
                    createNotificationChannel();
                    showVirtualTetherBackgroundNotification(scannerID);
                } else if (isCurrentScannerAvailable(scannerID)) {
                    activateVirtualTetherForeground(intent);
                    startVirtualTetherInForeground = true;
                }
            }

            if (startVirtualTetherInForeground) {
                startActivity(intent);
            }
            return;
        }

        startHomeActivityRespectingBackgroundState();
    }

    private boolean shouldHandleVirtualTetherHostAlarm() {
        boolean firmwareRebootStatus = getIntent().getBooleanExtra(Constants.FW_REBOOT, false);
        return viewModel.shouldHandleVirtualTetherHostAlarm(
                appStateManager.getScannerDisconnectedIntention(),
                appStateManager.getScannerState().getCurrentConnectedScannerID(),
                firmwareRebootStatus);
    }

    private boolean isCurrentScannerAvailable(int scannerId) {
        return ScannersActivity.curAvailableScanner != null
                && viewModel.isCurrentScannerAvailable(
                ScannersActivity.curAvailableScanner.getScannerId(),
                scannerId);
    }

    private void activateVirtualTetherForeground(@NonNull Intent intent) {
        appStateManager.getAppSettings().setVirtualTetherHostActivated(true);
        intent.putExtra(Constants.VIRTUAL_TETHER_EVENT_NOTIFY, true);
    }

    private void vibrateVirtualTetherAlarm() {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build();
        vibrator.vibrate(VIRTUAL_TETHER_AUDIO_ALARM_PATTERN, 0, attributes);
    }

    private void startHomeActivityRespectingBackgroundState() {
        Intent intent = new Intent(this, HomeActivity.class);
        startActivity(intent);
        if (isInBackgroundMode(getApplicationContext())) {
            Intent startMain = new Intent(Intent.ACTION_MAIN);
            startMain.addCategory(Intent.CATEGORY_HOME);
            startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(startMain);
        }
    }

    private Intent createActiveScannerIntent() {
        Intent intent = new Intent(getApplicationContext(), ActiveScannerActivity.class);
        intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentScannerName());
        intent.putExtra(Constants.SCANNER_ADDRESS, appStateManager.getScannerState().getCurrentScannerAddress());
        intent.putExtra(Constants.SCANNER_ID, appStateManager.getScannerState().getCurrentScannerId());
        intent.putExtra(Constants.SCANNER_TYPE, appStateManager.getScannerState().getCurrentScannerType());
        intent.putExtra(Constants.AUTO_RECONNECTION, appStateManager.getScannerState().getCurrentAutoReconnectionState());
        intent.putExtra(Constants.SHOW_BARCODE_VIEW, true);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return intent;
    }


    /**
     * Starts virtual tether alarm audio.
     */
    private void startVirtualTetherAudioAlarm(boolean runAsForegroundService, int scannerId) {
        VirtualTetherAlarmService.start(this, runAsForegroundService, scannerId, new VirtualTetherAlarmService.StartCallback() {
            @Override
            public void onStarted(boolean isForeground) {
                String mode = isForeground ? "foreground" : "background";
                Log.i(TAG, "Virtual tether alarm started in " + mode + " mode");
            }

            @Override
            public void onStartBlocked() {
                Log.w(TAG, "Virtual tether alarm blocked. Ensure app is in foreground and has required permissions.");
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Failed to start virtual tether alarm", e);
            }
        });
    }

    /**
     * Create the NotificationChannel to show notification in background mode
     */
    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String id = getString(R.string.virtual_tether_notification_channel_id);
            CharSequence name = getString(R.string.virtual_tether_notification_channel_name);
            String description = getString(R.string.virtual_tether_notification_channel_description);
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(id, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    /**
     * This method is to show notification in background mode
     */
    private void showVirtualTetherBackgroundNotification(int scannerId) {

        appStateManager.getAppSettings().setVirtualTetherHostActivated(true);
        String channelId = getString(R.string.virtual_tether_notification_channel_id);
        // Define resultIntent with the target activity class to be launched when user click the notification.
        Intent resultIntent;
        resultIntent = new Intent(this, VirtualTetherSettingsActivity.class);
        resultIntent.putExtra(Constants.VIRTUAL_TETHER_EVENT_NOTIFY, true);
        resultIntent.putExtra(Constants.SCANNER_ID, scannerId);
        resultIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        TaskStackBuilder stackBuilder = TaskStackBuilder.create(this);
        stackBuilder.addNextIntentWithParentStack(resultIntent);
        PendingIntent resultPendingIntent =
                stackBuilder.getPendingIntent(0, PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder NotificationBuilder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.app_icon_small)
                .setContentText(VIRTUAL_TETHER_HOST_BACKGROUND_MODE_NOTIFICATION);
        NotificationBuilder.setContentIntent(resultPendingIntent);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            notificationManager.notify(VIRTUAL_TETHER_HOST_NOTIFICATION_CHANNEL_ID, NotificationBuilder.build());
        }
    }

    /**
     * This method is responsible for resetting the virtual tether host configurations for the connected scanner
     */
    public void resetVirtualTetherHostConfigurations() {
        if (!appStateManager.getAppSettings().isVirtualTetherEventOccurred() || !appStateManager.getAppSettings().isVirtualTetherHostActivated()) {
            SharedPreferences.Editor settingsEditor = appPrefs.edit();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_FEEDBACK, false).apply();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_VIBRATION_ALARM, false).apply();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_AUDIO_ALARM, false).apply();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_SCREEN_FLASH, false).apply();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_POPUP_MESSAGE, false).apply();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_SCANNER_SETTINGS, false).apply();
        }
    }

    /**
     * This method is responsible for stop virtual tether host alarm for the reconnected event
     */
    public void reconnectScannerAfterVirtualTetherHostEvent() {

        boolean hasVibrator = vibrator.hasVibrator();

        if (appStateManager.getAppSettings().isVirtualTetherEventOccurred() || appStateManager.getAppSettings().isVirtualTetherHostActivated()) {

            if (hasVibrator) {
                vibrator.cancel();
            }
            stopVirtualTetherAudioAlarm();
            NotificationManager notificationManager = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
            notificationManager.cancel(VIRTUAL_TETHER_HOST_NOTIFICATION_CHANNEL_ID);
            appStateManager.getAppSettings().setVirtualTetherHostActivated(false);
        }

    }

    /**
     * Stops virtual tether alarm audio.
     */
    private void stopVirtualTetherAudioAlarm() {
        VirtualTetherAlarmService.stop(this);
    }

    /**
     * Receiver to handle the events about RFID Reader
     */
    private final BroadcastReceiver onNotification = new BroadcastReceiver() {
        public void onReceive(Context ctxt, Intent i) {

            //Since the application is in foreground, show a dialog.
            Toast.makeText(ctxt, i.getStringExtra(Constants.NOTIFICATIONS_TEXT), Toast.LENGTH_SHORT).show();

            //Abort the broadcast since it has been handled.
            abortBroadcast();
        }
    };

    // Routes SDK events back onto the main thread for UI delegates and notifications.

    @SuppressLint("HandlerLeak")
    protected Handler dataHandler = new Handler(Looper.getMainLooper()) {
        boolean notificaton_processed = false;
        boolean result = false;
        boolean found = false;


        @SuppressLint("HandlerLeak")
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case Constants.IMAGE_RECEIVED:
                    logAsMessage(TYPE_DEBUG, TAG, "Image Received");
                    byte[] imageData = (byte[]) msg.obj;
                    for (IScannerAppEngineDevEventsDelegate delegate : mDevEventsDelegates) {
                        if (delegate != null) {
                            logAsMessage(TYPE_DEBUG, TAG, "Show Image Received");
                            delegate.scannerImageEvent(imageData);
                        }
                    }
                    break;
                case Constants.VIDEO_RECEIVED:
                    logAsMessage(TYPE_DEBUG, TAG, "Video Received");
                    byte[] videoEvent = (byte[]) msg.obj;
                    for (IScannerAppEngineDevEventsDelegate delegate : mDevEventsDelegates) {
                        if (delegate != null) {
                            logAsMessage(TYPE_DEBUG, TAG, "Show Video Received");
                            delegate.scannerVideoEvent(videoEvent);
                        }
                    }
                    break;
                case Constants.FW_UPDATE_EVENT:
                    logAsMessage(TYPE_DEBUG, TAG, "FW_UPDATE_EVENT Received. Client count = " + mDevEventsDelegates.size());
                    FirmwareUpdateEvent firmwareUpdateEvent = (FirmwareUpdateEvent) msg.obj;
                    for (IScannerAppEngineDevEventsDelegate delegate : mDevEventsDelegates) {
                        if (delegate != null) {
                            logAsMessage(TYPE_DEBUG, TAG, "Show FW_UPDATE_EVENT Received");
                            delegate.scannerFirmwareUpdateEvent(firmwareUpdateEvent);
                        }
                    }
                    break;
                case Constants.BARCODE_RECEIVED:
                    logAsMessage(TYPE_DEBUG, TAG, "Barcode Received");
                    Barcode barcode = (Barcode) msg.obj;
                    appStateManager.getScannerState().getBarcodeDataList().add(barcode);
                    for (IScannerAppEngineDevEventsDelegate delegate : mDevEventsDelegates) {
                        if (delegate != null) {
                            logAsMessage(TYPE_DEBUG, TAG, "Show Barcode Received");
                            delegate.scannerBarcodeEvent(barcode.getBarcodeData(), barcode.getBarcodeType(), barcode.getFromScannerID());
                        }
                    }
                    if (appStateManager.getAppSettings().isNotificationBarcodeEnabled() && !notificaton_processed) {
                        String scannerName = "";
                        if (mScannerInfoList != null) {
                            for (DCSScannerInfo ex_info : mScannerInfoList) {
                                if (ex_info.getScannerID() == barcode.getFromScannerID()) {
                                    scannerName = ex_info.getScannerName();
                                    break;
                                }
                            }
                        }
                        if (isInBackgroundMode(getApplicationContext())) {
                            Intent intent = new Intent();
                            intent.setAction(Constants.ACTION_SCANNER_BARCODE_RECEIVED);
                            intent.putExtra(Constants.NOTIFICATIONS_TEXT, "Barcode received from " + scannerName);
                            intent.putExtra(Constants.NOTIFICATIONS_TYPE, Constants.BARCODE_RECEIVED);
                            sendOrderedBroadcast(intent, null);
                        } else {

                            Toast.makeText(getApplicationContext(), "Barcode received from " + scannerName, Toast.LENGTH_SHORT).show();
                        }
                    }
                    if (!appStateManager.getScannerState().getFirmwareUpdateInProgress()) {
                        if (appStateManager.getScannerState().getCurrentScannerId() != AppStateManager.SCANNER_ID_NONE) {
                            getApplicationContext().startActivity(createActiveScannerIntent());
                        }
                    }

                    break;
                case Constants.SESSION_ESTABLISHED:
                    scannerHasConnectionEstablished();
                    DCSScannerInfo activeScanner = (DCSScannerInfo) msg.obj;
                    notificaton_processed = false;
                    result = false;
                    ScannersActivity.curAvailableScanner = new AvailableScanner(activeScanner);
                    ScannersActivity.curAvailableScanner.setConnected(true);
                    setAutoReconnectOption(activeScanner.getScannerID(), appPrefs.getBoolean(Constants.PREF_SCANNER_AUTO_RECONNECT, true));

                    SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString(HW_SERIAL_NUMBER, activeScanner.getScannerHWSerialNumber());
                    editor.apply();

                    /* notify connections delegates */
                    if (mDevConnDelegates != null) {
                        for (IScannerAppEngineDevConnectionsDelegate delegate : mDevConnDelegates) {
                            if (delegate != null) {
                                result = delegate.scannerHasConnected(activeScanner.getScannerID());
                                if (result) {
                                /*
                                 DevConnections delegates should NOT display any UI alerts,
                                 so from UI notification side the event is not processed
                                 */
                                    notificaton_processed = false;
                                }
                            }
                        }
                    }

                    /* update dev list */
                    found = false;
                    if (mScannerInfoList != null) {
                        for (DCSScannerInfo ex_info : mScannerInfoList) {
                            if (ex_info.getScannerID() == activeScanner.getScannerID()) {
                                mScannerInfoList.remove(ex_info);
                                appStateManager.getScannerState().getBarcodeDataList().clear();
                                found = true;
                                break;
                            }
                        }
                    }

                    if (mOfflineScannerInfoList != null) {
                        for (DCSScannerInfo off_info : mOfflineScannerInfoList) {
                            if (off_info.getScannerID() == activeScanner.getScannerID()) {
                                mOfflineScannerInfoList.remove(off_info);
                                break;
                            }
                        }
                    }

                    if (mScannerInfoList != null)
                        mScannerInfoList.add(activeScanner);

                    /* notify dev list delegates */
                    if (appStateManager.getDevListDelegates() != null) {
                        for (IScannerAppEngineDevListDelegate delegate : appStateManager.getDevListDelegates()) {
                            if (delegate != null) {
                                result = delegate.scannersListHasBeenUpdated();
                                if (result) {
                                    /*
                                     DeList delegates should NOT display any UI alerts,
                                     so from UI notification side the event is not processed
                                     */
                                    notificaton_processed = false;
                                    resetVirtualTetherHostConfigurations();
                                }
                            }
                        }
                    }

                    //TODO - Showing notifications in foreground and background mode

                    if (appStateManager.getAppSettings().isNotificationActiveEnabled() && !notificaton_processed && !appStateManager.getAppSettings().isVirtualTetherEventOccurred()) {
                        StringBuilder notification_Msg = new StringBuilder();
                        if (!found) {
                            notification_Msg.append(activeScanner.getScannerName()).append(" has appeared and connected");

                        } else {
                            notification_Msg.append(activeScanner.getScannerName()).append(" has connected");

                        }
                        if (isInBackgroundMode(getApplicationContext())) {
                            Intent intent = new Intent();
                            intent.setAction(Constants.ACTION_SCANNER_CONNECTED);
                            intent.putExtra(Constants.NOTIFICATIONS_TEXT, notification_Msg.toString());
                            intent.putExtra(Constants.NOTIFICATIONS_TYPE, Constants.SESSION_ESTABLISHED);
                            sendOrderedBroadcast(intent, null);
                        } else {
                            Toast.makeText(getApplicationContext(), notification_Msg.toString(), Toast.LENGTH_SHORT).show();
                        }
                    }
                    break;
                case Constants.SESSION_TERMINATED:
                    int terminatedScannerId = (Integer) msg.obj;
                    String terminatedScannerName = "";
                    notificaton_processed = false;
                    result = false;

                    /* notify connections delegates */
                    for (IScannerAppEngineDevConnectionsDelegate delegate : mDevConnDelegates) {
                        if (delegate != null) {
                            result = delegate.scannerHasDisconnected(terminatedScannerId);
                            if (result) {
                            /*
                             DevConnections delegates should NOT display any UI alerts,
                             so from UI notification side the event is not processed
                             */
                                notificaton_processed = false;
                            }
                        }
                    }

                    DCSScannerInfo scannerInfo = getScannerByID(terminatedScannerId);
                    mOfflineScannerInfoList.add(scannerInfo);
                    if (scannerInfo != null) {
                        terminatedScannerName = scannerInfo.getScannerName();
                        ScannersActivity.curAvailableScanner = null;
                    }
                    updateScannersList();

                    /* notify dev list delegates */
                    for (IScannerAppEngineDevListDelegate delegate : appStateManager.getDevListDelegates()) {
                        if (delegate != null) {
                            result = delegate.scannersListHasBeenUpdated();
                            if (result) {
                                /*
                                 DeList delegates should NOT display any UI alerts,
                                 so from UI notification side the event is not processed
                                 */
                                notificaton_processed = false;
                            }
                        }
                    }

                    if (appStateManager.getAppSettings().isNotificationActiveEnabled() && !notificaton_processed && !virtualTetherEnable  && !appStateManager.getAppSettings().isVirtualTetherEventOccurred()) {
                        if (isInBackgroundMode(getApplicationContext())) {
                            Intent intent = new Intent();
                            intent.setAction(Constants.ACTION_SCANNER_DISCONNECTED);
                            intent.putExtra(Constants.NOTIFICATIONS_TEXT, terminatedScannerName + " has disconnected");
                            intent.putExtra(Constants.NOTIFICATIONS_TYPE, Constants.SESSION_TERMINATED);
                            sendOrderedBroadcast(intent, null);
                        } else {
                            Toast.makeText(getApplicationContext(), terminatedScannerName + " has disconnected", Toast.LENGTH_SHORT).show();
                        }
                    }
                    break;

                case Constants.SCANNER_APPEARED:

                case Constants.AUX_SCANNER_CONNECTED:
                    notificaton_processed = false;
                    result = false;
                    DCSScannerInfo availableScanner = (DCSScannerInfo) msg.obj;

                    //only on appeared
                    if(msg.what==Constants.SCANNER_APPEARED){
                        scannerHasAppearedOnStart(availableScanner);
                        if(availableScanner.getConnectionType() == DCSSDK_CONNTYPE_USB_SNAPI ||
                                availableScanner.getConnectionType() == DCSSDK_CONNTYPE_USB_CDC) {
                            connect(availableScanner.getScannerID());
                        }
                    }

                    /* notify connections delegates */
                    for (IScannerAppEngineDevConnectionsDelegate delegate : mDevConnDelegates) {
                        if (delegate != null) {
                            result = delegate.scannerHasAppeared(availableScanner.getScannerID());
                            if (result) {
                            /*
                             DevConnections delegates should NOT display any UI alerts,
                             so from UI notification side the event is not processed
                             */
                                notificaton_processed = false;
                            }
                        }
                    }

                    /* update dev list */
                    for (DCSScannerInfo ex_info : mScannerInfoList) {
                        if (ex_info.getScannerID() == availableScanner.getScannerID()) {
                            mScannerInfoList.remove(ex_info);
                            break;
                        }
                    }

                    mScannerInfoList.add(availableScanner);

                    /* notify dev list delegates */
                    for (IScannerAppEngineDevListDelegate delegate : appStateManager.getDevListDelegates()) {
                        if (delegate != null) {
                            result = delegate.scannersListHasBeenUpdated();
                            if (result) {
                            /*
                             DeList delegates should NOT display any UI alerts,
                             so from UI notification side the event is not processed
                             */

                                notificaton_processed = false;
                            }
                        }
                    }

                    //TODO - Showing notifications in foreground and background mode

                    if (appStateManager.getAppSettings().isNotificationAvailableEnabled() && !notificaton_processed && !found && !appStateManager.getAppSettings().isVirtualTetherEventOccurred() && !virtualTetherEnable ) {
                        if (isInBackgroundMode(getApplicationContext())) {
                            Intent intent = new Intent();
                            intent.setAction(Constants.ACTION_SCANNER_CONNECTED);
                            intent.putExtra(Constants.NOTIFICATIONS_TEXT, availableScanner.getScannerName() + " has appeared");
                            intent.putExtra(Constants.NOTIFICATIONS_TYPE, Constants.SCANNER_APPEARED);
                            sendOrderedBroadcast(intent, null);
                        } else {
                            Toast.makeText(getApplicationContext(), availableScanner.getScannerName() + " has connected", Toast.LENGTH_SHORT).show();
                        }
                    }
                    break;
                case Constants.SCANNER_DISAPPEARED:
                    notificaton_processed = false;
                    result = false;
                    int disappearedScannerId = (Integer) msg.obj;
                    String disappearedScannerName = "";
                    /* notify connections delegates */
                    for (IScannerAppEngineDevConnectionsDelegate delegate : mDevConnDelegates) {
                        if (delegate != null) {
                            result = delegate.scannerHasDisappeared(disappearedScannerId);
                            if (result) {
                            /*
                             DevConnections delegates should NOT display any UI alerts,
                             so from UI notification side the event is not processed
                             */
                                notificaton_processed = false;
                            }
                        }
                    }

                    /* update dev list */
                    found = false;
                    for (DCSScannerInfo ex_info : mScannerInfoList) {
                        if (ex_info.getScannerID() == disappearedScannerId) {
                            /* find scanner with ID in dev list */
                            mScannerInfoList.remove(ex_info);
                            disappearedScannerName = ex_info.getScannerName();
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        for (DCSScannerInfo off_info : mOfflineScannerInfoList) {
                            if (off_info != null && off_info.getScannerID() == disappearedScannerId) {
                                disappearedScannerName = off_info.getScannerName();
                                break;
                            }
                        }
                        logAsMessage(TYPE_DEBUG, TAG, "ScannerAppEngine:dcssdkEventScannerDisappeared: scanner is not in list");
                    }

                    /* notify dev list delegates */
                    for (IScannerAppEngineDevListDelegate delegate : appStateManager.getDevListDelegates()) {
                        if (delegate != null) {
                            result = delegate.scannersListHasBeenUpdated();
                            if (result) {
                            /*
                             DeList delegates should NOT display any UI alerts,
                             so from UI notification side the event is not processed
                             */
                                notificaton_processed = false;
                            }
                        }
                    }

                    //TODO - Showing notifications in foreground and background mode
                    if (appStateManager.getAppSettings().isNotificationAvailableEnabled() && !notificaton_processed && !found && !virtualTetherEnable && !appStateManager.getAppSettings().isVirtualTetherEventOccurred()) {
                        StringBuilder notification_Msg = new StringBuilder();
                        notification_Msg.append(disappearedScannerName).append(" has disappeared");
                        if (isInBackgroundMode(getApplicationContext())) {
                            Intent intent = new Intent();
                            intent.setAction(Constants.ACTION_SCANNER_CONNECTED);
                            intent.putExtra(Constants.NOTIFICATIONS_TEXT, notification_Msg.toString());
                            intent.putExtra(Constants.NOTIFICATIONS_TYPE, Constants.SCANNER_DISAPPEARED);
                            sendOrderedBroadcast(intent, null);
                        } else {
                            Toast.makeText(getApplicationContext(), notification_Msg.toString(), Toast.LENGTH_SHORT).show();
                        }

                    }

                    if ((ScannersActivity.curAvailableScanner != null) && (disappearedScannerId == ScannersActivity.curAvailableScanner.getScannerId())) {
                        ScannersActivity.curAvailableScanner = null;
                    }
                    break;
                case Constants.CONFIG_UPDATE_EVENT:
                    logAsMessage(TYPE_DEBUG, TAG, "CONFIGURATION_UPDATE_EVENT Received. Client count = " + mDevEventsDelegates.size());
                    ConfigurationUpdateEvent configurationUpdateEvent = (ConfigurationUpdateEvent) msg.obj;
                    for (IScannerAppEngineDevEventsDelegate delegate : mDevEventsDelegates) {
                        if (delegate != null) {
                            logAsMessage(TYPE_DEBUG, TAG, "Show CONFIGURATION_UPDATE_EVENT Received");
                            delegate.scannerConfigurationUpdateEvent(configurationUpdateEvent);
                        }
                    }
                    break;
                default: break;
            }
        }
    };

    /**
     * call on scanner appeared on start.
     * this can be override in child activities
     * @param appearedScanner scanner information received when the device appears
     */
    public void scannerHasAppearedOnStart(DCSScannerInfo appearedScanner){
        Log.e(TAG, appearedScanner.getScannerName()+"is appeared");
    }

    /**
     * call on scanner connection established
     * this can be override in child activities
     */
    public void scannerHasConnectionEstablished(){
        //MARK: Call on Scanner Connection established, this can be override in child activities
    }

}
