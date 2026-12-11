package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_CONFIG_NAME;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_DOM;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_FW_VERSION;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_MODEL_NUMBER;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SERIAL_NUMBER;
import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.documentfile.provider.DocumentFile;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.ExecuteSmsUiState;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;

public class ExecuteSmsViewModel extends ViewModel {
    private static final String TAG = ExecuteSmsViewModel.class.getSimpleName();

    @NonNull
    private ExecuteSmsUiState uiState = new ExecuteSmsUiState(INVALID_SCANNER_ID, -1, null, null, null, null, null, null);

    public void loadScannerInfo(@Nullable Intent intent, @Nullable DCSScannerInfo currentConnectedScanner) {
        if (intent == null) {
            return;
        }
        ExecuteSmsUiState currentUiState = getUiState();
        uiState = currentUiState
                .withScannerId(intent.getIntExtra(Constants.SCANNER_ID, INVALID_SCANNER_ID))
                .withCommunicationMode(intent.getIntExtra(Constants.SCANNER_TYPE, -1))
                .withConnectionMode(resolveConnectionMode(currentConnectedScanner));
    }

    @NonNull
    public ExecuteSmsUiState getUiState() {
        return uiState;
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    public boolean hasValidScanner() {
        return getScannerId() != INVALID_SCANNER_ID;
    }

    @NonNull
    public String getConnectionMode() {
        String connectionMode = getUiState().getConnectionMode();
        return connectionMode != null ? connectionMode : "";
    }

    @NonNull
    public String buildFetchAssetInfoRequestXml() {
        return "<inArgs><scannerID>" + getScannerId() + " </scannerID><cmdArgs><arg-xml><attrib_list>"
                + RMD_ATTR_MODEL_NUMBER + ","
                + RMD_ATTR_SERIAL_NUMBER + ","
                + RMD_ATTR_FW_VERSION + ","
                + RMD_ATTR_CONFIG_NAME + ","
                + RMD_ATTR_DOM
                + "</attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    public void parseAssetInfoResponse(@NonNull String responseXml) {
        try {
            Log.i(TAG, responseXml);
            int attrId = -1;
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(new StringReader(responseXml));
            int event = parser.getEventType();
            String text = null;
            while (event != XmlPullParser.END_DOCUMENT) {
                String name = parser.getName();
                switch (event) {
                    case XmlPullParser.TEXT:
                        text = parser.getText();
                        break;
                    case XmlPullParser.END_TAG:
                        Log.i(TAG, "Name of the end tag: " + name);
                        if (text != null) {
                            if ("id".equals(name)) {
                                attrId = Integer.parseInt(text.trim());
                                Log.i(TAG, "ID tag found: ID: " + attrId);
                            } else if ("value".equals(name)) {
                                updateAssetValue(attrId, text.trim());
                            }
                        }
                        break;
                    default:
                        break;
                }
                event = parser.next();
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    public boolean isSmsPackageUri(@Nullable Uri smsPackageUri) {
        if (smsPackageUri == null || smsPackageUri.getPath() == null) {
            return false;
        }
        String path = smsPackageUri.getPath();
        return path.endsWith(".smspkg") || path.endsWith(".SMSPKG");
    }

    public boolean isHandlingIntent(@Nullable Intent intent) {
        return intent != null && intent.getBooleanExtra(Constants.IS_HANDLING_INTENT, false);
    }

    @Nullable
    public String getSmsPackageName(@NonNull Context context, @Nullable Uri persistentUri) {
        DocumentFile smsDirectory = persistentUri != null ? DocumentFile.fromTreeUri(context, persistentUri) : null;
        if (smsDirectory == null) {
            return null;
        }
        String smsPackageName = null;
        DocumentFile[] zebraSmsFiles = smsDirectory.listFiles();
        for (DocumentFile documentFile : zebraSmsFiles) {
            String fileName = documentFile.getName();
            if (fileName != null && fileName.toLowerCase().endsWith(".smspkg")) {
                smsPackageName = documentFile.getName();
            }
        }
        return smsPackageName;
    }

    @Nullable
    public Uri getSmsPackageUri(@NonNull Context context, @Nullable Uri persistentUri) {
        DocumentFile smsDirectory = persistentUri != null ? DocumentFile.fromTreeUri(context, persistentUri) : null;
        if (smsDirectory == null) {
            return null;
        }
        Uri smsPackageUri = null;
        DocumentFile[] zebraSmsFiles = smsDirectory.listFiles();
        for (DocumentFile documentFile : zebraSmsFiles) {
            String fileName = documentFile.getName();
            if (fileName != null && fileName.toLowerCase().endsWith(".smspkg")) {
                smsPackageUri = documentFile.getUri();
            }
        }
        return smsPackageUri;
    }

    @NonNull
    public String getTxtAssetDetails() {
        ExecuteSmsUiState currentUiState = getUiState();
        return "ID:" + currentUiState.getScannerId() + "; " +
                "Model:" + currentUiState.getModelNumber() + "; " +
                "SN" + currentUiState.getSerialNumber() + "; " +
                "DoM:" + currentUiState.getDom() + "; " +
                "Firmware:" + currentUiState.getCurrentFirmware() + "; " +
                "Config name:" + currentUiState.getConfigName() + "; " +
                "Protocol: " + getConnectionMode();
    }

    @NonNull
    public String getXmlAssetDetails() {
        ExecuteSmsUiState currentUiState = getUiState();
        return "\t\t<id>" + currentUiState.getScannerId() + "</id>\n" +
                "\t\t<sn>" + currentUiState.getSerialNumber() + "</sn>\n" +
                "\t\t<model>" + currentUiState.getModelNumber() + "</model>\n" +
                "\t\t<dom>" + currentUiState.getDom() + "</dom>\n" +
                "\t\t<firmware>" + currentUiState.getCurrentFirmware() + "</firmware>\n" +
                "\t\t<config_name>" + currentUiState.getConfigName() + "</config_name>\n" +
                "\t\t<protocol>" + getConnectionMode() + "</protocol>\n" +
                "\t</info>\n";
    }

    @NonNull
    public String createProgressLogData(int logFormat, @NonNull String timestamp, @NonNull String logMessage) {
        if (logFormat == 0) {
            return "\t<info>\n" +
                    "\t\t<date>" + timestamp + "</date>\n" +
                    "\t\t<message>" + logMessage + "</message>\n" +
                    getXmlAssetDetails() + "\n";
        }
        return timestamp + "SMS Package Execution Successful" + getTxtAssetDetails() + "\n";
    }

    @NonNull
    public String createEndLogData(int logFormat, @NonNull String timestamp, @NonNull String logMessage) {
        if (logFormat == 0) {
            return "\t<info>\n" +
                    "\t\t<date>" + timestamp + "</date>\n" +
                    "\t\t<message> " + logMessage + "</message>\n" +
                    getXmlAssetDetails() + "\n" +
                    "</sms_update>\n" +
                    "<end>SMS Completed Successfully</end>\n" +
                    "</sms>";
        }
        return timestamp + logMessage + "\n" +
                timestamp + " SMS Completed Successfully " + "\n";
    }

    @Nullable
    public String getModelNumber() {
        return getUiState().getModelNumber();
    }

    @Nullable
    public String getSerialNumber() {
        return getUiState().getSerialNumber();
    }

    @Nullable
    public String getDom() {
        return getUiState().getDom();
    }

    @Nullable
    public String getCurrentFirmware() {
        return getUiState().getCurrentFirmware();
    }

    @Nullable
    public String getConfigName() {
        return getUiState().getConfigName();
    }

    @NonNull
    private String resolveConnectionMode(@Nullable DCSScannerInfo currentConnectedScanner) {
        if (currentConnectedScanner == null) {
            return "";
        }
        if (currentConnectedScanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_INVALID) {
            return "INVALID";
        } else if (currentConnectedScanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_BT_NORMAL) {
            return "BT NORMAL";
        } else if (currentConnectedScanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_SNAPI) {
            return "USB SNAPI";
        } else if (currentConnectedScanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_BT_LE) {
            return "BT LE";
        } else if (currentConnectedScanner.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_CDC) {
            return "USB ODC";
        }
        return "";
    }

    private void updateAssetValue(int attrId, @NonNull String attrVal) {
        ExecuteSmsUiState currentUiState = getUiState();
        Log.i(TAG, "Value tag found: Value: " + attrVal);
        if (RMD_ATTR_MODEL_NUMBER == attrId) {
            uiState = currentUiState.withModelNumber(attrVal);
        } else if (RMD_ATTR_SERIAL_NUMBER == attrId) {
            uiState = currentUiState.withSerialNumber(attrVal);
        } else if (RMD_ATTR_FW_VERSION == attrId) {
            uiState = currentUiState.withCurrentFirmware(attrVal);
        } else if (RMD_ATTR_DOM == attrId) {
            uiState = currentUiState.withDom(attrVal);
        } else if (RMD_ATTR_CONFIG_NAME == attrId) {
            uiState = currentUiState.withConfigName(attrVal);
        }
    }
}

