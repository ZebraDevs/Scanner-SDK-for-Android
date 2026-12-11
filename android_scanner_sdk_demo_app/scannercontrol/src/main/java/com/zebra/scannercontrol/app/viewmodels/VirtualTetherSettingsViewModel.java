package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.RMDAttributes.ACTION_COMMAND_VIRTUAL_TETHER_START_SIMULATION;
import static com.zebra.scannercontrol.RMDAttributes.ACTION_COMMAND_VIRTUAL_TETHER_STOP_SIMULATION;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_VIRTUAL_TETHER_ALARM_DISABLE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_VIRTUAL_TETHER_ALARM_ENABLE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VIRTUAL_TETHER_ALARM_STATUS;
import static com.zebra.scannercontrol.app.helpers.Constants.VIRTUAL_TETHER_SCANNER_ENABLE_VALUE;
import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;

import android.content.Intent;
import android.util.Log;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.VirtualTetherSettingsUiState;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;

public class VirtualTetherSettingsViewModel extends ViewModel {

    private static final String TAG = VirtualTetherSettingsViewModel.class.getSimpleName();

    @NonNull
    private VirtualTetherSettingsUiState uiState = new VirtualTetherSettingsUiState(INVALID_SCANNER_ID);

    @NonNull
    public VirtualTetherSettingsUiState getUiState() {
        return uiState;
    }

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        uiState = getUiState().withScannerId(intent.getIntExtra(Constants.SCANNER_ID, INVALID_SCANNER_ID));
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    @NonNull
    public String buildStartSimulationRequestXml() {
        return "<inArgs><scannerID>" + getScannerId()
                + "</scannerID><cmdArgs><arg-int>" + ACTION_COMMAND_VIRTUAL_TETHER_START_SIMULATION
                + "</arg-int></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildStopSimulationRequestXml() {
        return "<inArgs><scannerID>" + getScannerId()
                + "</scannerID><cmdArgs><arg-int>" + ACTION_COMMAND_VIRTUAL_TETHER_STOP_SIMULATION
                + "</arg-int></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildSetAttributeRequestXml(int attributeId, int attributeValue) {
        return "<inArgs><scannerID>" + getScannerId()
                + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute><id>" + attributeId
                + "</id><datatype>B</datatype><value>" + attributeValue
                + "</value></attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildEnableAlarmRequestXml() {
        return buildSetAttributeRequestXml(RMD_ATTR_VIRTUAL_TETHER_ALARM_STATUS,
                RMD_ATTR_VALUE_VIRTUAL_TETHER_ALARM_ENABLE);
    }

    @NonNull
    public String buildDisableAlarmRequestXml() {
        return buildSetAttributeRequestXml(RMD_ATTR_VIRTUAL_TETHER_ALARM_STATUS,
                RMD_ATTR_VALUE_VIRTUAL_TETHER_ALARM_DISABLE);
    }

    @NonNull
    public String buildGetVirtualTetherStatusRequestXml() {
        return "<inArgs><scannerID>" + getScannerId()
                + "</scannerID><cmdArgs><arg-xml><attrib_list>" + RMD_ATTR_VIRTUAL_TETHER_ALARM_STATUS
                + "</attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    public boolean parseVirtualTetherStatus(@NonNull StringBuilder outXml) {
        boolean attributeValue = false;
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
                        if (name.equals("value") && text != null) {
                            if (text.trim().equals(VIRTUAL_TETHER_SCANNER_ENABLE_VALUE))
                                attributeValue = true;
                            else
                                attributeValue = false;
                        }
                        break;
                }
                event = parser.next();
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
        return attributeValue;
    }
}