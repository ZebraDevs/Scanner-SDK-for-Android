package com.zebra.scannercontrol.app.viewmodels;

import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.models.HomeUiState;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;

public class HomeViewModel extends ViewModel {
    private static final String BLUETOOTH_ADDRESS_VALIDATOR = "^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$";
    private static final int BLE_PERMISSIONS_SDK_S = 31;
    private static final int BLE_PERMISSIONS_SDK_TIRAMISU = 33;

    @NonNull
    public String[] getRequiredPermissionsForSdk(int sdkInt,
                                                 @NonNull String[] blePermissions,
                                                 @NonNull String[] android12BlePermissions,
                                                 @NonNull String[] android13BlePermissions) {
        if (sdkInt >= BLE_PERMISSIONS_SDK_TIRAMISU) {
            return android13BlePermissions;
        }
        if (sdkInt >= BLE_PERMISSIONS_SDK_S) {
            return android12BlePermissions;
        }
        return blePermissions;
    }

    @NonNull
    public HomeUiState createHomeUiState(int barcode,
                                         boolean setDefaults,
                                         int protocolInt,
                                         boolean bluetoothEnabled,
                                         boolean shouldShowLaunchInstructionsDialog) {
        String barcodeTypeText = "";
        String scannerConfigurationText = "";
        String protocolDescription = "SSI over Bluetooth LE";
        DCSSDKDefs.DCSSDK_BT_PROTOCOL selectedProtocol = DCSSDKDefs.DCSSDK_BT_PROTOCOL.LEGACY_B;
        DCSSDKDefs.DCSSDK_BT_SCANNER_CONFIG selectedConfig = DCSSDKDefs.DCSSDK_BT_SCANNER_CONFIG.KEEP_CURRENT;

        if (barcode == 0) {
            barcodeTypeText = "STC Barcode ";
            switch (protocolInt) {
                case 0:
                    selectedProtocol = DCSSDKDefs.DCSSDK_BT_PROTOCOL.SSI_BT_LE;
                    protocolDescription = "Bluetooth LE";
                    break;
                case 1:
                    selectedProtocol = DCSSDKDefs.DCSSDK_BT_PROTOCOL.SSI_BT_CRADLE_HOST;
                    protocolDescription = "SSI over Classic Bluetooth";
                    break;
                default:
                    selectedProtocol = DCSSDKDefs.DCSSDK_BT_PROTOCOL.SSI_BT_LE;
                    break;
            }
            if (setDefaults) {
                selectedConfig = DCSSDKDefs.DCSSDK_BT_SCANNER_CONFIG.SET_FACTORY_DEFAULTS;
                scannerConfigurationText = "<i> Set Factory Defaults, Com Protocol = " + protocolDescription + "</i>";
            } else {
                scannerConfigurationText = "<i> Keep Current Settings, Com Protocol = " + protocolDescription + "</i>";
            }
        } else {
            barcodeTypeText = "Legacy Pairing ";
        }

        if (barcode == 0 && setDefaults && protocolInt == 0) {
            scannerConfigurationText = "<i> Factory Defaults Are Set, Com Protocol = " + protocolDescription + "</i>";
        }

        return new HomeUiState(
                barcodeTypeText,
                scannerConfigurationText,
                selectedProtocol,
                selectedConfig,
                shouldShowLaunchInstructionsDialog,
                !bluetoothEnabled);
    }

    @NonNull
    public BarcodeSize calculateBarcodeSize(int screenWidth, int orientation, double deviceScreenSize) {
        int width = screenWidth * 9 / 10;
        int height = width / 3;
        if (deviceScreenSize > 6) {
            if (orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE) {
                width = screenWidth / 2;
            } else {
                width = screenWidth * 2 / 3;
            }
            height = width / 3;
        }
        return new BarcodeSize(width, height);
    }

    public boolean isValidBluetoothAddress(@Nullable String text) {
        return text != null && !text.isEmpty() && text.matches(BLUETOOTH_ADDRESS_VALIDATOR);
    }

    public boolean shouldTreatScannerAsPagerMotorAvailable(@Nullable String scannerModel) {
        return scannerModel != null && scannerModel.startsWith("PL3300");
    }

    public int extractFirstValueFromXml(@NonNull String xml) throws Exception {
        XmlPullParser parser = Xml.newPullParser();
        parser.setInput(new StringReader(xml));
        int event = parser.getEventType();
        String text = null;
        while (event != XmlPullParser.END_DOCUMENT) {
            String name = parser.getName();
            switch (event) {
                case XmlPullParser.TEXT:
                    text = parser.getText();
                    break;
                case XmlPullParser.END_TAG:
                    if ("value".equals(name) && text != null) {
                        return Integer.parseInt(text.trim());
                    }
                    break;
                default:
                    break;
            }
            event = parser.next();
        }
        return 0;
    }

    public int mapBeeperVolumeAttributeToProgress(int beeperVolume) {
        if (beeperVolume == 0) {
            return 100;
        }
        if (beeperVolume == 1) {
            return 50;
        }
        return 0;
    }

    public boolean shouldShowLaunchInstructionsDialog(boolean firstRun, boolean dontShowMessage, boolean hasBluetoothDialog) {
        return firstRun && !dontShowMessage && !hasBluetoothDialog;
    }

    public static class BarcodeSize {
        private final int width;
        private final int height;

        public BarcodeSize(int width, int height) {
            this.width = width;
            this.height = height;
        }

        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }
    }
}

