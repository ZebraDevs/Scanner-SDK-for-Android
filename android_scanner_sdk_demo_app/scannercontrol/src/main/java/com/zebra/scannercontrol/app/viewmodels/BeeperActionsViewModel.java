package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_FAST_WARBLE_BEEP;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_HIGH_LOW_LOW_BEEP;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_LONG_BEEP_1;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_LONG_BEEP_2;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_LONG_BEEP_3;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_LONG_BEEP_4;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_LONG_BEEP_5;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_LOW_BEEP;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_LOW_HIGH_BEEP;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_SHORT_BEEP_1;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_SHORT_BEEP_2;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_SHORT_BEEP_3;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_SHORT_BEEP_4;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_HIGH_SHORT_BEEP_5;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_HIGH_BEEP;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_HIGH_LOW_BEEP;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_LONG_BEEP_1;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_LONG_BEEP_2;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_LONG_BEEP_3;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_LONG_BEEP_4;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_LONG_BEEP_5;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_SHORT_BEEP_1;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_SHORT_BEEP_2;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_SHORT_BEEP_3;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_SHORT_BEEP_4;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_LOW_SHORT_BEEP_5;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_ACTION_SLOW_WARBLE_BEEP;
import static com.zebra.scannercontrol.app.helpers.Constants.SCANNER_MODEL_CS4070;

