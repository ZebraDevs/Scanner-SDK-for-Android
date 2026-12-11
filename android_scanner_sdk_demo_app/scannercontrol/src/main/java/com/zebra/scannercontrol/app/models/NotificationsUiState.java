package com.zebra.scannercontrol.app.models;

public class NotificationsUiState {
    private final boolean availableScanner;
    private final boolean activeScanner;
    private final boolean barcodeEvent;
    private final boolean imageEvent;
    private final boolean videoEvent;

    public NotificationsUiState(boolean availableScanner,
                                boolean activeScanner,
                                boolean barcodeEvent,
                                boolean imageEvent,
                                boolean videoEvent) {
        this.availableScanner = availableScanner;
        this.activeScanner = activeScanner;
        this.barcodeEvent = barcodeEvent;
        this.imageEvent = imageEvent;
        this.videoEvent = videoEvent;
    }

    public boolean isAvailableScanner() {
        return availableScanner;
    }

    public boolean isActiveScanner() {
        return activeScanner;
    }

    public boolean isBarcodeEvent() {
        return barcodeEvent;
    }

    public boolean isImageEvent() {
        return imageEvent;
    }

    public boolean isVideoEvent() {
        return videoEvent;
    }
}