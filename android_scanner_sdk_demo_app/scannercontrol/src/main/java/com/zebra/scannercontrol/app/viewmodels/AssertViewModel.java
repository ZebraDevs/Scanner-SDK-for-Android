package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_CONFIG_NAME;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_DOM;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_FW_VERSION;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_MODEL_NUMBER;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SERIAL_NUMBER;

import android.content.Intent;
import android.util.Log;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.helpers.Constants;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;

public class AssertViewModel extends ViewModel {
    private static final String TAG = AssertViewModel.class.getSimpleName();

    private int scannerId = -1;
    @Nullable
    private String scannerName;
    @Nullable
    private String modelNumber;
    @Nullable
    private String serialNumber;
    @Nullable
    private String firmwareVersion;
    @Nullable
    private String configurationName;
    @Nullable
    private String dateOfManufacture;

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        scannerId = intent.getIntExtra(Constants.SCANNER_ID, -1);
        scannerName = intent.getStringExtra(Constants.SCANNER_NAME);
    }

    @NonNull
    public String createAssetInfoRequestXml() {
        return "<inArgs><scannerID>" + scannerId + " </scannerID><cmdArgs><arg-xml><attrib_list>"
                + RMD_ATTR_MODEL_NUMBER + ","
                + RMD_ATTR_SERIAL_NUMBER + ","
                + RMD_ATTR_FW_VERSION + ","
                + RMD_ATTR_CONFIG_NAME + ","
                + RMD_ATTR_DOM
                + "</attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    public void parseAssetInfo(@NonNull String xml) {
        try {
            Log.i(TAG, xml);
            int attrId = -1;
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
                        Log.i(TAG, "Name of the end tag: " + name);
                        if (text != null) {
                            if ("id".equals(name)) {
                                attrId = Integer.parseInt(text.trim());
                                Log.i(TAG, "ID tag found: ID: " + attrId);
                            } else if ("value".equals(name)) {
                                String attrVal = text.trim();
                                Log.i(TAG, "Value tag found: Value: " + attrVal);
                                updateAssetValue(attrId, attrVal);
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

    private void updateAssetValue(int attrId, @NonNull String attrVal) {
        if (RMD_ATTR_MODEL_NUMBER == attrId) {
            modelNumber = attrVal;
        } else if (RMD_ATTR_SERIAL_NUMBER == attrId) {
            serialNumber = attrVal;
        } else if (RMD_ATTR_FW_VERSION == attrId) {
            firmwareVersion = attrVal;
        } else if (RMD_ATTR_DOM == attrId) {
            dateOfManufacture = attrVal;
        } else if (RMD_ATTR_CONFIG_NAME == attrId) {
            configurationName = attrVal;
        }
    }

    public int getScannerId() {
        return scannerId;
    }

    @Nullable
    public String getScannerName() {
        return scannerName;
    }

    @Nullable
    public String getModelNumber() {
        return modelNumber;
    }

    @Nullable
    public String getSerialNumber() {
        return serialNumber;
    }

    @Nullable
    public String getFirmwareVersion() {
        return firmwareVersion;
    }

    @Nullable
    public String getConfigurationName() {
        return configurationName;
    }

    @Nullable
    public String getDateOfManufacture() {
        return dateOfManufacture;
    }
}