import android.content.Intent;
import android.util.Log;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.BeeperActionsUiState;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BeeperActionsViewModel extends ViewModel {
    private static final String TAG = BeeperActionsViewModel.class.getSimpleName();
    private static final int BEEPER_VOLUME_ATTRIBUTE_ID = 140;
    private static final int DEFAULT_SELECTED_ACTION_INDEX = 26;

    public static final int SEEK_BAR_PROGRESS_MIN = 0;
    public static final int SEEK_BAR_PROGRESS_MEDIUM = 50;
    public static final int SEEK_BAR_PROGRESS_MAX = 100;
    public static final int BEEPER_VOLUME_LOW = 0;
    public static final int BEEPER_VOLUME_MEDIUM = 1;
    public static final int BEEPER_VOLUME_HIGH = 2;

    private static final List<Integer> BEEPER_ACTIONS = Collections.unmodifiableList(Arrays.asList(
            RMD_ATTR_VALUE_ACTION_HIGH_SHORT_BEEP_1,
            RMD_ATTR_VALUE_ACTION_HIGH_SHORT_BEEP_2,
            RMD_ATTR_VALUE_ACTION_HIGH_SHORT_BEEP_3,
            RMD_ATTR_VALUE_ACTION_HIGH_SHORT_BEEP_4,
            RMD_ATTR_VALUE_ACTION_HIGH_SHORT_BEEP_5,
            RMD_ATTR_VALUE_ACTION_LOW_SHORT_BEEP_1,
            RMD_ATTR_VALUE_ACTION_LOW_SHORT_BEEP_2,
            RMD_ATTR_VALUE_ACTION_LOW_SHORT_BEEP_3,
            RMD_ATTR_VALUE_ACTION_LOW_SHORT_BEEP_4,
            RMD_ATTR_VALUE_ACTION_LOW_SHORT_BEEP_5,
            RMD_ATTR_VALUE_ACTION_HIGH_LONG_BEEP_1,
            RMD_ATTR_VALUE_ACTION_HIGH_LONG_BEEP_2,
            RMD_ATTR_VALUE_ACTION_HIGH_LONG_BEEP_3,
            RMD_ATTR_VALUE_ACTION_HIGH_LONG_BEEP_4,
            RMD_ATTR_VALUE_ACTION_HIGH_LONG_BEEP_5,
            RMD_ATTR_VALUE_ACTION_LOW_LONG_BEEP_1,
            RMD_ATTR_VALUE_ACTION_LOW_LONG_BEEP_2,
            RMD_ATTR_VALUE_ACTION_LOW_LONG_BEEP_3,
            RMD_ATTR_VALUE_ACTION_LOW_LONG_BEEP_4,
            RMD_ATTR_VALUE_ACTION_LOW_LONG_BEEP_5,
            RMD_ATTR_VALUE_ACTION_FAST_WARBLE_BEEP,
            RMD_ATTR_VALUE_ACTION_SLOW_WARBLE_BEEP,
            RMD_ATTR_VALUE_ACTION_HIGH_LOW_BEEP,
            RMD_ATTR_VALUE_ACTION_LOW_HIGH_BEEP,
            RMD_ATTR_VALUE_ACTION_HIGH_LOW_HIGH_BEEP,
            RMD_ATTR_VALUE_ACTION_LOW_HIGH_LOW_BEEP,
            RMD_ATTR_VALUE_ACTION_HIGH_HIGH_LOW_LOW_BEEP
    ));

    @NonNull
    private BeeperActionsUiState uiState = new BeeperActionsUiState(-1, null, DEFAULT_SELECTED_ACTION_INDEX, SEEK_BAR_PROGRESS_MAX);

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        BeeperActionsUiState currentUiState = getUiState();
        uiState = new BeeperActionsUiState(
                intent.getIntExtra(Constants.SCANNER_ID, -1),
                intent.getStringExtra(Constants.SCANNER_NAME),
                currentUiState.getSelectedActionIndex(),
                currentUiState.getBeeperVolumeProgress());
    }

    @NonNull
    public BeeperActionsUiState getUiState() {
        return uiState;
    }

    public int getScannerId() {
        return getUiState().getScannerId();
    }

    public int getBeeperPickerMinValue() {
        return 0;
    }

    public int getBeeperPickerMaxValue() {
        return BEEPER_ACTIONS.size() - 1;
    }

    @NonNull
    public String createGetBeeperVolumeRequestXml() {
        return "<inArgs><scannerID>" + getScannerId() + "</scannerID><cmdArgs><arg-xml><attrib_list>"
                + BEEPER_VOLUME_ATTRIBUTE_ID
                + "</attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    public int parseBeeperVolumeProgress(@Nullable String responseXml) {
        int beeperVolume = BEEPER_VOLUME_LOW;
        if (responseXml == null) {
            return mapBeeperVolumeToSeekBarProgress(beeperVolume);
        }
        try {
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(new StringReader(responseXml));
            int event = parser.getEventType();
            String text = null;
            while (event != XmlPullParser.END_DOCUMENT) {
                String name = parser.getName();
                if (event == XmlPullParser.TEXT) {
                    text = parser.getText();
                } else if (event == XmlPullParser.END_TAG && "value".equals(name) && text != null) {
                    beeperVolume = Integer.parseInt(text.trim());
                }
                event = parser.next();
            }
        } catch (Exception e) {
            Log.e(TAG, "Unable to parse beeper volume", e);
        }
        return mapBeeperVolumeToSeekBarProgress(beeperVolume);
    }

    public void updateSelectedActionIndex(int selectedActionIndex) {
        uiState = getUiState().withSelectedActionIndex(selectedActionIndex);
    }

    public void updateBeeperVolumeProgress(int beeperVolumeProgress) {
        uiState = getUiState().withBeeperVolumeProgress(beeperVolumeProgress);
    }

    @NonNull
    public String createBeeperActionCommandXml(int selectedActionIndex) {
        return "<inArgs><scannerID>" + getScannerId() + "</scannerID><cmdArgs><arg-int>"
                + BEEPER_ACTIONS.get(selectedActionIndex)
                + "</arg-int></cmdArgs></inArgs>";
    }

    public int snapToSupportedVolumeProgress(int progress) {
        if (progress >= 0 && progress < 26) {
            return SEEK_BAR_PROGRESS_MIN;
        }
        if (progress > 25 && progress < 76) {
            return SEEK_BAR_PROGRESS_MEDIUM;
        }
        return SEEK_BAR_PROGRESS_MAX;
    }

    @NonNull
    public String createSetBeeperVolumeCommandXml(int progress) {
        return "<inArgs><scannerID>" + getScannerId() + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute><id>"
                + BEEPER_VOLUME_ATTRIBUTE_ID
                + "</id><datatype>B</datatype><value>"
                + resolveBeeperVolume(progress)
                + "</value></attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    public boolean shouldUseSsiCommand() {
        String scannerName = getUiState().getScannerName();
        return scannerName != null && scannerName.startsWith(SCANNER_MODEL_CS4070);
    }

    private int mapBeeperVolumeToSeekBarProgress(int beeperVolume) {
        if (beeperVolume == BEEPER_VOLUME_LOW) {
            return SEEK_BAR_PROGRESS_MAX;
        }
        if (beeperVolume == BEEPER_VOLUME_MEDIUM) {
            return SEEK_BAR_PROGRESS_MEDIUM;
        }
        return SEEK_BAR_PROGRESS_MIN;
    }

    private int resolveBeeperVolume(int progress) {
        int beeperVolume = BEEPER_VOLUME_LOW;
        if (progress == SEEK_BAR_PROGRESS_MEDIUM) {
            beeperVolume = BEEPER_VOLUME_MEDIUM;
        } else if (progress == SEEK_BAR_PROGRESS_MIN) {
            beeperVolume = BEEPER_VOLUME_HIGH;
        }
        return beeperVolume;
    }
}

