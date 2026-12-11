package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_CONFIG_NAME;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_DOM;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_FW_VERSION;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_MODEL_NUMBER;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SERIAL_NUMBER;
import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;

import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.FirmwareUpdateEvent;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.UpdateFirmwareUiState;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.FileInputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class UpdateFirmwareViewModel extends ViewModel {

    private static final String TAG = UpdateFirmwareViewModel.class.getSimpleName();
    private static final int INVALID_COMMUNICATION_MODE = -1;
    private static final int LED_PATTERN_ON_ACTION = 85;
    private static final int LED_PATTERN_OFF_ACTION = 90;
    private static final String UNSUPPORTED_PROVIDER_PREFIX = "content://com.android.providers";

    @NonNull
    private UpdateFirmwareUiState uiState = new UpdateFirmwareUiState(
            INVALID_SCANNER_ID,
            INVALID_COMMUNICATION_MODE,
            null,
            null,
            null,
            false,
            false,
            true,
            false,
            false,
            true,
            false,
            null);

    @NonNull
    public UpdateFirmwareUiState getUiState() {
        return uiState;
    }

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        UpdateFirmwareUiState currentUiState = getUiState();
        uiState = currentUiState
                .withScannerId(intent.getIntExtra(Constants.SCANNER_ID, INVALID_SCANNER_ID))
                .withCommunicationMode(intent.getIntExtra(Constants.SCANNER_TYPE, INVALID_COMMUNICATION_MODE))
                .withFwReboot(intent.getBooleanExtra(Constants.FW_REBOOT, false));
    }

    public void refreshFwRebootFromIntent(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        uiState = getUiState().withFwReboot(intent.getBooleanExtra(Constants.FW_REBOOT, false));
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    public int getCommunicationMode() {
        return getUiState().getCommunicationMode();
    }

    public boolean isFwReboot() {
        return getUiState().isFwReboot();
    }

    public boolean isWaitingForFwUpdateToComplete() {
        return getUiState().isWaitingForFwUpdateToComplete();
    }

    public void setWaitingForFwUpdateToComplete(boolean waiting) {
        uiState = getUiState().withWaitingForFwUpdateToComplete(waiting);
    }

    @Nullable
    public String getDocumentUriString() {
        return getUiState().getDocumentUriString();
    }

    public void setDocumentUriString(@Nullable String documentUriString) {
        uiState = getUiState().withDocumentUriString(documentUriString);
    }

    public boolean isUnsupportedProviderUri(@NonNull Uri documentUri) {
        return documentUri.toString().contains(UNSUPPORTED_PROVIDER_PREFIX);
    }

    public boolean isPlugInUri(@Nullable Uri firmwareUri) {
        if (firmwareUri == null || firmwareUri.getPath() == null) {
            return false;
        }
        String path = firmwareUri.getPath();
        return path.endsWith(".scnplg") || path.endsWith(".SCNPLG");
    }

    public boolean isDatUri(@Nullable Uri firmwareUri) {
        if (firmwareUri == null || firmwareUri.getPath() == null) {
            return false;
        }
        String path = firmwareUri.getPath();
        return path.endsWith(".dat") || path.endsWith(".DAT")
                || path.endsWith(".fcdat") || path.endsWith(".FCDAT");
    }

    public boolean isPlugInFile(@NonNull java.io.File plugInFile) {
        String absolute = plugInFile.getAbsolutePath();
        return absolute.endsWith(".SCNPLG") || absolute.endsWith(".scnplg");
    }

    public void onUnsupportedProviderSelected() {
        uiState = getUiState().withShowUpdateFirmwareLayout(false);
    }

    public void onPlugInLayoutVisible() {
        uiState = getUiState().withShowUpdateFirmwareLayout(true);
    }

    public void onPlugInLayoutHidden() {
        uiState = getUiState().withShowUpdateFirmwareLayout(false);
    }

    public void onSelectFirmwareRowVisible(boolean visible) {
        uiState = getUiState().withShowSelectFirmwareRow(visible);
    }

    public void onUpdateFirmwareRowVisible(boolean visible) {
        uiState = getUiState().withShowUpdateFirmwareRow(visible);
    }

    public void onUpdateFirmwareSuccess() {
        uiState = getUiState()
                .withShowUpdateFirmwareSuccessRow(true)
                .withShowUpdateFirmwareRow(false)
                .withShowSelectFirmwareRow(false);
    }

    public void setFwStatus(boolean visible, @Nullable String reason) {
        uiState = getUiState().withFwStatus(visible, reason);
    }

    public void setCurrentScannerFirmwareVersion(@Nullable String version) {
        uiState = getUiState().withCurrentScannerFirmwareVersion(version);
    }

    public void setCurrentScannerModelNumber(@Nullable String modelNumber) {
        uiState = getUiState().withCurrentScannerModelNumber(modelNumber);
    }

    @Nullable
    public String getCurrentScannerFirmwareVersion() {
        return getUiState().getCurrentScannerFirmwareVersion();
    }

    @Nullable
    public String getCurrentScannerModelNumber() {
        return getUiState().getCurrentScannerModelNumber();
    }

    @NonNull
    public String getMatchingFwName(@NonNull ArrayList<String> plugInFwNames, @NonNull String scannerFirmwareVersion) {
        String matchingFwName = "";
        for (String plugInFwName : plugInFwNames) {
            if (scannerFirmwareVersion.equals(plugInFwName)) {
                matchingFwName = plugInFwName;
                break;
            }
        }

        if (matchingFwName.equals("")) {
            for (String plugInFwName : plugInFwNames) {
                if (plugInFwName.length() > 3 && scannerFirmwareVersion.startsWith(plugInFwName.substring(0, 3))) {
                    matchingFwName = plugInFwName;
                    break;
                }
            }
        }

        return matchingFwName;
    }

    @NonNull
    public String formatToFirmwareVersionLine(@NonNull String plugInRev,
                                              @NonNull String plugInDate,
                                              @NonNull String plugInCombinedFwName,
                                              boolean afterFwUpdate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        Calendar cal = Calendar.getInstance();
        try {
            cal.setTime(dateFormat.parse(plugInDate));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        String month = String.valueOf(cal.get(Calendar.MONTH) + 1);
        if (month.length() == 1) {
            month = "0" + month;
        }
        String date = String.valueOf(cal.get(Calendar.DATE));
        if (date.length() == 1) {
            date = "0" + date;
        }
        String prefix = afterFwUpdate ? "Current: Release " : "To: Release ";
        return prefix + plugInRev + " - " + cal.get(Calendar.YEAR) + "." + month + "." + date
                + " (" + plugInCombinedFwName + ")";
    }

    @NonNull
    public String formatToFirmwareVersionLine(@NonNull String datFileName, boolean afterFwUpdate) {
        String resolvedFileName = datFileName;
        String filePath = Uri.parse(datFileName).getPath();
        if (datFileName.contains("%") && filePath != null) {
            resolvedFileName = filePath + "";
        }
        return (afterFwUpdate ? "Current: " : "To: ") + resolvedFileName;
    }

    @NonNull
    public String formatScannerFirmwareVersionLine(@NonNull String scannerFirmwareVersion, boolean afterFwUpdate) {
        if (afterFwUpdate) {
            return "";
        }
        return "From: " + scannerFirmwareVersion;
    }

    @NonNull
    public String resolvePlugInDisplayName(@NonNull String plugInName) {
        if (plugInName.contains("%")) {
            return Uri.parse(plugInName).getPath() + "";
        }
        return plugInName;
    }

    @NonNull
    public String buildFirmwareUpdateRequestXml(@NonNull String documentUri) {
        return "<inArgs><scannerID>" + getScannerId()
                + "</scannerID><cmdArgs><arg-string>" + documentUri
                + "</arg-string></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildAbortFirmwareUpdateRequestXml(int scannerId) {
        return "<inArgs><scannerID>" + scannerId + "</scannerID></inArgs>";
    }

    @NonNull
    public String buildStartNewFirmwareRequestXml(int scannerId) {
        return "<inArgs><scannerID>" + scannerId + "</scannerID></inArgs>";
    }

    @NonNull
    public String buildTurnOnLedPatternRequestXml() {
        return buildLedPatternRequestXml(LED_PATTERN_ON_ACTION);
    }

    @NonNull
    public String buildTurnOffLedPatternRequestXml() {
        return buildLedPatternRequestXml(LED_PATTERN_OFF_ACTION);
    }

    @NonNull
    private String buildLedPatternRequestXml(int action) {
        return "<inArgs><scannerID>" + getScannerId()
                + "</scannerID><cmdArgs><arg-int>" + action
                + "</arg-int></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildFirmwareVersionRequestXml() {
        String inXml = "<inArgs><scannerID>" + getScannerId() + " </scannerID><cmdArgs><arg-xml><attrib_list>";
        inXml += RMD_ATTR_MODEL_NUMBER;
        inXml += ",";
        inXml += RMD_ATTR_SERIAL_NUMBER;
        inXml += ",";
        inXml += RMD_ATTR_FW_VERSION;
        inXml += ",";
        inXml += RMD_ATTR_CONFIG_NAME;
        inXml += ",";
        inXml += RMD_ATTR_DOM;
        inXml += "</attrib_list></arg-xml></cmdArgs></inArgs>";
        return inXml;
    }

    @NonNull
    public String buildFirmwareVersionAttributeRequestXml(int scannerId) {
        return "<inArgs><scannerID>" + scannerId
                + "</scannerID><cmdArgs><arg-xml><attrib_list>20012</attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildModelNumberAttributeRequestXml(int scannerId) {
        return "<inArgs><scannerID>" + scannerId
                + "</scannerID><cmdArgs><arg-xml><attrib_list>533</attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    @NonNull
    public String resolveScannerFirmwareVersion(@NonNull StringBuilder outXml) {
        String firmwareVersion = parseSingleStringValue(outXml, RMD_ATTR_FW_VERSION);
        Log.i(TAG, "Scanner firmware version(2nd attempt): " + firmwareVersion);

        if (null != firmwareVersion && (firmwareVersion.isEmpty() || firmwareVersion.equals("0"))) {
            firmwareVersion = getCurrentScannerFirmwareVersion();
            Log.i(TAG, "Scanner firmware version taken from the 1st attempt: " + firmwareVersion);
        }

        return firmwareVersion == null ? "" : firmwareVersion;
    }

    @NonNull
    public String resolveScannerModelNumber(@NonNull StringBuilder outXml) {
        String modelNumber = parseSingleStringValue(outXml, RMD_ATTR_MODEL_NUMBER);
        if (null != modelNumber && (modelNumber.isEmpty() || modelNumber.equals(""))) {
            modelNumber = getCurrentScannerModelNumber();
        }
        return modelNumber == null ? "" : modelNumber;
    }

    @NonNull
    public String parseSingleStringValue(@NonNull StringBuilder outXml, int attributeId) {
        String attrVal = "";
        int attriId = 0;
        try {
            XmlPullParser parser = Xml.newPullParser();

            parser.setInput(new StringReader(outXml.toString()));
            int event = parser.getEventType();
            String text = null;
            while (event != XmlPullParser.END_DOCUMENT) {
                String name = parser.getName();
                switch (event) {
                    case XmlPullParser.START_TAG:
                        break;
                    case XmlPullParser.TEXT:
                        text = parser.getText();
                        break;

                    case XmlPullParser.END_TAG:

                        if (text != null) {
                            if (name.equals("id")) {
                                try {
                                    attriId = Integer.parseInt(text.trim());
                                } catch (NumberFormatException e) {
                                    Log.i(TAG, "Exception occurred : " + e.getMessage());
                                }
                            } else if (name.equals("value")) {

                                if (attriId == attributeId) {
                                    attrVal = text.trim();
                                }
                            }
                        }
                        break;
                }
                event = parser.next();
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
        return attrVal;
    }

    /**
     * Parses the response of a multi-attribute request and stores firmware version and model number.
     */
    public void parseAndStoreScannerInfo(@NonNull StringBuilder outXml) {
        try {
            Log.i(TAG, "Getting firmware info from the scanner");
            Log.i(TAG, outXml.toString());
            int attrId = -1;
            XmlPullParser parser = Xml.newPullParser();

            parser.setInput(new StringReader(outXml.toString()));
            int event = parser.getEventType();
            String text = null;
            while (event != XmlPullParser.END_DOCUMENT) {
                String name = parser.getName();
                switch (event) {
                    case XmlPullParser.START_TAG:
                        break;
                    case XmlPullParser.TEXT:
                        text = parser.getText();
                        break;

                    case XmlPullParser.END_TAG:
                        Log.i(TAG, "Name of the END_TAG: " + name);
                        if (text != null) {
                            if (name.equals("id")) {
                                attrId = Integer.parseInt(text.trim());
                                Log.i(TAG, "ID tag found: ID: " + attrId);
                            } else if (name.equals("value")) {
                                final String attrVal = text.trim();
                                Log.i(TAG, "Value tag found: Value: " + attrVal);
                                if (RMD_ATTR_FW_VERSION == attrId) {
                                    setCurrentScannerFirmwareVersion(attrVal);
                                    Log.i(TAG, "Scanner firmware version(1st attempt): " + attrVal);
                                }
                                if (RMD_ATTR_MODEL_NUMBER == attrId) {
                                    setCurrentScannerModelNumber(attrVal);
                                }
                            }
                        }
                        break;
                }
                event = parser.next();
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
    }

    @NonNull
    public ArrayList<String> getPlugInFwNames(@NonNull String metaDataFilePath) {
        ArrayList<String> plugInFwVersions = new ArrayList<>();
        try {
            XmlPullParserFactory xppf = XmlPullParserFactory.newInstance();
            XmlPullParser parser = xppf.newPullParser();
            InputStream input = new FileInputStream(metaDataFilePath);
            parser.setInput(input, null);

            int event = parser.getEventType();
            String text = null;
            while (event != XmlPullParser.END_DOCUMENT) {
                String name = parser.getName();
                switch (event) {
                    case XmlPullParser.START_TAG:
                        if (name.equals("combined-firmware")) {
                            plugInFwVersions.add(parser.getAttributeValue(null, "name").trim());
                        }
                        break;
                    case XmlPullParser.TEXT:
                        text = parser.getText().trim();
                        break;

                    case XmlPullParser.END_TAG:
                        if (name.equals("component")) {
                            if (text != null) {
                                plugInFwVersions.add(text.trim());
                            }
                        }
                        break;
                }
                event = parser.next();
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
        return plugInFwVersions;
    }

    @NonNull
    public String getPlugInDate(@NonNull String metaDataFilePath) {
        String plugInRev = "";
        try {
            XmlPullParserFactory xppf = XmlPullParserFactory.newInstance();
            XmlPullParser parser = xppf.newPullParser();
            InputStream input = new FileInputStream(metaDataFilePath);
            parser.setInput(input, null);

            int event = parser.getEventType();
            String text = null;
            while (event != XmlPullParser.END_DOCUMENT) {
                String name = parser.getName();
                switch (event) {
                    case XmlPullParser.START_TAG:
                        break;
                    case XmlPullParser.TEXT:
                        text = parser.getText();
                        break;

                    case XmlPullParser.END_TAG:
                        if (name.equals("release-date") && text != null) {
                            plugInRev = text.trim();
                        }
                        break;
                }
                event = parser.next();
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
        return plugInRev;
    }

    @NonNull
    public String getPlugInRev(@NonNull String metaDataFilePath) {
        String plugInRev = "";
        try {
            XmlPullParserFactory xppf = XmlPullParserFactory.newInstance();
            XmlPullParser parser = xppf.newPullParser();
            InputStream input = new FileInputStream(metaDataFilePath);
            parser.setInput(input, null);

            int event = parser.getEventType();
            String text = null;
            while (event != XmlPullParser.END_DOCUMENT) {
                String name = parser.getName();
                switch (event) {
                    case XmlPullParser.START_TAG:
                        break;
                    case XmlPullParser.TEXT:
                        text = parser.getText();
                        break;

                    case XmlPullParser.END_TAG:
                        if (name.equals("revision") && text != null) {
                            plugInRev = text.trim();
                        }
                        break;
                }
                event = parser.next();
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
        return plugInRev;
    }

    @NonNull
    public String getPlugInName(@NonNull String metaDataFilePath) {
        StringBuilder plugInName = new StringBuilder();
        try {
            XmlPullParserFactory xppf = XmlPullParserFactory.newInstance();
            XmlPullParser parser = xppf.newPullParser();
            InputStream input = new FileInputStream(metaDataFilePath);
            parser.setInput(input, null);

            int event = parser.getEventType();
            String text = null;
            while (event != XmlPullParser.END_DOCUMENT) {
                String name = parser.getName();
                switch (event) {
                    case XmlPullParser.START_TAG:
                        break;
                    case XmlPullParser.TEXT:
                        text = parser.getText();
                        break;

                    case XmlPullParser.END_TAG:
                        if (text != null) {
                            if (name.equals("family")) {
                                plugInName = new StringBuilder(text.trim());
                                plugInName.append("-");
                            }
                            if (name.equals("name")) {
                                plugInName.append(text.trim());
                            }
                        }
                        break;
                }
                event = parser.next();
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
        return plugInName.toString();
    }

    @NonNull
    public List<String> getSupportedModels(@NonNull String metaDataFileUri) {
        List<String> modelList = new ArrayList<>();
        try {
            XmlPullParserFactory xppf = XmlPullParserFactory.newInstance();
            XmlPullParser parser = xppf.newPullParser();
            InputStream input = new FileInputStream(metaDataFileUri);
            parser.setInput(input, null);

            int event = parser.getEventType();
            String text = null;
            while (event != XmlPullParser.END_DOCUMENT) {
                String name = parser.getName();
                switch (event) {
                    case XmlPullParser.START_TAG:
                        break;
                    case XmlPullParser.TEXT:
                        text = parser.getText();
                        break;

                    case XmlPullParser.END_TAG:
                        if (name.equals("model")) {
                            if (text != null) {
                                modelList.add(text.trim());
                            }
                        }
                        break;
                }
                event = parser.next();
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
        return modelList;
    }

    /**
     * Decides what view state should follow a firmware update event status.
     */
    public boolean shouldReportFirmwareUpdateFailure(@NonNull FirmwareUpdateEvent event) {
        return event.getStatus() != DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_FIRMWARE_UPDATE_ABORTED;
    }
}