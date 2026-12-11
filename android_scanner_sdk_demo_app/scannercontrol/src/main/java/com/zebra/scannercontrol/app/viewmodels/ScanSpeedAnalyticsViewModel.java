package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_GET_SLOWEST_DECODE_IMAGE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_RESET_SSA_FOR_SYMBOLOGY_TYPE;
import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;

import android.content.Intent;
import android.util.Log;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.model.SSASymbologyType;
import com.zebra.scannercontrol.app.models.ScanSpeedAnalyticsUiState;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ScanSpeedAnalyticsViewModel extends ViewModel {
    private static final String TAG = ScanSpeedAnalyticsViewModel.class.getSimpleName();
    private static final String NO_VALUE_TEXT = "-";
    private final String inXmlStartTag = "<inArgs><scannerID>";

    @Nullable
    private SSASymbologyType selectedSSASymbology;
    @NonNull
    private ScanSpeedAnalyticsUiState uiState = new ScanSpeedAnalyticsUiState(
            INVALID_SCANNER_ID,
            NO_VALUE_TEXT,
            NO_VALUE_TEXT,
            NO_VALUE_TEXT,
            "0",
            true,
            false,
            false,
            false,
            Arrays.asList(0, 0, 0, 0, 0, 0, 0, 0));

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        selectedSSASymbology = (SSASymbologyType) intent.getSerializableExtra(Constants.SYMBOLOGY_SSA_ENABLED);
        String barcodeTypeStr = selectedSSASymbology != null ? selectedSSASymbology.getSymbologyName() : NO_VALUE_TEXT;
        uiState = getUiState()
                .withScannerId(intent.getIntExtra(Constants.SCANNER_ID, INVALID_SCANNER_ID))
                .withBarcodeTypeDisplayName(barcodeTypeStr);
    }

    @NonNull
    public ScanSpeedAnalyticsUiState getUiState() {
        return uiState;
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    @NonNull
    public String getBarcodeTypeDisplayName() {
        return getUiState().getBarcodeTypeDisplayName();
    }

    public boolean canFetchSsa() {
        return getScannerId() != INVALID_SCANNER_ID && selectedSSASymbology != null;
    }

    public boolean isSsaDataRetrieved() {
        return getUiState().isSsaDataRetrieved();
    }

    public void setSsaDataRetrieved(boolean ssaDataRetrieved) {
        uiState = getUiState().withSsaDataRetrieved(ssaDataRetrieved);
    }

    public boolean hasNoSsaData() {
        return getUiState().isNoSsaData();
    }

    public boolean isImageReceived() {
        return getUiState().isImageReceived();
    }

    public void setImageReceived(boolean imageReceived) {
        uiState = getUiState().withImageReceived(imageReceived);
    }

    public boolean isImageSaved() {
        return getUiState().isImageSaved();
    }

    public void setImageSaved(boolean imageSaved) {
        uiState = getUiState().withImageSaved(imageSaved);
    }

    public void parseAttrsListXml(@NonNull String responseXml, @NonNull List<String> attrsOut) {
        try {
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
                        if ("attribute".equals(name) && text != null) {
                            attrsOut.add(text.trim());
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

    public void resetAnalyticsState() {
        uiState = getUiState()
                .withSsaDataRetrieved(false)
                .withImageReceived(false)
                .withImageSaved(false)
                .withNoSsaData(true)
                .withSlowestDecodeTimeValue(NO_VALUE_TEXT)
                .withSlowestDecodeDataValue(NO_VALUE_TEXT)
                .withTotalScansValue("0")
                .withHistogramValues(Arrays.asList(0, 0, 0, 0, 0, 0, 0, 0));
    }

    @NonNull
    public String buildFetchSsaXml() {
        SSASymbologyType symbology = selectedSSASymbology;
        if (symbology == null) {
            return "";
        }
        return inXmlStartTag + getScannerId() + " </scannerID><cmdArgs><arg-xml><attrib_list>"
                + symbology.getAttrIDScanSpeedHistogram() + ","
                + symbology.getAttrIDMaxDecodeTime() + ","
                + symbology.getAttrIDSlowestDecodeData() + ","
                + symbology.getAttrIDDecodeCount()
                + "</attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildSlowestDecodeImageXml() {
        SSASymbologyType symbology = selectedSSASymbology;
        if (symbology == null) {
            return "";
        }
        return inXmlStartTag + getScannerId() + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute>"
                + "<id>" + RMD_ATTR_VALUE_GET_SLOWEST_DECODE_IMAGE + "</id><datatype>W</datatype><value>"
                + symbology.getAttrIDDecodeCount() + "</value>"
                + "</attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildResetSsaXml() {
        SSASymbologyType symbology = selectedSSASymbology;
        if (symbology == null) {
            return "";
        }
        return inXmlStartTag + getScannerId() + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute><id>"
                + RMD_ATTR_VALUE_RESET_SSA_FOR_SYMBOLOGY_TYPE + "</id><datatype>W</datatype><value>"
                + symbology.getAttrIDDecodeCount() + "</value></attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    public void parseSsaValuesXml(@NonNull String responseXml) {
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
                        if ("id".equals(name) && text != null) {
                            attrId = Integer.parseInt(text.trim());
                            Log.i(TAG, "ID tag found: ID: " + attrId);
                        } else if ("value".equals(name) && text != null) {
                            handleSsaAttributeValue(attrId, text.trim());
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

    private void handleSsaAttributeValue(int attrId, @NonNull String attrVal) {
        Log.i(TAG, "Value tag found: Value: " + attrVal);
        if (selectedSSASymbology != null && selectedSSASymbology.getAttrIDMaxDecodeTime() != null
                && selectedSSASymbology.getAttrIDMaxDecodeTime() == attrId) {
            uiState = getUiState().withSlowestDecodeTimeValue(attrVal);
        } else if (selectedSSASymbology != null && selectedSSASymbology.getAttrIDSlowestDecodeData() != null
                && selectedSSASymbology.getAttrIDSlowestDecodeData() == attrId) {
            uiState = getUiState().withSlowestDecodeDataValue(hexStringToString(attrVal));
        } else if (selectedSSASymbology != null && selectedSSASymbology.getAttrIDDecodeCount() != null
                && selectedSSASymbology.getAttrIDDecodeCount() == attrId) {
            updateTotalScans(attrVal);
        } else if (selectedSSASymbology != null && selectedSSASymbology.getAttrIDScanSpeedHistogram() != null
                && selectedSSASymbology.getAttrIDScanSpeedHistogram() == attrId) {
            List<Integer> histogramData = getHistogramDataArray(attrVal);
            if (histogramData != null) {
                uiState = getUiState().withHistogramValues(histogramData);
            }
        }
    }

    private void updateTotalScans(@NonNull String attrVal) {
        try {
            if (Integer.parseInt(attrVal) > 0) {
                uiState = getUiState().withNoSsaData(false).withTotalScansValue(attrVal);
            } else {
                uiState = getUiState().withNoSsaData(true);
            }
        } catch (Exception ex) {
            uiState = getUiState().withNoSsaData(true);
        }
    }

    @Nullable
    public List<Integer> getHistogramDataArray(@Nullable String hexString) {
        try {
            String[] splitValues;
            byte[] histogramValue = new byte[4];
            int counter = 0;
            List<byte[]> histogramValues = new ArrayList<>();

            if (hexString != null && hexString.contains(" ")) {
                splitValues = hexString.split(" ");
            } else {
                return null;
            }

            if (splitValues.length % 4 != 0) {
                return null;
            }

            for (String item : splitValues) {
                histogramValue[counter] = (byte) ((Character.digit(item.charAt(2), 16) << 4) + Character.digit(item.charAt(3), 16));
                counter++;
                if (counter == 4) {
                    counter = 0;
                    histogramValues.add(histogramValue.clone());
                }
            }

            List<Integer> decimalValues = new ArrayList<>();
            for (byte[] item : histogramValues) {
                decimalValues.add(byteArrayToInt(item));
            }
            return decimalValues;
        } catch (Exception ex) {
            return null;
        }
    }

    @NonNull
    public String createImageFileName(@Nullable String scannerName) {
        StringBuilder retFileName = new StringBuilder("Slowest_Image_");
        String symTypeName = getBarcodeTypeDisplayName();
        if (symTypeName.equals("EAN/JAN")) {
            symTypeName = "EAN-JAN";
        }
        retFileName.append(symTypeName).append("_");
        retFileName.append(scannerName).append("_");
        SimpleDateFormat format = new SimpleDateFormat("yyyy.MM.dd_hh-mm-ss", Locale.US);
        String currDateTime = format.format(new Date());
        retFileName.append(currDateTime).append(".jpg");
        return retFileName.toString();
    }

    @NonNull
    public static String hexStringToString(@NonNull String s) {
        StringBuilder data = new StringBuilder();
        try {
            String[] splitList = s.split(" ");
            int len = splitList.length;
            if (len == 0) {
                return data.toString();
            }
            String dataLenStr = splitList[len - 1];
            char[] valPart = dataLenStr.substring(2).toCharArray();
            byte dataLen = (byte) ((Character.digit(valPart[0], 16) << 4)
                    + Character.digit(valPart[1], 16));

            for (int i = 0; i < dataLen; i++) {
                char tempByte;
                valPart = splitList[i].substring(2).toCharArray();
                tempByte = (char) ((Character.digit(valPart[0], 16) << 4)
                        + Character.digit(valPart[1], 16));

                data.append(getEscapeCode(tempByte));
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
        return data.toString();
    }

    @NonNull
    public static String getEscapeCode(char character) {
        switch (character) {
            case 0: return "<NUL>";
            case 1: return "<SOH>";
            case 2: return "<STX>";
            case 3: return "<ETX>";
            case 4: return "<EOT>";
            case 5: return "<ENQ>";
            case 6: return "<ACK>";
            case 7: return "<BEL>";
            case 8: return "<BS>";
            case 10: return "<LF>";
            case 11: return "<VT>";
            case 12: return "<IF>";
            case 13: return "<Enter>";
            case 14: return "<SO>";
            case 15: return "<SI>";
            case 16: return "<DLE>";
            case 17: return "<DC1>";
            case 18: return "<DC2>";
            case 19: return "<DC3>";
            case 20: return "<DC4>";
            case 21: return "<NAK>";
            case 22: return "<SYN>";
            case 23: return "<ETB>";
            case 24: return "<CAN>";
            case 25: return "<EM>";
            case 26: return "<SUB>";
            case 27: return "<ESC>";
            case 28: return "<FS>";
            case 29: return "<GS>";
            case 30: return "<RS>";
            case 31: return "<US>";
            default: return String.valueOf(character);
        }
    }

    public static int byteArrayToInt(@NonNull byte[] b) {
        return b[3] & 0xFF |
                (b[2] & 0xFF) << 8 |
                (b[1] & 0xFF) << 16 |
                (b[0] & 0xFF) << 24;
    }
}


