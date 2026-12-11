package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_CHARGE_CYCLES_CONSUMED;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_CHARGE_STATUS;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_CURRENT;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_DESIGN_CAPACITY;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_FIRMWARE_VERSION;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_FULL_CHARGE_CAP;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_MANUFACTURE_DATE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_MODEL_NUMBER;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_REMAINING_CAP;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_REMAINING_TIME_TO_COMPLETE_CHARGING;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_SERIAL_NUMBER;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_STATE_OF_CHARGE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_STATE_OF_HEALTH_METER;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_TEMP_HIGHEST;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_TEMP_LOWEST;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_TEMP_PRESENT;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BAT_VOLTAGE;

import android.content.Intent;
import android.util.Log;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.helpers.Constants;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;
import java.util.ArrayList;

public class BatteryStatisticsViewModel extends ViewModel {
    private static final String TAG = BatteryStatisticsViewModel.class.getSimpleName();
    private static final String BATTERY_ATTRIBUTE_ID = "30018";

    private int scannerId = -1;
    @Nullable
    private String scannerName;
    @NonNull
    private final ArrayList<String> availableAttributeIds = new ArrayList<>();

    @Nullable private String manufactureDate;
    @Nullable private String serialNumber;
    @Nullable private String modelNumber;
    @Nullable private String firmwareVersion;
    @Nullable private String designCapacity;
    @Nullable private String stateOfHealth;
    @Nullable private String chargeCyclesConsumed;
    @Nullable private String fullChargeCapacity;
    @Nullable private String stateOfCharge;
    @Nullable private String remainingCapacity;
    @Nullable private String chargeStatus;
    @Nullable private String remainingTimeToCompleteCharging;
    @Nullable private String voltage;
    @Nullable private String current;
    @Nullable private String presentTemperature;
    @Nullable private String highestTemperature;
    @Nullable private String lowestTemperature;

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        scannerId = intent.getIntExtra(Constants.SCANNER_ID, -1);
        scannerName = intent.getStringExtra(Constants.SCANNER_NAME);
    }

    public int getScannerId() {
        return scannerId;
    }

    @Nullable
    public String getScannerName() {
        return scannerName;
    }

    @NonNull
    public String buildBatteryStatsRequestXml() {
        return "<inArgs><scannerID>" + scannerId + " </scannerID><cmdArgs><arg-xml><attrib_list>"
                + RMD_ATTR_BAT_MANUFACTURE_DATE + ","
                + RMD_ATTR_BAT_SERIAL_NUMBER + ","
                + RMD_ATTR_BAT_MODEL_NUMBER + ","
                + RMD_ATTR_BAT_FIRMWARE_VERSION + ","
                + RMD_ATTR_BAT_DESIGN_CAPACITY + ","
                + RMD_ATTR_BAT_STATE_OF_HEALTH_METER + ","
                + RMD_ATTR_BAT_CHARGE_CYCLES_CONSUMED + ","
                + RMD_ATTR_BAT_FULL_CHARGE_CAP + ","
                + RMD_ATTR_BAT_STATE_OF_CHARGE + ","
                + RMD_ATTR_BAT_REMAINING_CAP + ","
                + RMD_ATTR_BAT_CHARGE_STATUS + ","
                + RMD_ATTR_BAT_REMAINING_TIME_TO_COMPLETE_CHARGING + ","
                + RMD_ATTR_BAT_VOLTAGE + ","
                + RMD_ATTR_BAT_CURRENT + ","
                + RMD_ATTR_BAT_TEMP_PRESENT + ","
                + RMD_ATTR_BAT_TEMP_HIGHEST + ","
                + RMD_ATTR_BAT_TEMP_LOWEST
                + "</attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    public void parseBatteryStats(@NonNull String xml) {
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
                        if ("id".equals(name)) {
                            if (text != null) {
                                attrId = Integer.parseInt(text.trim());
                            }
                            Log.i(TAG, "ID tag found: ID: " + attrId);
                        } else if ("value".equals(name) && text != null) {
                            String attrVal = text.trim();
                            Log.i(TAG, "Value tag found: Value: " + attrVal);
                            updateBatteryStat(attrId, attrVal);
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

    public void parseBatteryAvailability(@NonNull String xml) {
        availableAttributeIds.clear();
        try {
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
                        if ("attribute".equals(name)) {
                            availableAttributeIds.add(text != null ? text.trim() : null);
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

    public boolean isBatteryAvailable() {
        for (String attr : availableAttributeIds) {
            if (BATTERY_ATTRIBUTE_ID.equals(attr)) {
                return true;
            }
        }
        return false;
    }

    private void updateBatteryStat(int attrId, @NonNull String attrVal) {
        if (RMD_ATTR_BAT_MANUFACTURE_DATE == attrId) {
            manufactureDate = attrVal;
        } else if (RMD_ATTR_BAT_SERIAL_NUMBER == attrId) {
            serialNumber = attrVal;
        } else if (RMD_ATTR_BAT_MODEL_NUMBER == attrId) {
            modelNumber = attrVal;
        } else if (RMD_ATTR_BAT_FIRMWARE_VERSION == attrId) {
            firmwareVersion = attrVal;
        } else if (RMD_ATTR_BAT_DESIGN_CAPACITY == attrId) {
            designCapacity = attrVal + " mAh";
        } else if (RMD_ATTR_BAT_STATE_OF_HEALTH_METER == attrId) {
            stateOfHealth = attrVal + "%";
        } else if (RMD_ATTR_BAT_CHARGE_CYCLES_CONSUMED == attrId) {
            chargeCyclesConsumed = attrVal;
        } else if (RMD_ATTR_BAT_FULL_CHARGE_CAP == attrId) {
            fullChargeCapacity = attrVal + " mAh";
        } else if (RMD_ATTR_BAT_STATE_OF_CHARGE == attrId) {
            stateOfCharge = attrVal + "%";
        } else if (RMD_ATTR_BAT_REMAINING_CAP == attrId) {
            remainingCapacity = attrVal + " mAh";
        } else if (RMD_ATTR_BAT_CHARGE_STATUS == attrId) {
            chargeStatus = attrVal;
        } else if (RMD_ATTR_BAT_REMAINING_TIME_TO_COMPLETE_CHARGING == attrId) {
            remainingTimeToCompleteCharging = attrVal;
        } else if (RMD_ATTR_BAT_VOLTAGE == attrId) {
            voltage = attrVal;
        } else if (RMD_ATTR_BAT_CURRENT == attrId) {
            current = attrVal;
        } else if (RMD_ATTR_BAT_TEMP_PRESENT == attrId) {
            presentTemperature = getTempString(attrVal);
        } else if (RMD_ATTR_BAT_TEMP_HIGHEST == attrId) {
            highestTemperature = getTempString(attrVal);
        } else if (RMD_ATTR_BAT_TEMP_LOWEST == attrId) {
            lowestTemperature = getTempString(attrVal);
        }
    }

    @NonNull
    private String getTempString(@NonNull String attrVal) {
        int c = Integer.parseInt(attrVal);
        int f = ((c * 9) / 5) + 32;
        return f + "\u2109 / " + c + "\u2103";
    }

    @Nullable public String getManufactureDate() { return manufactureDate; }
    @Nullable public String getSerialNumber() { return serialNumber; }
    @Nullable public String getModelNumber() { return modelNumber; }
    @Nullable public String getFirmwareVersion() { return firmwareVersion; }
    @Nullable public String getDesignCapacity() { return designCapacity; }
    @Nullable public String getStateOfHealth() { return stateOfHealth; }
    @Nullable public String getChargeCyclesConsumed() { return chargeCyclesConsumed; }
    @Nullable public String getFullChargeCapacity() { return fullChargeCapacity; }
    @Nullable public String getStateOfCharge() { return stateOfCharge; }
    @Nullable public String getRemainingCapacity() { return remainingCapacity; }
    @Nullable public String getChargeStatus() { return chargeStatus; }
    @Nullable public String getRemainingTimeToCompleteCharging() { return remainingTimeToCompleteCharging; }
    @Nullable public String getVoltage() { return voltage; }
    @Nullable public String getCurrent() { return current; }
    @Nullable public String getPresentTemperature() { return presentTemperature; }
    @Nullable public String getHighestTemperature() { return highestTemperature; }
    @Nullable public String getLowestTemperature() { return lowestTemperature; }
}

