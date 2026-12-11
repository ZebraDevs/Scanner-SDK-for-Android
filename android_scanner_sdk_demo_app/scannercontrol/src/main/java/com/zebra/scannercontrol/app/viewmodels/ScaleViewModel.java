package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;
import static com.zebra.scannercontrol.app.helpers.Constants.SCALE_STATUS_NON_STABLE_WEIGHT;
import static com.zebra.scannercontrol.app.helpers.Constants.SCALE_STATUS_SCALE_NOT_ENABLED;
import static com.zebra.scannercontrol.app.helpers.Constants.SCALE_STATUS_SCALE_NOT_READY;
import static com.zebra.scannercontrol.app.helpers.Constants.SCALE_STATUS_STABLE_NON_ZERO_WEIGHT;
import static com.zebra.scannercontrol.app.helpers.Constants.SCALE_STATUS_STABLE_WEIGHT_OVER_LIMIT;
import static com.zebra.scannercontrol.app.helpers.Constants.SCALE_STATUS_STABLE_WEIGHT_UNDER_ZERO;
import static com.zebra.scannercontrol.app.helpers.Constants.SCALE_STATUS_STABLE_ZERO_WEIGHT;
import static com.zebra.scannercontrol.app.helpers.Constants.WEIGHT_MODE_XML_ELEMENT;
import static com.zebra.scannercontrol.app.helpers.Constants.WEIGHT_XML_ELEMENT;

import android.content.Intent;
import android.util.Log;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.ScaleUiState;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.io.StringReader;

public class ScaleViewModel extends ViewModel {
    private static final int STATUS_SCALE_NOT_ENABLED = 0;
    private static final int STATUS_SCALE_NOT_READY = 1;
    private static final int STATUS_STABLE_WEIGHT_OVER_LIMIT = 2;
    private static final int STATUS_STABLE_WEIGHT_UNDER_ZERO = 3;
    private static final int STATUS_NON_STABLE_WEIGHT = 4;
    private static final int STATUS_STABLE_ZERO_WEIGHT = 5;
    private static final int STATUS_STABLE_NON_ZERO_WEIGHT = 6;
    private static final String XMLTAG_ARGXML = "<inArgs>";
    private static final String XMLTAG_SCANNER_ID = "<scannerID>";

    @NonNull
    private ScaleUiState uiState =
            new ScaleUiState(INVALID_SCANNER_ID, false, false, "", "", "");

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        uiState = getUiState()
                .withScannerId(intent.getIntExtra(Constants.SCANNER_ID, INVALID_SCANNER_ID))
                .withScaleAvailable(intent.getBooleanExtra(Constants.SCALE_STATUS, false));
    }

    @NonNull
    public ScaleUiState getUiState() {
        return uiState;
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    public boolean hasValidScannerId() {
        return getScannerId() > 0;
    }

    public boolean isScaleAvailable() {
        return getUiState().isScaleAvailable();
    }

    public void setLiveWeightEnabled(boolean enabled) {
        uiState = getUiState().withLiveWeightEnabled(enabled);
    }

    public boolean isLiveWeightEnabled() {
        return getUiState().isLiveWeightEnabled();
    }

    @NonNull
    public String buildScaleCommandXml() {
        return XMLTAG_ARGXML + XMLTAG_SCANNER_ID + getScannerId() + XMLTAG_SCANNER_ID + XMLTAG_ARGXML;
    }

    @Nullable
    public String getScaleStatusText(int status) {
        if (status == STATUS_SCALE_NOT_ENABLED) {
            return SCALE_STATUS_SCALE_NOT_ENABLED;
        } else if (status == STATUS_SCALE_NOT_READY) {
            return SCALE_STATUS_SCALE_NOT_READY;
        } else if (status == STATUS_STABLE_WEIGHT_OVER_LIMIT) {
            return SCALE_STATUS_STABLE_WEIGHT_OVER_LIMIT;
        } else if (status == STATUS_STABLE_WEIGHT_UNDER_ZERO) {
            return SCALE_STATUS_STABLE_WEIGHT_UNDER_ZERO;
        } else if (status == STATUS_NON_STABLE_WEIGHT) {
            return SCALE_STATUS_NON_STABLE_WEIGHT;
        } else if (status == STATUS_STABLE_ZERO_WEIGHT) {
            return SCALE_STATUS_STABLE_ZERO_WEIGHT;
        } else if (status == STATUS_STABLE_NON_ZERO_WEIGHT) {
            return SCALE_STATUS_STABLE_NON_ZERO_WEIGHT;
        }
        return null;
    }

    public void clearWeightState() {
        uiState = getUiState()
                .withWeightMeasured("")
                .withWeightUnit("")
                .withWeightStatus("");
    }

    public void parseWeightResponse(@NonNull String outXml, @NonNull String statusElementName, @NonNull String tag) throws IOException, XmlPullParserException {
        Log.i(tag, outXml);

        XmlPullParser parserForOutXml = Xml.newPullParser();
        parserForOutXml.setInput(new StringReader(outXml));
        int event = parserForOutXml.getEventType();
        String outXmlAttribute = null;
        while (event != XmlPullParser.END_DOCUMENT) {
            String outXmlElement = parserForOutXml.getName();
            switch (event) {
                case XmlPullParser.TEXT:
                    outXmlAttribute = parserForOutXml.getText();
                    break;
                case XmlPullParser.END_TAG:
                    Log.i(tag, "Name of the end tag: " + outXmlElement);
                    if (outXmlAttribute != null) {
                        if (WEIGHT_XML_ELEMENT.equals(outXmlElement)) {
                            uiState = getUiState().withWeightMeasured(outXmlAttribute.trim());
                            Log.i(tag, "Weight : " + outXmlAttribute.trim());
                        } else if (WEIGHT_MODE_XML_ELEMENT.equals(outXmlElement)) {
                            uiState = getUiState().withWeightUnit(outXmlAttribute.trim());
                            Log.i(tag, "Weight Mode : " + outXmlAttribute.trim());
                        } else if (statusElementName.equals(outXmlElement)) {
                            int status = Integer.parseInt(outXmlAttribute.trim());
                            String scaleStatus = getScaleStatusText(status);
                            uiState = getUiState().withWeightStatus(scaleStatus != null ? scaleStatus : "");
                            Log.i(tag, "status : " + status);
                        }
                    }
                    break;
                default:
                    break;
            }
            event = parserForOutXml.next();
        }
    }
}

