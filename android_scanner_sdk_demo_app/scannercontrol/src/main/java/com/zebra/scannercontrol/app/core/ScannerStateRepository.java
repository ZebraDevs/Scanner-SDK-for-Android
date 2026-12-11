package com.zebra.scannercontrol.app.core;

import androidx.annotation.Nullable;

import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.app.helpers.model.Barcode;

import java.util.ArrayList;
import java.util.List;

/**
 * ScannerStateRepository - Manages all scanner-related state (MVVM-friendly).
 * Pure data layer with no UI concerns.
 * Thread-safe for concurrent access.
 */
public class ScannerStateRepository {

    // Scanner connection state
    private boolean isAnyScannerConnected = false;
    private int currentConnectedScannerID = -1;
    private DCSScannerInfo currentConnectedScanner;
    private DCSScannerInfo lastConnectedScanner;

    // Current scanner info
    private String currentScannerName = "";
    private String currentScannerAddress = "";
    private int currentScannerId = -1;
    private int currentScannerType = -1;
    private boolean currentAutoReconnectionState = true;

    // Scanner operations state
    private boolean isFirmwareUpdateInProgress = false;
    private boolean isSMSExecutionInProgress = false;
    private boolean isScannerConnectedAfterSMS = false;
    private boolean intentionallyDisconnected = false;

    // Scanner lists
    private final List<DCSScannerInfo> scannerInfoList = new ArrayList<>();
    private final List<Barcode> barcodeDataList = new ArrayList<>();

    // Constants
    public static final int SCANNER_ID_NONE = -1;

    // ========== Connection State ==========

    public synchronized boolean isAnyScannerConnected() {
        return isAnyScannerConnected;
    }

    public synchronized void setAnyScannerConnected(boolean connected) {
        this.isAnyScannerConnected = connected;
    }

    public synchronized int getCurrentConnectedScannerID() {
        return currentConnectedScannerID;
    }

    public synchronized void setCurrentConnectedScannerID(int scannerID) {
        this.currentConnectedScannerID = scannerID;
    }

    @Nullable
    public synchronized DCSScannerInfo getCurrentConnectedScanner() {
        return currentConnectedScanner;
    }

    public synchronized void setCurrentConnectedScanner(@Nullable DCSScannerInfo scanner) {
        this.currentConnectedScanner = scanner;
    }

    @Nullable
    public synchronized DCSScannerInfo getLastConnectedScanner() {
        return lastConnectedScanner;
    }

    public synchronized void setLastConnectedScanner(@Nullable DCSScannerInfo scanner) {
        this.lastConnectedScanner = scanner;
    }

    // ========== Current Scanner Info ==========

    public synchronized String getCurrentScannerName() {
        return currentScannerName;
    }

    public synchronized void setCurrentScannerName(String name) {
        this.currentScannerName = name != null ? name : "";
    }

    public synchronized String getCurrentScannerAddress() {
        return currentScannerAddress;
    }

    public synchronized void setCurrentScannerAddress(String address) {
        this.currentScannerAddress = address != null ? address : "";
    }

    public synchronized int getCurrentScannerId() {
        return currentScannerId;
    }

    public synchronized void setCurrentScannerId(int id) {
        this.currentScannerId = id;
    }

    public synchronized int getCurrentScannerType() {
        return currentScannerType;
    }

    public synchronized void setCurrentScannerType(int type) {
        this.currentScannerType = type;
    }

    public synchronized boolean isCurrentAutoReconnectionEnabled() {
        return currentAutoReconnectionState;
    }

    public synchronized boolean getCurrentAutoReconnectionState() {
        return currentAutoReconnectionState;
    }

    public synchronized void setCurrentAutoReconnectionState(boolean enabled) {
        this.currentAutoReconnectionState = enabled;
    }

    // ========== Scanner Operations State ==========

    public synchronized boolean isFirmwareUpdateInProgress() {
        return isFirmwareUpdateInProgress;
    }

    public synchronized boolean getFirmwareUpdateInProgress() {
        return isFirmwareUpdateInProgress;
    }

    public synchronized void setFirmwareUpdateInProgress(boolean inProgress) {
        this.isFirmwareUpdateInProgress = inProgress;
    }

    public synchronized boolean isSMSExecutionInProgress() {
        return isSMSExecutionInProgress;
    }

    public synchronized boolean getSMSExecutionInProgress() {
        return isSMSExecutionInProgress;
    }

    public synchronized void setSMSExecutionInProgress(boolean inProgress) {
        this.isSMSExecutionInProgress = inProgress;
    }

    public synchronized boolean isScannerConnectedAfterSMS() {
        return isScannerConnectedAfterSMS;
    }

    public synchronized boolean getScannerConnectedAfterSMS() {
        return isScannerConnectedAfterSMS;
    }

    public synchronized void setScannerConnectedAfterSMS(boolean connected) {
        this.isScannerConnectedAfterSMS = connected;
    }

    public synchronized boolean isScannerIntentionallyDisconnected() {
        return intentionallyDisconnected;
    }

    public synchronized void setScannerIntentionallyDisconnected(boolean disconnected) {
        this.intentionallyDisconnected = disconnected;
    }

    // ========== Lists (Thread-safe via synchronization) ==========

    public synchronized List<DCSScannerInfo> getScannerInfoList() {
        return scannerInfoList;
    }

    public synchronized void setScannerInfoList(List<DCSScannerInfo> list) {
        scannerInfoList.clear();
        if (list != null) {
            scannerInfoList.addAll(list);
        }
    }

    public synchronized void clearScannerInfoList() {
        scannerInfoList.clear();
    }

    public synchronized List<Barcode> getBarcodeDataList() {
        return barcodeDataList;
    }

    public synchronized void setBarcodeDataList(List<Barcode> list) {
        barcodeDataList.clear();
        if (list != null) {
            barcodeDataList.addAll(list);
        }
    }

    public synchronized void clearBarcodeDataList() {
        barcodeDataList.clear();
    }

    // ========== Bulk Reset ==========

    public synchronized void reset() {
        isAnyScannerConnected = false;
        currentConnectedScannerID = SCANNER_ID_NONE;
        currentConnectedScanner = null;
        lastConnectedScanner = null;
        currentScannerName = "";
        currentScannerAddress = "";
        currentScannerId = SCANNER_ID_NONE;
        currentScannerType = -1;
        currentAutoReconnectionState = true;
        isFirmwareUpdateInProgress = false;
        isSMSExecutionInProgress = false;
        isScannerConnectedAfterSMS = false;
        intentionallyDisconnected = false;
        scannerInfoList.clear();
        barcodeDataList.clear();
    }
}
