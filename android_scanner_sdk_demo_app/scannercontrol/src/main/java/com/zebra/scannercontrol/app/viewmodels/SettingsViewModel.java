package com.zebra.scannercontrol.app.viewmodels;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.SDKHandler;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.SettingsUiState;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SettingsViewModel extends ViewModel {
    private static final int BARCODE_TYPE_SCAN_TO_CONNECT = 0;
    private static final String DEFAULT_SMS_DIR = "0";
    private static final String DEFAULT_BT_ADDRESS_LABEL = "Bluetooth Address";

    private SharedPreferences sharedPreferences;
    private final MutableLiveData<SettingsUiState> uiState = new MutableLiveData<>();
    private final MutableLiveData<Boolean> settingsChanged = new MutableLiveData<>(false);
    private final MutableLiveData<String> customSmsDirPath = new MutableLiveData<>(DEFAULT_SMS_DIR);
    private final MutableLiveData<String> bluetoothAddressLabel = new MutableLiveData<>(DEFAULT_BT_ADDRESS_LABEL);
    private final MutableLiveData<Boolean> showBluetoothAddress = new MutableLiveData<>(false);

    public void initialize(@NonNull Context context) {
        if (sharedPreferences == null) {
            this.sharedPreferences = context.getApplicationContext()
                    .getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
            loadSettings();
        }
    }

    public LiveData<SettingsUiState> getUiState() {
        return uiState;
    }

    public LiveData<Boolean> getSettingsChanged() {
        return settingsChanged;
    }

    public LiveData<String> getCustomSmsDirPath() {
        return customSmsDirPath;
    }

    public LiveData<String> getBluetoothAddressLabel() {
        return bluetoothAddressLabel;
    }

    public LiveData<Boolean> getShowBluetoothAddress() {
        return showBluetoothAddress;
    }

    public void loadSettings() {
        SettingsUiState state = new SettingsUiState(
                sharedPreferences.getBoolean(Constants.PREF_SCANNER_DETECTION, true),
                sharedPreferences.getBoolean(Constants.PREF_SCANNER_CONNECTION, false),
                sharedPreferences.getBoolean(Constants.PREF_SCANNER_AUTO_RECONNECT, true),
                sharedPreferences.getBoolean(Constants.PREF_SCANNER_DISCOVERY, true),
                sharedPreferences.getBoolean(Constants.PREF_NOTIFY_AVAILABLE, false),
                sharedPreferences.getBoolean(Constants.PREF_NOTIFY_ACTIVE, false),
                sharedPreferences.getBoolean(Constants.PREF_NOTIFY_BARCODE, false),
                sharedPreferences.getBoolean(Constants.PREF_PAIRING_BARCODE_CONFIG, true),
                sharedPreferences.getBoolean(Constants.PREF_SCANNER_CLASSIC_FILTER, false),
                SDKHandler.getBoolExceptionThrowEnable(),
                sharedPreferences.getBoolean(Constants.PREF_REMOVE_POPUP_PAIR_REQUEST, false),
                sharedPreferences.getInt(Constants.PREF_COMMUNICATION_PROTOCOL_TYPE, 0),
                sharedPreferences.getInt(Constants.LOG_FORMAT, 0),
                sharedPreferences.getString(Constants.PREF_BT_ADDRESS, ""),
                sharedPreferences.getString(Constants.CUSTOM_SMS_DIR, DEFAULT_SMS_DIR)
        );
        uiState.setValue(state);

        // Update other LiveData
        String customDir = sharedPreferences.getString(Constants.CUSTOM_SMS_DIR, DEFAULT_SMS_DIR);
        if (!DEFAULT_SMS_DIR.equals(customDir)) {
            customSmsDirPath.setValue(customDir);
        }

        String btAddress = sharedPreferences.getString(Constants.PREF_BT_ADDRESS, "");
        if (!Objects.equals(btAddress, "")) {
            bluetoothAddressLabel.setValue("Bluetooth Address ( " + btAddress + " ) ");
            showBluetoothAddress.setValue(true);
        } else {
            bluetoothAddressLabel.setValue(DEFAULT_BT_ADDRESS_LABEL);
            showBluetoothAddress.setValue(false);
        }

        checkIfSettingsChanged();
    }

    // ========== Save Operations ==========

    public void saveAutoDetection(boolean value) {
        sharedPreferences.edit().putBoolean(Constants.PREF_SCANNER_DETECTION, value).apply();
        checkIfSettingsChanged();
    }

    public void saveAutoConnection(boolean value) {
        sharedPreferences.edit().putBoolean(Constants.PREF_SCANNER_CONNECTION, value).apply();
        checkIfSettingsChanged();
    }

    public void saveAutoReconnect(boolean value, int currentScannerId) {
        sharedPreferences.edit().putBoolean(Constants.PREF_SCANNER_AUTO_RECONNECT, value).apply();
        if (AppStateManager.sdkHandler != null && currentScannerId != -1) {
            AppStateManager.sdkHandler.dcssdkEnableAutomaticSessionReestablishment(value, currentScannerId);
        }
        checkIfSettingsChanged();
    }

    public void saveScannerDiscovery(boolean value) {
        sharedPreferences.edit().putBoolean(Constants.PREF_SCANNER_DISCOVERY, value).apply();
        if (AppStateManager.sdkHandler != null) {
            AppStateManager.sdkHandler.dcssdkEnableBluetoothScannersDiscovery(value);
        }
        checkIfSettingsChanged();
    }

    public void saveNotifyAvailable(boolean value) {
        sharedPreferences.edit().putBoolean(Constants.PREF_NOTIFY_AVAILABLE, value).commit();
        checkIfSettingsChanged();
    }

    public void saveNotifyActive(boolean value) {
        sharedPreferences.edit().putBoolean(Constants.PREF_NOTIFY_ACTIVE, value).commit();
        checkIfSettingsChanged();
    }

    public void saveNotifyBarcode(boolean value) {
        sharedPreferences.edit().putBoolean(Constants.PREF_NOTIFY_BARCODE, value).commit();
        checkIfSettingsChanged();
    }

    public void saveSetFactoryDefaults(boolean value) {
        sharedPreferences.edit().putBoolean(Constants.PREF_PAIRING_BARCODE_CONFIG, value).commit();
        checkIfSettingsChanged();
    }

    public void saveClassicDeviceFiltration(boolean value) {
        sharedPreferences.edit().putBoolean(Constants.PREF_SCANNER_CLASSIC_FILTER, value).apply();
        if (AppStateManager.sdkHandler != null) {
            AppStateManager.sdkHandler.dcssdkEnableBluetoothClassicFiltration(value);
        }
        checkIfSettingsChanged();
    }

    public void saveThrowExceptions(boolean value) {
        sharedPreferences.edit().putBoolean(Constants.PREF_THROW_OR_LOG_EXCEPTIONS, value).apply();
        SDKHandler.setBoolExceptionThrowEnable(value);
        checkIfSettingsChanged();
    }

    public void savePairPopupRemove(boolean value) {
        sharedPreferences.edit().putBoolean(Constants.PREF_REMOVE_POPUP_PAIR_REQUEST, value).commit();
        if (AppStateManager.sdkHandler != null) {
            AppStateManager.sdkHandler.setBoolRemovePopupPairRequest(value);
        }
        checkIfSettingsChanged();
    }

    public void saveCommunicationProtocol(int value) {
        sharedPreferences.edit().putInt(Constants.PREF_COMMUNICATION_PROTOCOL_TYPE, value).commit();
        selectProtocolByItemIndex(value);
        checkIfSettingsChanged();
    }

    public void saveLogFormat(int value) {
        sharedPreferences.edit().putInt(Constants.LOG_FORMAT, value).commit();
        checkIfSettingsChanged();
    }

    public void saveCustomSmsDir(String path) {
        sharedPreferences.edit().putString(Constants.CUSTOM_SMS_DIR, path).apply();
        customSmsDirPath.setValue(path);
    }

    public void clearBluetoothAddress() {
        sharedPreferences.edit().putString(Constants.PREF_BT_ADDRESS, "").commit();
        if (AppStateManager.sdkHandler != null) {
            AppStateManager.sdkHandler.dcssdkClearBTAddress();
            AppStateManager.sdkHandler.dcssdkSetSTCEnabledState(false);
        }
        bluetoothAddressLabel.setValue(DEFAULT_BT_ADDRESS_LABEL);
        showBluetoothAddress.setValue(false);
    }

    public void addCustomFriendlyName(String friendlyName) {
        if (AppStateManager.sdkHandler != null) {
            AppStateManager.sdkHandler.dcssdkAddCustomFriendlyName(friendlyName);
        }
    }

    // ========== Utility Methods ==========

    @NonNull
    public List<String> getLogFormatOptions() {
        List<String> logFormatList = new ArrayList<>();
        logFormatList.add(Constants.XML);
        logFormatList.add(Constants.TXT);
        return logFormatList;
    }

    @NonNull
    public List<String> getProtocolOptions(int barcodeType) {
        List<String> protocolList = new ArrayList<>();
        if (barcodeType == BARCODE_TYPE_SCAN_TO_CONNECT) {
            protocolList.add("SSI over Bluetooth LE");
            protocolList.add("SSI over Bluetooth classic");
        }
        return protocolList;
    }

    @Nullable
    public String decodeSmsFolderPath(@Nullable Uri persistedUri) {
        if (persistedUri == null) {
            return null;
        }
        String[] split = persistedUri.toString().split("tree/");
        if (split.length < 2) {
            return null;
        }
        String fileLocation = split[1];
        try {
            String fileLocationDecoded = new URI(fileLocation).getPath();
            String smsFolderPathString = fileLocationDecoded.replace("primary:", "/");
            if (smsFolderPathString.contains("/storage/emulated/0")) {
                smsFolderPathString = smsFolderPathString.replace("/storage/emulated/0", "");
            }
            return smsFolderPathString;
        } catch (URISyntaxException e) {
            return null;
        }
    }

    public boolean isSmsFolderPathCompatible(@Nullable String smsFolderPathString) {
        return smsFolderPathString != null
                && (smsFolderPathString.contains("Documents") || smsFolderPathString.contains("Download"));
    }

    private void checkIfSettingsChanged() {
        boolean autoDetection = sharedPreferences.getBoolean(Constants.PREF_SCANNER_DETECTION, true);
        boolean availableScanner = sharedPreferences.getBoolean(Constants.PREF_NOTIFY_AVAILABLE, false);
        boolean activeScanner = sharedPreferences.getBoolean(Constants.PREF_NOTIFY_ACTIVE, false);
        boolean barcodeEvent = sharedPreferences.getBoolean(Constants.PREF_NOTIFY_BARCODE, false);
        boolean setDefaults = sharedPreferences.getBoolean(Constants.PREF_PAIRING_BARCODE_CONFIG, true);
        int logFormatIndex = sharedPreferences.getInt(Constants.LOG_FORMAT, 0);
        int protocolIndex = sharedPreferences.getInt(Constants.PREF_COMMUNICATION_PROTOCOL_TYPE, 0);

        boolean changed = settingsChangedFromDefaults(autoDetection, availableScanner,
                activeScanner, barcodeEvent, setDefaults, logFormatIndex, protocolIndex);
        settingsChanged.setValue(changed);
    }

    private boolean settingsChangedFromDefaults(boolean autoDetection,
                                               boolean availableScanner,
                                               boolean activeScanner,
                                               boolean barcodeEvent,
                                               boolean setDefaults,
                                               int logFormatIndex,
                                               int protocolIndex) {
        return !(autoDetection
                && !availableScanner
                && !activeScanner
                && !barcodeEvent
                && setDefaults
                && logFormatIndex == 0
                && protocolIndex == 0);
    }

    private void selectProtocolByItemIndex(int itemIndex) {
        DCSSDKDefs.DCSSDK_BT_PROTOCOL selectedProtocol;
        if (itemIndex == 0) {
            selectedProtocol = DCSSDKDefs.DCSSDK_BT_PROTOCOL.SSI_BT_LE;
        } else {
            selectedProtocol = DCSSDKDefs.DCSSDK_BT_PROTOCOL.SSI_BT_CRADLE_HOST;
        }
        if (AppStateManager.sdkHandler != null) {
            AppStateManager.sdkHandler.dcssdkSetCommunicationProtocol(selectedProtocol);
        }
    }

    public void resetToDefaults() {
        sharedPreferences.edit()
                .putBoolean(Constants.PREF_SCANNER_DETECTION, true)
                .putBoolean(Constants.PREF_SCANNER_DISCOVERY, true)
                .putBoolean(Constants.PREF_NOTIFY_AVAILABLE, false)
                .putBoolean(Constants.PREF_NOTIFY_ACTIVE, false)
                .putBoolean(Constants.PREF_NOTIFY_BARCODE, false)
                .putBoolean(Constants.PREF_PAIRING_BARCODE_CONFIG, true)
                .putInt(Constants.PREF_COMMUNICATION_PROTOCOL_TYPE, 0)
                .putInt(Constants.LOG_FORMAT, 0)
                .apply();
        loadSettings();
    }


    public boolean shouldFinishOnPause(boolean inBackgroundMode, boolean navigatingToChooseSmsDir) {
        return inBackgroundMode && !navigatingToChooseSmsDir;
    }
}

