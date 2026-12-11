package com.zebra.scannercontrol.app.core;

import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.File;

/**
 * AppSettingsRepository - Manages app settings and configuration state (MVVM-friendly).
 * Pure data layer with no UI concerns.
 * Thread-safe for concurrent access.
 */
public class AppSettingsRepository {

    // Notification settings
    private int operationalMode;
    private boolean scannerDetectionEnabled = false;
    private boolean scannerConnectionNotificationEnabled = false;
    private boolean classicFilterEnabled = false;
    private boolean eventActiveEnabled = false;
    private boolean eventAvailableEnabled = false;
    private boolean eventBarcodeEnabled = false;
    private boolean eventImageEnabled = false;
    private boolean eventVideoEnabled = false;
    private boolean eventBinaryDataEnabled = false;

    private boolean notificationActiveEnabled = false;
    private boolean notificationAvailableEnabled = false;
    private boolean notificationBarcodeEnabled = false;
    private boolean notificationImageEnabled = false;
    private boolean notificationVideoEnabled = false;
    private boolean notificationBinaryDataEnabled = false;

    // Virtual Tether state
    private boolean virtualTetherHostActivated = false;
    private boolean virtualTetherEventOccurred = false;

    // Firmware/File management
    @Nullable
    private Uri selectedFirmware;
    @Nullable
    private File firmwareFile;

    // UI/Display settings
    private int minScreenWidth = 360;

    // Intent management
    private volatile int intentId = 0xFFFF;

    // ========== Operational Mode ==========

    public synchronized int getOperationalMode() {
        return operationalMode;
    }

    public synchronized void setOperationalMode(int mode) {
        this.operationalMode = mode;
    }

    // ========== Event Settings ==========

    public synchronized boolean isScannerDetectionEnabled() {
        return scannerDetectionEnabled;
    }

    public synchronized void setScannerDetectionEnabled(boolean enabled) {
        this.scannerDetectionEnabled = enabled;
    }

    public synchronized boolean isScannerConnectionNotificationEnabled() {
        return scannerConnectionNotificationEnabled;
    }

    public synchronized void setScannerConnectionNotificationEnabled(boolean enabled) {
        this.scannerConnectionNotificationEnabled = enabled;
    }

    public synchronized boolean isClassicFilterEnabled() {
        return classicFilterEnabled;
    }

    public synchronized void setClassicFilterEnabled(boolean enabled) {
        this.classicFilterEnabled = enabled;
    }

    public synchronized boolean isEventActiveEnabled() {
        return eventActiveEnabled;
    }

    public synchronized void setEventActiveEnabled(boolean enabled) {
        this.eventActiveEnabled = enabled;
    }

    public synchronized boolean isEventAvailableEnabled() {
        return eventAvailableEnabled;
    }

    public synchronized void setEventAvailableEnabled(boolean enabled) {
        this.eventAvailableEnabled = enabled;
    }

    public synchronized boolean isEventBarcodeEnabled() {
        return eventBarcodeEnabled;
    }

    public synchronized void setEventBarcodeEnabled(boolean enabled) {
        this.eventBarcodeEnabled = enabled;
    }

    public synchronized boolean isEventImageEnabled() {
        return eventImageEnabled;
    }

    public synchronized void setEventImageEnabled(boolean enabled) {
        this.eventImageEnabled = enabled;
    }

    public synchronized boolean isEventVideoEnabled() {
        return eventVideoEnabled;
    }

    public synchronized void setEventVideoEnabled(boolean enabled) {
        this.eventVideoEnabled = enabled;
    }

    public synchronized boolean isEventBinaryDataEnabled() {
        return eventBinaryDataEnabled;
    }

    public synchronized void setEventBinaryDataEnabled(boolean enabled) {
        this.eventBinaryDataEnabled = enabled;
    }

    // ========== Notification Settings ==========

    public synchronized boolean isNotificationActiveEnabled() {
        return notificationActiveEnabled;
    }

    public synchronized void setNotificationActiveEnabled(boolean enabled) {
        this.notificationActiveEnabled = enabled;
    }

    public synchronized boolean isNotificationAvailableEnabled() {
        return notificationAvailableEnabled;
    }

    public synchronized void setNotificationAvailableEnabled(boolean enabled) {
        this.notificationAvailableEnabled = enabled;
    }

    public synchronized boolean isNotificationBarcodeEnabled() {
        return notificationBarcodeEnabled;
    }

    public synchronized void setNotificationBarcodeEnabled(boolean enabled) {
        this.notificationBarcodeEnabled = enabled;
    }

    public synchronized boolean isNotificationImageEnabled() {
        return notificationImageEnabled;
    }

    public synchronized void setNotificationImageEnabled(boolean enabled) {
        this.notificationImageEnabled = enabled;
    }

    public synchronized boolean isNotificationVideoEnabled() {
        return notificationVideoEnabled;
    }

    public synchronized void setNotificationVideoEnabled(boolean enabled) {
        this.notificationVideoEnabled = enabled;
    }

    public synchronized boolean isNotificationBinaryDataEnabled() {
        return notificationBinaryDataEnabled;
    }

    public synchronized void setNotificationBinaryDataEnabled(boolean enabled) {
        this.notificationBinaryDataEnabled = enabled;
    }

    // ========== Virtual Tether ==========

    public synchronized boolean isVirtualTetherHostActivated() {
        return virtualTetherHostActivated;
    }

    public synchronized void setVirtualTetherHostActivated(boolean activated) {
        this.virtualTetherHostActivated = activated;
    }

    public synchronized boolean isVirtualTetherEventOccurred() {
        return virtualTetherEventOccurred;
    }

    public synchronized void setVirtualTetherEventOccurred(boolean occurred) {
        this.virtualTetherEventOccurred = occurred;
    }

    // ========== Firmware/File Management ==========

    @Nullable
    public synchronized Uri getSelectedFirmware() {
        return selectedFirmware;
    }

    public synchronized void setSelectedFirmware(@Nullable Uri firmware) {
        this.selectedFirmware = firmware;
    }

    @Nullable
    public synchronized File getFirmwareFile() {
        return firmwareFile;
    }

    public synchronized void setFirmwareFile(@Nullable File file) {
        this.firmwareFile = file;
    }

    // ========== Display Settings ==========

    public synchronized int getMinScreenWidth() {
        return minScreenWidth;
    }

    public synchronized void setMinScreenWidth(int width) {
        this.minScreenWidth = width;
    }

    // ========== Intent Management ==========

    public int getIntentId() {
        return intentId;
    }

    public void setIntentId(int id) {
        this.intentId = id;
    }

    // ========== Bulk Reset ==========

    public synchronized void reset() {
        operationalMode = 0;
        scannerDetectionEnabled = false;
        scannerConnectionNotificationEnabled = false;
        classicFilterEnabled = false;
        eventActiveEnabled = false;
        eventAvailableEnabled = false;
        eventBarcodeEnabled = false;
        eventImageEnabled = false;
        eventVideoEnabled = false;
        eventBinaryDataEnabled = false;
        notificationActiveEnabled = false;
        notificationAvailableEnabled = false;
        notificationBarcodeEnabled = false;
        notificationImageEnabled = false;
        notificationVideoEnabled = false;
        notificationBinaryDataEnabled = false;
        virtualTetherHostActivated = false;
        virtualTetherEventOccurred = false;
        selectedFirmware = null;
        firmwareFile = null;
        minScreenWidth = 360;
        intentId = 0xFFFF;
    }
}

