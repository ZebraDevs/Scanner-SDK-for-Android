package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_2_OF_5;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_AZTEC;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODEBAR;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_11;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_128;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_39;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_93;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_COMPOSITE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_COUPON;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_DATAMARIX;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_EAN_JAN;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_OTHER;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_UPC;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_EAN_JAN;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_DATABAR;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_DATAMATRIX;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_QR_CODE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_MAXICODE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_MSI;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_OCR;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER_1D;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER_2D;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_PDF;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_POSTAL_CODES;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_QR;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_UNUSED_ID;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_DECODE_COUNT_UPC;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_2_OF_5;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_AZTEC;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_CODEBAR;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_11;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_128;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_39;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_93;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_COMPOSITE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_COUPON;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_DATAMARIX;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_DIGIMARC_EAN_JAN;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_DIGIMARC_OTHER;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_DIGIMARC_UPC;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_EAN_JAN;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_GS1_DATABAR;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_GS1_DATAMATRIX;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_GS1_QR_CODE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_MAXICODE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_MSI;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_OCR;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_OTHER;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_OTHER_1D;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_OTHER_2D;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_PDF;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_POSTAL_CODES;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_QR;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_UNUSED_ID;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_SSA_HISTOGRAM_UPC;

import android.content.Intent;
import android.util.SparseIntArray;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.helpers.Constants;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ActiveScannerViewModel extends ViewModel {
    private static final ExecutorService BACKGROUND_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final int BATTERY_RSM_ATTRIBUTE_ID = 30018;
    private static final String XML_TAG_ATTRIBUTE = "attribute";
    private static final int PICKLIST_ATTRIBUTE_ID = 402;
    private static final String XML_SCANNER_ID_START = "<inArgs><scannerID>";
    private static final String XML_SCANNER_ID_END = "</scannerID></inArgs>";
    private static final String XML_SET_ACTION_ARG_START = "</scannerID><cmdArgs><arg-int>";
    private static final String XML_SET_ACTION_ARG_END = "</arg-int></cmdArgs></inArgs>";
    private static final SparseIntArray SSA_HISTOGRAM_TO_DECODE_COUNT = createSsaHistogramToDecodeCountMap();

    private int scannerId = -1;
    private int scannerType = -1;
    private int picklistMode = 0;
    private boolean pagerMotorAvailable = false;
    private int barcodeCount = 0;
    @NonNull
    private final MutableLiveData<Integer> barcodeCountLiveData = new MutableLiveData<>(0);
    @NonNull
    private final MutableLiveData<Boolean> clearActionEnabledLiveData = new MutableLiveData<>(false);
    @NonNull
    private final MutableLiveData<BatteryAvailabilityState> batteryAvailabilityLiveData =
            new MutableLiveData<>(BatteryAvailabilityState.idle());
    @NonNull
    private final MutableLiveData<SsaAvailabilityState> ssaAvailabilityLiveData =
            new MutableLiveData<>(SsaAvailabilityState.idle());
    @NonNull
    private final MutableLiveData<ScaleAvailabilityState> scaleAvailabilityLiveData =
            new MutableLiveData<>(ScaleAvailabilityState.idle());
    @NonNull
    private final MutableLiveData<Boolean> findScannerInProgressLiveData = new MutableLiveData<>(false);
    @NonNull
    private final MutableLiveData<String> scannerCommandErrorLiveData = new MutableLiveData<>();
    private boolean handlingIntent = false;
    private static final String[] TAB_TITLES = {"Settings", "Data View", "Advanced"};
    @Nullable
    private String scannerName;
    @Nullable
    private String scannerAddress;
    @NonNull
    private ArrayList<Integer> ssaSupportedAttribs = new ArrayList<>();
    @Nullable
    private Future<?> activeScannerCommandFuture;

    @FunctionalInterface
    public interface CommandExecutor {
        boolean execute(int scannerId,
                        @NonNull DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode,
                        @NonNull String commandXml,
                        @NonNull StringBuilder outXml);
    }

    public static final class BatteryAvailabilityState {
        private final boolean loading;
        @Nullable
        private final Boolean batteryAvailable;
        @Nullable
        private final String errorMessage;

        private BatteryAvailabilityState(boolean loading, @Nullable Boolean batteryAvailable, @Nullable String errorMessage) {
            this.loading = loading;
            this.batteryAvailable = batteryAvailable;
            this.errorMessage = errorMessage;
        }

        @NonNull
        public static BatteryAvailabilityState idle() {
            return new BatteryAvailabilityState(false, null, null);
        }

        @NonNull
        public static BatteryAvailabilityState loading() {
            return new BatteryAvailabilityState(true, null, null);
        }

        @NonNull
        public static BatteryAvailabilityState success(boolean batteryAvailable) {
            return new BatteryAvailabilityState(false, batteryAvailable, null);
        }

        @NonNull
        public static BatteryAvailabilityState error(@NonNull String errorMessage) {
            return new BatteryAvailabilityState(false, null, errorMessage);
        }

        public boolean isLoading() {
            return loading;
        }

        @Nullable
        public Boolean getBatteryAvailable() {
            return batteryAvailable;
        }

        @Nullable
        public String getErrorMessage() {
            return errorMessage;
        }
    }

    public static final class SsaAvailabilityState {
        private final boolean loading;
        @Nullable
        private final ArrayList<Integer> supportedAttributes;
        @Nullable
        private final String errorMessage;

        private SsaAvailabilityState(boolean loading,
                                     @Nullable ArrayList<Integer> supportedAttributes,
                                     @Nullable String errorMessage) {
            this.loading = loading;
            this.supportedAttributes = supportedAttributes;
            this.errorMessage = errorMessage;
        }

        @NonNull
        public static SsaAvailabilityState idle() {
            return new SsaAvailabilityState(false, null, null);
        }

        @NonNull
        public static SsaAvailabilityState loading() {
            return new SsaAvailabilityState(true, null, null);
        }

        @NonNull
        public static SsaAvailabilityState success(@NonNull ArrayList<Integer> supportedAttributes) {
            return new SsaAvailabilityState(false, supportedAttributes, null);
        }

        @NonNull
        public static SsaAvailabilityState error(@NonNull String errorMessage) {
            return new SsaAvailabilityState(false, null, errorMessage);
        }

        public boolean isLoading() {
            return loading;
        }

        @Nullable
        public ArrayList<Integer> getSupportedAttributes() {
            return supportedAttributes;
        }

        @Nullable
        public String getErrorMessage() {
            return errorMessage;
        }
    }

    public static final class ScaleAvailabilityState {
        private final boolean loading;
        @Nullable
        private final Boolean scaleAvailable;
        @Nullable
        private final String errorMessage;

        private ScaleAvailabilityState(boolean loading, @Nullable Boolean scaleAvailable, @Nullable String errorMessage) {
            this.loading = loading;
            this.scaleAvailable = scaleAvailable;
            this.errorMessage = errorMessage;
        }

        @NonNull
        public static ScaleAvailabilityState idle() {
            return new ScaleAvailabilityState(false, null, null);
        }

        @NonNull
        public static ScaleAvailabilityState loading() {
            return new ScaleAvailabilityState(true, null, null);
        }

        @NonNull
        public static ScaleAvailabilityState success(boolean scaleAvailable) {
            return new ScaleAvailabilityState(false, scaleAvailable, null);
        }

        @NonNull
        public static ScaleAvailabilityState error(@NonNull String errorMessage) {
            return new ScaleAvailabilityState(false, null, errorMessage);
        }

        public boolean isLoading() {
            return loading;
        }

        @Nullable
        public Boolean getScaleAvailable() {
            return scaleAvailable;
        }

        @Nullable
        public String getErrorMessage() {
            return errorMessage;
        }
    }

    public void loadScannerInfo(@Nullable Intent intent) {
        if (intent == null || !intent.hasExtra(Constants.SCANNER_ID)) {
            return;
        }
        scannerId = intent.getIntExtra(Constants.SCANNER_ID, -1);
        scannerName = intent.getStringExtra(Constants.SCANNER_NAME);
        scannerAddress = intent.getStringExtra(Constants.SCANNER_ADDRESS);
        scannerType = intent.getIntExtra(Constants.SCANNER_TYPE, -1);
        picklistMode = intent.getIntExtra(Constants.PICKLIST_MODE, 0);
        pagerMotorAvailable = intent.getBooleanExtra(Constants.PAGER_MOTOR_STATUS, false);
    }

    public void incrementBarcodeCount() {
        barcodeCount++;
        publishBarcodeUiState();
    }

    public void resetBarcodeCount() {
        barcodeCount = 0;
        publishBarcodeUiState();
    }

    public void syncBarcodeCount(int barcodeCount) {
        this.barcodeCount = barcodeCount;
        publishBarcodeUiState();
    }

    @NonNull
    public LiveData<Integer> getBarcodeCountLiveData() {
        return barcodeCountLiveData;
    }

    @NonNull
    public LiveData<Boolean> getClearActionEnabledLiveData() {
        return clearActionEnabledLiveData;
    }

    @NonNull
    public LiveData<BatteryAvailabilityState> getBatteryAvailabilityLiveData() {
        return batteryAvailabilityLiveData;
    }

    @NonNull
    public LiveData<SsaAvailabilityState> getSsaAvailabilityLiveData() {
        return ssaAvailabilityLiveData;
    }

    @NonNull
    public LiveData<ScaleAvailabilityState> getScaleAvailabilityLiveData() {
        return scaleAvailabilityLiveData;
    }

    @NonNull
    public LiveData<Boolean> getFindScannerInProgressLiveData() {
        return findScannerInProgressLiveData;
    }

    @NonNull
    public LiveData<String> getScannerCommandErrorLiveData() {
        return scannerCommandErrorLiveData;
    }

    public void checkBatteryAvailabilityAsync(int scannerId,
                                              @NonNull String commandXml,
                                              @NonNull CommandExecutor commandExecutor) {
        batteryAvailabilityLiveData.setValue(BatteryAvailabilityState.loading());
        BACKGROUND_EXECUTOR.execute(() -> {
            try {
                StringBuilder outXml = new StringBuilder();
                boolean result = commandExecutor.execute(
                        scannerId,
                        DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GETALL,
                        commandXml,
                        outXml);
                boolean batteryAvailable = result && responseContainsBatteryAttribute(outXml.toString());
                batteryAvailabilityLiveData.postValue(BatteryAvailabilityState.success(batteryAvailable));
            } catch (Exception e) {
                String message = e.getMessage() == null ? "Unable to check battery availability" : e.getMessage();
                batteryAvailabilityLiveData.postValue(BatteryAvailabilityState.error(message));
            }
        });
    }

    public void resetBatteryAvailabilityState() {
        batteryAvailabilityLiveData.setValue(BatteryAvailabilityState.idle());
    }

    public void checkSsaAvailabilityAsync(int scannerId,
                                          @NonNull String commandXml,
                                          @NonNull CommandExecutor commandExecutor) {
        ssaAvailabilityLiveData.setValue(SsaAvailabilityState.loading());
        BACKGROUND_EXECUTOR.execute(() -> {
            ArrayList<Integer> supportedAttributes = new ArrayList<>();
            try {
                StringBuilder outXml = new StringBuilder();
                boolean result = commandExecutor.execute(
                        scannerId,
                        DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GETALL,
                        commandXml,
                        outXml);
                if (result) {
                    supportedAttributes = parseSsaSupportedAttributes(outXml.toString());
                }
                setSsaSupportedAttribs(supportedAttributes);
                ssaAvailabilityLiveData.postValue(SsaAvailabilityState.success(supportedAttributes));
            } catch (Exception e) {
                setSsaSupportedAttribs(new ArrayList<>());
                String message = e.getMessage() == null ? "Unable to check SSA availability" : e.getMessage();
                ssaAvailabilityLiveData.postValue(SsaAvailabilityState.error(message));
            }
        });
    }

    public void resetSsaAvailabilityState() {
        ssaAvailabilityLiveData.setValue(SsaAvailabilityState.idle());
    }

    public void checkScaleAvailabilityAsync(int scannerId,
                                            @NonNull String commandXml,
                                            @NonNull CommandExecutor commandExecutor) {
        scaleAvailabilityLiveData.setValue(ScaleAvailabilityState.loading());
        BACKGROUND_EXECUTOR.execute(() -> {
            try {
                StringBuilder outXml = new StringBuilder();
                boolean scaleAvailable = commandExecutor.execute(
                        scannerId,
                        DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_READ_WEIGHT,
                        commandXml,
                        outXml);
                scaleAvailabilityLiveData.postValue(ScaleAvailabilityState.success(scaleAvailable));
            } catch (Exception e) {
                String message = e.getMessage() == null ? "Unable to check scale availability" : e.getMessage();
                scaleAvailabilityLiveData.postValue(ScaleAvailabilityState.error(message));
            }
        });
    }

    public void resetScaleAvailabilityState() {
        scaleAvailabilityLiveData.setValue(ScaleAvailabilityState.idle());
    }

    public void executeScannerCommandAsync(int scannerId,
                                           @NonNull DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode,
                                           @NonNull String commandXml,
                                           @NonNull String scannerFeature,
                                           @NonNull CommandExecutor commandExecutor) {
        activeScannerCommandFuture = BACKGROUND_EXECUTOR.submit(() -> {
            boolean result = commandExecutor.execute(scannerId, opcode, commandXml, new StringBuilder());
            if (!result && scannerFeature.isEmpty()) {
                scannerCommandErrorLiveData.postValue("Cannot perform the action " + scannerFeature);
            }
        });
    }

    public void executeScannerCommandBlocking(int scannerId,
                                              @NonNull DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode,
                                              @NonNull String commandXml,
                                              @NonNull StringBuilder outXml,
                                              @NonNull CommandExecutor commandExecutor)
            throws ExecutionException, InterruptedException {
        activeScannerCommandFuture = BACKGROUND_EXECUTOR.submit(
                () -> commandExecutor.execute(scannerId, opcode, commandXml, outXml));
        try {
            activeScannerCommandFuture.get();
        } finally {
            activeScannerCommandFuture = null;
        }
    }

    public void cancelActiveScannerCommand() {
        if (activeScannerCommandFuture != null) {
            activeScannerCommandFuture.cancel(true);
            activeScannerCommandFuture = null;
        }
    }

    public void consumeScannerCommandError() {
        scannerCommandErrorLiveData.setValue(null);
    }

    public void startFindScannerAsync(int scannerId,
                                      int findScannerLedPatternOn,
                                      int findScannerLedPatternOff,
                                      int beeperAction,
                                      long feedbackDelayMs,
                                      int durationMs,
                                      @NonNull CommandExecutor commandExecutor) {
        findScannerInProgressLiveData.setValue(true);
        BACKGROUND_EXECUTOR.execute(() -> {
            try {
                long startTime = System.currentTimeMillis();

                commandExecutor.execute(scannerId,
                        DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION,
                        buildSetActionIntArgXml(scannerId, findScannerLedPatternOn),
                        new StringBuilder());
                commandExecutor.execute(scannerId,
                        DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION,
                        buildSetActionIntArgXml(scannerId, beeperAction),
                        new StringBuilder());
                sleep(feedbackDelayMs);
                while (System.currentTimeMillis() - startTime < durationMs) {
                    commandExecutor.execute(scannerId,
                            DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_DEVICE_VIBRATION_FEEDBACK,
                            buildVibrationFeedbackXml(scannerId),
                            new StringBuilder());
                    sleep(feedbackDelayMs);
                    commandExecutor.execute(scannerId,
                            DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_DEVICE_VIBRATION_FEEDBACK,
                            buildVibrationFeedbackXml(scannerId),
                            new StringBuilder());
                    sleep(feedbackDelayMs);
                    commandExecutor.execute(scannerId,
                            DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION,
                            buildSetActionIntArgXml(scannerId, beeperAction),
                            new StringBuilder());
                    sleep(feedbackDelayMs);
                    commandExecutor.execute(scannerId,
                            DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_DEVICE_VIBRATION_FEEDBACK,
                            buildVibrationFeedbackXml(scannerId),
                            new StringBuilder());
                }
                sleep(feedbackDelayMs);
                commandExecutor.execute(scannerId,
                        DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION,
                        buildSetActionIntArgXml(scannerId, findScannerLedPatternOff),
                        new StringBuilder());
            } finally {
                findScannerInProgressLiveData.postValue(false);
            }
        });
    }

    /** Store whether the activity was launched via an SMS/intent action. */
    public void setHandlingIntent(boolean handlingIntent) {
        this.handlingIntent = handlingIntent;
    }

    /** Returns whether the activity is currently handling an SMS/intent action. */
    public boolean isHandlingIntent() {
        return handlingIntent;
    }

    /** Number of tabs shown in the active scanner pager. */
    public int getTabCount() {
        return TAB_TITLES.length;
    }

    /**
     * Display title for a pager tab.
     *
     * @param position tab index (0-based)
     * @return title string, or empty string for an out-of-range index
     */
    @NonNull
    public String getTabTitle(int position) {
        if (position < 0 || position >= TAB_TITLES.length) {
            return "";
        }
        return TAB_TITLES[position];
    }

    public boolean containsVirtualTetherAttribute(@NonNull String responseXml, int attributeId) {
        return responseXml.contains("<id>" + attributeId + "</id>");
    }

    public int resolveSsaStatus(int bluetoothScannerType,
                                int ssaNotSupportedStatus,
                                int ssaUnsupportedCommunicationStatus) {
        if (ssaSupportedAttribs.isEmpty()) {
            return ssaNotSupportedStatus;
        }
        if (scannerType != bluetoothScannerType) {
            return ssaUnsupportedCommunicationStatus;
        }
        return 0;
    }

    public boolean responseContainsBatteryAttribute(@NonNull String responseXml) throws Exception {
        XmlPullParser parser = Xml.newPullParser();
        parser.setInput(new StringReader(responseXml));
        int event = parser.getEventType();
        String text = null;
        String attributeIdText = Integer.toString(BATTERY_RSM_ATTRIBUTE_ID);
        while (event != XmlPullParser.END_DOCUMENT) {
            String name = parser.getName();
            if (event == XmlPullParser.TEXT) {
                text = parser.getText();
            } else if (event == XmlPullParser.END_TAG
                    && XML_TAG_ATTRIBUTE.equals(name)
                    && text != null
                    && attributeIdText.equals(text.trim())) {
                return true;
            }
            event = parser.next();
        }
        return false;
    }

    @NonNull
    public ArrayList<Integer> parseSsaSupportedAttributes(@NonNull String responseXml) throws Exception {
        ArrayList<Integer> supportedAttributes = new ArrayList<>();
        XmlPullParser parser = Xml.newPullParser();
        parser.setInput(new StringReader(responseXml));
        int event = parser.getEventType();
        String text = null;
        while (event != XmlPullParser.END_DOCUMENT) {
            String name = parser.getName();
            if (event == XmlPullParser.TEXT) {
                text = parser.getText();
            } else if (event == XmlPullParser.END_TAG && XML_TAG_ATTRIBUTE.equals(name) && text != null) {
                int mappedValue = getSsaDecodeCountAttribute(text.trim());
                if (mappedValue != -1) {
                    supportedAttributes.add(mappedValue);
                }
            }
            event = parser.next();
        }
        return supportedAttributes;
    }

    public void setSsaSupportedAttribs(@NonNull List<Integer> supportedAttributes) {
        ssaSupportedAttribs = new ArrayList<>(supportedAttributes);
    }

    public int getScannerId() {
        return scannerId;
    }

    public int getScannerType() {
        return scannerType;
    }

    public int getPicklistMode() {
        return picklistMode;
    }

    public boolean isPagerMotorAvailable() {
        return pagerMotorAvailable;
    }

    public int getBarcodeCount() {
        return barcodeCount;
    }

    @NonNull
    public String buildScannerIdXml(int scannerId) {
        return XML_SCANNER_ID_START + scannerId + XML_SCANNER_ID_END;
    }

    @NonNull
    public String buildVirtualTetherSupportXml(int scannerId, int attributeId) {
        return XML_SCANNER_ID_START + scannerId
                + "</scannerID><cmdArgs><arg-xml><attrib_list>"
                + attributeId
                + "</attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildPicklistSetXml(int scannerId, int picklistMode) {
        return XML_SCANNER_ID_START + scannerId
                + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute><id>"
                + PICKLIST_ATTRIBUTE_ID
                + "</id><datatype>B</datatype><value>"
                + picklistMode
                + "</value></attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    @NonNull
    public String buildSetActionIntArgXml(int scannerId, int actionId) {
        return XML_SCANNER_ID_START + scannerId + XML_SET_ACTION_ARG_START + actionId + XML_SET_ACTION_ARG_END;
    }

    @NonNull
    public String buildVibrationFeedbackXml(int scannerId) {
        return XML_SCANNER_ID_START + scannerId + "</scannerID><cmdArgs>";
    }

    private void publishBarcodeUiState() {
        barcodeCountLiveData.setValue(barcodeCount);
        clearActionEnabledLiveData.setValue(barcodeCount > 0);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Nullable
    public String getScannerName() {
        return scannerName;
    }

    @Nullable
    public String getScannerAddress() {
        return scannerAddress;
    }

    @NonNull
    public ArrayList<Integer> getSsaSupportedAttribs() {
        return new ArrayList<>(ssaSupportedAttribs);
    }

    private int getSsaDecodeCountAttribute(@NonNull String attributeValue) {
        try {
            return SSA_HISTOGRAM_TO_DECODE_COUNT.get(Integer.parseInt(attributeValue), -1);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @NonNull
    private static SparseIntArray createSsaHistogramToDecodeCountMap() {
        SparseIntArray histogramToDecodeCount = new SparseIntArray();
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_UPC, RMD_ATTR_VALUE_SSA_DECODE_COUNT_UPC);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_EAN_JAN, RMD_ATTR_VALUE_SSA_DECODE_COUNT_EAN_JAN);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_2_OF_5, RMD_ATTR_VALUE_SSA_DECODE_COUNT_2_OF_5);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_CODEBAR, RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODEBAR);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_11, RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_11);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_128, RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_128);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_39, RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_39);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_93, RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_93);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_COMPOSITE, RMD_ATTR_VALUE_SSA_DECODE_COUNT_COMPOSITE);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_GS1_DATABAR, RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_DATABAR);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_MSI, RMD_ATTR_VALUE_SSA_DECODE_COUNT_MSI);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_DATAMARIX, RMD_ATTR_VALUE_SSA_DECODE_COUNT_DATAMARIX);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_PDF, RMD_ATTR_VALUE_SSA_DECODE_COUNT_PDF);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_POSTAL_CODES, RMD_ATTR_VALUE_SSA_DECODE_COUNT_POSTAL_CODES);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_QR, RMD_ATTR_VALUE_SSA_DECODE_COUNT_QR);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_AZTEC, RMD_ATTR_VALUE_SSA_DECODE_COUNT_AZTEC);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_OCR, RMD_ATTR_VALUE_SSA_DECODE_COUNT_OCR);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_MAXICODE, RMD_ATTR_VALUE_SSA_DECODE_COUNT_MAXICODE);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_GS1_DATAMATRIX, RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_DATAMATRIX);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_GS1_QR_CODE, RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_QR_CODE);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_COUPON, RMD_ATTR_VALUE_SSA_DECODE_COUNT_COUPON);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_DIGIMARC_UPC, RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_UPC);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_DIGIMARC_EAN_JAN, RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_EAN_JAN);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_DIGIMARC_OTHER, RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_OTHER);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_OTHER_1D, RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER_1D);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_OTHER_2D, RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER_2D);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_OTHER, RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER);
        histogramToDecodeCount.put(RMD_ATTR_VALUE_SSA_HISTOGRAM_UNUSED_ID, RMD_ATTR_VALUE_SSA_DECODE_COUNT_UNUSED_ID);
        return histogramToDecodeCount;
    }
}

