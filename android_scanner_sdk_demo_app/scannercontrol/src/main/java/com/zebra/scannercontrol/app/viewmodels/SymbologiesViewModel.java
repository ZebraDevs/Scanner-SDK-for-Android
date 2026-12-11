package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_AUSTRALIAN_POST;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_AZTEC;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_BOOKLAND_EAN;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_CHINESE_2_OF_5;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_CODABAR;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_CODE_11;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_CODE_128;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_CODE_32;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_CODE_39;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_CODE_93;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_COMPOSITE_AB;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_COMPOSITE_C;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_COMPOSITE_TLC39;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_DATAMATRIXQR;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_DISCRETE_2_OF_5;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_DOTCODE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_EAN_13_JAN_13;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_EAN_8_JAN_8;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_FICS;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_GS1_DATABAR_14;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_GS1_DATABAR_EXPANDED;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_GS1_DATABAR_LIMITED;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_HAN_XIN_CODE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_INTERLEAVED_2_OF_5;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_ISBN;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_ISBT_128;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_ISSN_EAN;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_JAPAN_POST;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_KIX_CODE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_KOREAN_3_OF_5;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_MATRIX_2_OF_5;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_MAXICODE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_MICROPDF417;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_MICRO_QR_CODE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_MSI;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_PDF;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_QR_CODE;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_TRIOPTIC_CODE_39;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_UCC_COUPON_EXTENDED;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_UCC_EAN_128;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_UK_POSTAL;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_UPC_A;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_UPC_E;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_UPC_E_1;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_USPS_4CB;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_US_PLANET;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_SYM_US_POSTNET;
import static com.zebra.scannercontrol.app.helpers.Constants.SCANNER_MODEL_CS4070;
import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;

