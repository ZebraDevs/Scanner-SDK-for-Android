package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;

import android.content.Intent;
import android.util.Log;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.VibrationFeedbackUiState;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;
import java.util.List;

public class VibrationFeedbackViewModel extends ViewModel {

    private static final String TAG = VibrationFeedbackViewModel.class.getSimpleName();
    private static final int PAGER_MOTOR_ATTRIBUTE_ID = 613;
    private static final int VIBRATION_DURATION_ATTRIBUTE_ID = 626;
    private static final int DEFAULT_VIBRATION_DURATION = 150;

    private static final String START_TAG = "<inArgs><scannerID>";
    private static final String MIDDLE_TAG = "</scannerID><cmdArgs><arg-xml><attrib_list>";
    private static final String END_TAG = "</attrib_list></arg-xml></cmdArgs></inArgs>";

    @NonNull
    private VibrationFeedbackUiState uiState = new VibrationFeedbackUiState(INVALID_SCANNER_ID,
            VibrationFeedbackUiState.defaultVibrationDurations());

    @NonNull
    public VibrationFeedbackUiState getUiState() {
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
    public List<Integer> getVibrationDurations() {
        return getUiState().getVibrationDurations();
    }

    public int getVibrationDurationCount() {
        return getVibrationDurations().size();
    }

    public int getDurationValueAt(int index) {
        return getVibrationDurations().get(index);
    }

    public int getVibrationDurationIndex(int vibrationDuration) {
        List<Integer> durations = getVibrationDurations();
        for (int i = 0; i < durations.size(); i++) {
            if (durations.get(i).equals(vibrationDuration)) {
                return i;
            }
        }
        return 0;
    }

    @NonNull
    public String buildPagerMotorAttributeRequestXml() {
        return START_TAG + getScannerId()
                + MIDDLE_TAG + PAGER_MOTOR_ATTRIBUTE_ID
                + END_TAG;
    }

    public boolean isPagerMotorPresent(@NonNull StringBuilder outXml) {
        return outXml.toString().contains("<id>" + PAGER_MOTOR_ATTRIBUTE_ID + "</id>");
    }

    @NonNull
    public String buildVibrationStatusGetRequestXml() {
        return START_TAG + getScannerId()
                + MIDDLE_TAG + PAGER_MOTOR_ATTRIBUTE_ID
                + END_TAG;
    }

    @NonNull
    public String buildVibrationStatusSetRequestXml(boolean isChecked) {
        return START_TAG + getScannerId()
                + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute><id>"
                + PAGER_MOTOR_ATTRIBUTE_ID
                + "</id><datatype>F</datatype><value>" + isChecked
                + "</value></attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildVibrationDurationGetRequestXml() {
        return START_TAG + getScannerId()
                + MIDDLE_TAG + VIBRATION_DURATION_ATTRIBUTE_ID
                + END_TAG;
    }

    @NonNull
    public String buildVibrationDurationSetRequestXml(int durationValue) {
        return START_TAG + getScannerId()
                + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute><id>"
                + VIBRATION_DURATION_ATTRIBUTE_ID
                + "</id><datatype>B</datatype><value>" + durationValue
                + "</value></attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildVibrateScannerRequestXml() {
        return START_TAG + getScannerId() + "</scannerID></inArgs>";
    }

    public boolean parseVibrationStatus(@NonNull StringBuilder outXml) {
        boolean attrVal = false;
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
                            attrVal = Boolean.parseBoolean(text.trim());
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

    public int parseVibrationDuration(@NonNull StringBuilder outXml) {
        int attrVal = DEFAULT_VIBRATION_DURATION;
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
                            attrVal = Integer.parseInt(text.trim());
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
}