import android.util.Log;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.model.Symbology;
import com.zebra.scannercontrol.app.models.SymbologiesUiState;
import com.zebra.scannercontrol.app.models.UiEvent;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class SymbologiesViewModel extends ViewModel {
    private static final String TAG = SymbologiesViewModel.class.getSimpleName();
    private static final int CS4070_BATCH_SIZE = 14;

    public interface CommandExecutor {
        boolean execute(@NonNull DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode,
                        @Nullable String inXml,
                        @Nullable StringBuilder outXml,
                        int scannerId);
    }

    private final ExecutorService symbologyExecutor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<SymbologiesUiState> uiState = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<String>> toastEvent = new MutableLiveData<>();
    private final MutableLiveData<UiEvent<Boolean>> finishScreenEvent = new MutableLiveData<>();
    private final Object stateLock = new Object();

    @NonNull
    private SymbologiesUiState currentState = new SymbologiesUiState(
            INVALID_SCANNER_ID,
            "",
            createSymbologies(),
            false,
            false,
            false);

    @Nullable
    private CommandExecutor commandExecutor;
    @Nullable
    private Future<?> configurationFuture;
    private boolean configurationRequested;

    public SymbologiesViewModel() {
        uiState.setValue(currentState);
    }

    public void setCommandExecutor(@Nullable CommandExecutor commandExecutor) {
        this.commandExecutor = commandExecutor;
    }

    @NonNull
    public LiveData<SymbologiesUiState> getUiState() {
        return uiState;
    }

    @NonNull
    public LiveData<UiEvent<String>> getToastEvent() {
        return toastEvent;
    }

    @NonNull
    public LiveData<UiEvent<Boolean>> getFinishScreenEvent() {
        return finishScreenEvent;
    }

    public void initialize(int scannerId, @Nullable String scannerName) {
        String resolvedScannerName = scannerName != null ? scannerName : "";
        SymbologiesUiState state = getCurrentState();
        if (state.getScannerId() == scannerId && state.getScannerName().equals(resolvedScannerName)) {
            return;
        }
        configurationRequested = false;
        postState(state.withScannerContext(scannerId, resolvedScannerName, createSymbologies()));
    }

    public void loadSymbologiesConfiguration() {
        SymbologiesUiState state = getCurrentState();
        if (configurationRequested || state.isLoading()) {
            return;
        }
        if (state.getScannerId() == INVALID_SCANNER_ID) {
            postToast(Constants.INVALID_SCANNER_ID_MSG);
            return;
        }
        if (commandExecutor == null) {
            Log.e(TAG, "Command executor has not been attached");
            return;
        }

        configurationRequested = true;
        postState(state.withLoading(true, true));
        configurationFuture = symbologyExecutor.submit(() -> {
            boolean success = false;
            try {
                success = fetchAndBindSymbologies();
            } finally {
                configurationFuture = null;
                if (!Thread.currentThread().isInterrupted()) {
                    postState(getCurrentState().withLoading(false, false));
                }
            }
            if (!success && !Thread.currentThread().isInterrupted()) {
                postToast("Unable to retrieve supported  symbologies");
                finishScreenEvent.postValue(new UiEvent<>(Boolean.TRUE));
            }
        });
    }

    public void cancelConfigurationFetch() {
        if (configurationFuture != null) {
            configurationFuture.cancel(true);
            configurationFuture = null;
        }
        postState(getCurrentState().withLoading(false, false));
    }

    public void onSymbologyToggled(@NonNull String symbologyName, boolean enabled, boolean persistChanges) {
        SymbologiesUiState state = getCurrentState();
        if (!state.isSettingsFetched()) {
            postToast("Supported symbologies have not been retrieved. Action will not be performed");
            return;
        }

        Symbology symbology = findSymbology(symbologyName, state.getSymbologies());
        if (symbology == null) {
            return;
        }

        postState(state.withSymbologyEnabled(symbologyName, enabled).withLoading(true, false));
        symbologyExecutor.execute(() -> {
            boolean success = executeCommand(
                    persistChanges ? DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_STORE
                            : DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET,
                    buildSymbologyUpdateXml(state.getScannerId(), symbology.getRmdAttributeID(), enabled),
                    new StringBuilder(),
                    state.getScannerId());
            postState(getCurrentState().withLoading(false, false));
            if (!success) {
                postToast("Symbology configuration failed");
            }
        });
    }

    private boolean fetchAndBindSymbologies() {
        SymbologiesUiState state = getCurrentState();
        StringBuilder responseXml = new StringBuilder();
        String inXml = "<inArgs><scannerID>" + state.getScannerId() + "</scannerID></inArgs>";
        if (!executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GETALL, inXml, responseXml, state.getScannerId())) {
            return false;
        }

        try {
            Log.i(TAG, responseXml.toString());
            ArrayList<Symbology> updatedSymbologies = state.getSymbologies();
            List<Integer> supportedAttributes = parseSupportedAttributes(responseXml.toString());
            markSupportedSymbologies(updatedSymbologies, supportedAttributes);
            Stack<Integer> supportedAttributeStack = buildSupportedAttributeStack(updatedSymbologies);

            if (state.getScannerName().startsWith(SCANNER_MODEL_CS4070)) {
                fetchCs4070SymbologyStates(state.getScannerId(), supportedAttributeStack, updatedSymbologies);
            } else {
                fetchSymbologyStates(buildSupportedAttributeXml(state.getScannerId(), updatedSymbologies), state.getScannerId(), updatedSymbologies);
            }

            postState(getCurrentState().withSymbologies(updatedSymbologies, true));
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Failed to parse symbology response", e);
            return false;
        }
    }

    @NonNull
    private List<Integer> parseSupportedAttributes(@NonNull String responseXml) throws Exception {
        List<Integer> supportedAttributes = new ArrayList<>();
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
                        supportedAttributes.add(Integer.parseInt(text));
                    }
                    break;
                default:
                    break;
            }
            event = parser.next();
        }
        return supportedAttributes;
    }

    private void markSupportedSymbologies(@NonNull List<Symbology> symbologies, @NonNull List<Integer> supportedAttributes) {
        for (Symbology symbology : symbologies) {
            int symbologyAttributeId = symbology.getRmdAttributeID();
            for (Integer supportedAttribute : supportedAttributes) {
                if (supportedAttribute != null && symbologyAttributeId == supportedAttribute) {
                    symbology.setSupported(true);
                    Log.i(TAG, symbology.getSymbologyName() + " Supported");
                    break;
                }
            }
        }
    }

    @NonNull
    private Stack<Integer> buildSupportedAttributeStack(@NonNull List<Symbology> symbologies) {
        Stack<Integer> attributeStack = new Stack<>();
        for (Symbology symbology : symbologies) {
            if (symbology.isSupported()) {
                attributeStack.push(symbology.getRmdAttributeID());
            }
        }
        return attributeStack;
    }

    private void fetchCs4070SymbologyStates(int scannerId,
                                            @NonNull Stack<Integer> attributeStack,
                                            @NonNull List<Symbology> symbologies) throws Exception {
        while (!attributeStack.isEmpty()) {
            StringBuilder inXml = new StringBuilder("<inArgs><scannerID>" + scannerId + " </scannerID><cmdArgs><arg-xml><attrib_list>");
            for (int value = 0; value < CS4070_BATCH_SIZE; value++) {
                if (!attributeStack.isEmpty()) {
                    inXml.append(attributeStack.pop()).append(",");
                }
            }
            inXml.append("</attrib_list></arg-xml></cmdArgs></inArgs>");
            fetchSymbologyStates(inXml.toString(), scannerId, symbologies);
        }
    }

    @NonNull
    private String buildSupportedAttributeXml(int scannerId, @NonNull List<Symbology> symbologies) {
        StringBuilder inXml = new StringBuilder("<inArgs><scannerID>" + scannerId + " </scannerID><cmdArgs><arg-xml><attrib_list>");
        for (Symbology symbology : symbologies) {
            if (symbology.isSupported()) {
                inXml.append(symbology.getRmdAttributeID()).append(",");
            }
        }

        if (inXml.charAt(inXml.length() - 1) == ',') {
            inXml.deleteCharAt(inXml.length() - 1);
        }
        inXml.append("</attrib_list></arg-xml></cmdArgs></inArgs>");
        return inXml.toString();
    }

    private void fetchSymbologyStates(@NonNull String inXml,
                                      int scannerId,
                                      @NonNull List<Symbology> symbologies) throws Exception {
        StringBuilder stateResponse = new StringBuilder();
        executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, inXml, stateResponse, scannerId);
        Log.i(TAG, stateResponse.toString());
        updateEnabledSymbologies(stateResponse.toString(), symbologies);
    }

    private void updateEnabledSymbologies(@NonNull String responseXml, @NonNull List<Symbology> symbologies) throws Exception {
        int attributeId = -1;
        XmlPullParser parser = Xml.newPullParser();
        parser.setInput(new StringReader(responseXml.trim()));

        int event = parser.getEventType();
        String text = null;
        while (event != XmlPullParser.END_DOCUMENT) {
            String name = parser.getName();
            switch (event) {
                case XmlPullParser.TEXT:
                    text = parser.getText();
                    break;
                case XmlPullParser.END_TAG:
                    if ("id".equals(name) && text != null) {
                        attributeId = Integer.parseInt(text);
                    } else if ("value".equals(name) && text != null) {
                        applyEnabledState(attributeId, text, symbologies);
                    }
                    break;
                default:
                    break;
            }
            event = parser.next();
        }
    }

    private void applyEnabledState(int attributeId, @NonNull String value, @NonNull List<Symbology> symbologies) {
        for (Symbology symbology : symbologies) {
            if (symbology.getRmdAttributeID() == attributeId) {
                symbology.setEnabled(value.equalsIgnoreCase("true"));
                break;
            }
        }
    }

    @Nullable
    private Symbology findSymbology(@NonNull String symbologyName, @NonNull List<Symbology> symbologies) {
        for (Symbology symbology : symbologies) {
            if (symbologyName.equals(symbology.getSymbologyName())) {
                return symbology;
            }
        }
        return null;
    }

    @NonNull
    private String buildSymbologyUpdateXml(int scannerId, int attributeId, boolean enabled) {
        return "<inArgs><scannerID>" + scannerId
                + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute>"
                + "<id>" + attributeId + "</id><datatype>F</datatype><value>" + enabled + "</value>"
                + "</attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
    }

    private boolean executeCommand(@NonNull DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode,
                                   @Nullable String inXml,
                                   @Nullable StringBuilder outXml,
                                   int scannerId) {
        return commandExecutor != null && commandExecutor.execute(opcode, inXml, outXml, scannerId);
    }

    private void postToast(@NonNull String message) {
        toastEvent.postValue(new UiEvent<>(message));
    }

    private void postState(@NonNull SymbologiesUiState newState) {
        synchronized (stateLock) {
            currentState = newState;
        }
        uiState.postValue(newState);
    }

    @NonNull
    private SymbologiesUiState getCurrentState() {
        synchronized (stateLock) {
            return currentState;
        }
    }

    @NonNull
    private static ArrayList<Symbology> createSymbologies() {
        ArrayList<Symbology> items = new ArrayList<>();
        items.add(new Symbology("UPC-A", RMD_ATTR_SYM_UPC_A));
        items.add(new Symbology("UPC-E", RMD_ATTR_SYM_UPC_E));
        items.add(new Symbology("UPC-E1", RMD_ATTR_SYM_UPC_E_1));
        items.add(new Symbology("EAN-8/JAN8", RMD_ATTR_SYM_EAN_8_JAN_8));
        items.add(new Symbology("EAN-13/JAN13", RMD_ATTR_SYM_EAN_13_JAN_13));
        items.add(new Symbology("Bookland EAN", RMD_ATTR_SYM_BOOKLAND_EAN));
        items.add(new Symbology("Code 128", RMD_ATTR_SYM_CODE_128));
        items.add(new Symbology("GS1-128", RMD_ATTR_SYM_UCC_EAN_128));
        items.add(new Symbology("Code 39", RMD_ATTR_SYM_CODE_39));
        items.add(new Symbology("Code 93", RMD_ATTR_SYM_CODE_93));
        items.add(new Symbology("Code 11", RMD_ATTR_SYM_CODE_11));
        items.add(new Symbology("Interleaved 2 of 5", RMD_ATTR_SYM_INTERLEAVED_2_OF_5));
        items.add(new Symbology("Discrete 2 of 5", RMD_ATTR_SYM_DISCRETE_2_OF_5));
        items.add(new Symbology("Chinese 2 of 5", RMD_ATTR_SYM_CHINESE_2_OF_5));
        items.add(new Symbology("Codabar", RMD_ATTR_SYM_CODABAR));
        items.add(new Symbology("MSI", RMD_ATTR_SYM_MSI));
        items.add(new Symbology("Code 32", RMD_ATTR_SYM_CODE_32));
        items.add(new Symbology("Data Matrix", RMD_ATTR_SYM_DATAMATRIXQR));
        items.add(new Symbology("PDF417", RMD_ATTR_SYM_PDF));
        items.add(new Symbology("ISBN", RMD_ATTR_SYM_ISBN));
        items.add(new Symbology("UCC Coupon Extended Code", RMD_ATTR_SYM_UCC_COUPON_EXTENDED));
        items.add(new Symbology("ISSN EAN", RMD_ATTR_SYM_ISSN_EAN));
        items.add(new Symbology("ISBT 128", RMD_ATTR_SYM_ISBT_128));
        items.add(new Symbology("Trioptic Code 39", RMD_ATTR_SYM_TRIOPTIC_CODE_39));
        items.add(new Symbology("Matrix 2 of 5", RMD_ATTR_SYM_MATRIX_2_OF_5));
        items.add(new Symbology("Korean 3 of 5", RMD_ATTR_SYM_KOREAN_3_OF_5));
        items.add(new Symbology("GS1 DataBar-14", RMD_ATTR_SYM_GS1_DATABAR_14));
        items.add(new Symbology("GS1 DataBar Limited", RMD_ATTR_SYM_GS1_DATABAR_LIMITED));
        items.add(new Symbology("GS1 DataBar Expanded", RMD_ATTR_SYM_GS1_DATABAR_EXPANDED));
        items.add(new Symbology("MicroPDF417", RMD_ATTR_SYM_MICROPDF417));
        items.add(new Symbology("Maxicode", RMD_ATTR_SYM_MAXICODE));
        items.add(new Symbology("QR Code", RMD_ATTR_SYM_QR_CODE));
        items.add(new Symbology("Aztec", RMD_ATTR_SYM_AZTEC));
        items.add(new Symbology("Han Xin Code", RMD_ATTR_SYM_HAN_XIN_CODE));
        items.add(new Symbology("Australian Post", RMD_ATTR_SYM_AUSTRALIAN_POST));
        items.add(new Symbology("US PLANET", RMD_ATTR_SYM_US_PLANET));
        items.add(new Symbology("US POSTNET", RMD_ATTR_SYM_US_POSTNET));
        items.add(new Symbology("Netherlands KIX", RMD_ATTR_SYM_KIX_CODE));
        items.add(new Symbology("USPS 4CB", RMD_ATTR_SYM_USPS_4CB));
        items.add(new Symbology("UK Postal", RMD_ATTR_SYM_UK_POSTAL));
        items.add(new Symbology("Japan Post", RMD_ATTR_SYM_JAPAN_POST));
        items.add(new Symbology("UPU FICS", RMD_ATTR_SYM_FICS));
        items.add(new Symbology("MicroQR", RMD_ATTR_SYM_MICRO_QR_CODE));
        items.add(new Symbology("Composite C", RMD_ATTR_SYM_COMPOSITE_C));
        items.add(new Symbology("Composite AB", RMD_ATTR_SYM_COMPOSITE_AB));
        items.add(new Symbology("TLC39", RMD_ATTR_SYM_COMPOSITE_TLC39));
        items.add(new Symbology("Dot Code", RMD_ATTR_SYM_DOTCODE));
        return items;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        cancelConfigurationFetch();
        symbologyExecutor.shutdownNow();
    }
}

