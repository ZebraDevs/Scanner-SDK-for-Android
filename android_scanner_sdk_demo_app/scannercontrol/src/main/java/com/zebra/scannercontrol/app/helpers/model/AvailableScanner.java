package com.zebra.scannercontrol.app.helpers.model;

import androidx.annotation.NonNull;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.DCSScannerInfo;

import java.util.Objects;

/**
 * Encapsulates scanner metadata and its current connection state.
 */
public class AvailableScanner implements Comparable<AvailableScanner> {

    // -------------------------------------------------------------------------
    // Fields
    // -------------------------------------------------------------------------

    private int scannerId;
    private String scannerName;
    private String scannerAddress;
    private boolean isConnected;
    private boolean isConnectable;
    private boolean isAutoReconnection;
    private DCSSDKDefs.DCSSDK_CONN_TYPES connectionType;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    /**
     * Convenience constructor that populates fields from a {@link DCSScannerInfo} object.
     *
     * @param activeScanner the scanner info returned by the SDK
     */
    public AvailableScanner(@NonNull DCSScannerInfo activeScanner) {
        this(
                activeScanner.getScannerID(),
                activeScanner.getScannerName(),
                activeScanner.getScannerHWSerialNumber(),
                activeScanner.isActive(),
                activeScanner.isAutoCommunicationSessionReestablishment(),
                activeScanner.getConnectionType()
        );
    }

    /**
     * Full constructor.
     *
     * @param scannerId        unique scanner identifier
     * @param scannerName      human-readable scanner name
     * @param scannerAddress   hardware serial or address
     * @param isConnected      whether the scanner is currently connected
     * @param isAutoReconnection whether auto-reconnection is enabled
     * @param connectionType   the type of connection (BT, USB, etc.)
     */
    public AvailableScanner(int scannerId,
                            String scannerName,
                            String scannerAddress,
                            boolean isConnected,
                            boolean isAutoReconnection,
                            DCSSDKDefs.DCSSDK_CONN_TYPES connectionType) {
        this.scannerId = scannerId;
        this.scannerName = scannerName;
        this.scannerAddress = scannerAddress;
        this.isConnected = isConnected;
        this.isAutoReconnection = isAutoReconnection;
        this.connectionType = connectionType;
        this.isConnectable = false;
    }

    // -------------------------------------------------------------------------
    // Getters & Setters
    // -------------------------------------------------------------------------

    public int getScannerId() {
        return scannerId;
    }

    public void setScannerId(int scannerId) {
        this.scannerId = scannerId;
    }

    public String getScannerName() {
        return scannerName;
    }

    public void setScannerName(String scannerName) {
        this.scannerName = scannerName;
    }

    public String getScannerAddress() {
        return scannerAddress;
    }

    public void setScannerAddress(String scannerAddress) {
        this.scannerAddress = scannerAddress;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public void setConnected(boolean isConnected) {
        this.isConnected = isConnected;
    }

    public boolean isConnectable() {
        return isConnectable;
    }

    public void setConnectable(boolean isConnectable) {
        this.isConnectable = isConnectable;
    }

    public void setIsConnectable(boolean isConnectable) {
        setConnectable(isConnectable);
    }

    public boolean isAutoReconnection() {
        return isAutoReconnection;
    }

    public void setAutoReconnection(boolean isAutoReconnection) {
        this.isAutoReconnection = isAutoReconnection;
    }

    public void setIsAutoReconnection(boolean isAutoReconnection) {
        setAutoReconnection(isAutoReconnection);
    }

    public DCSSDKDefs.DCSSDK_CONN_TYPES getConnectionType() {
        return connectionType;
    }

    public void setConnectionType(DCSSDKDefs.DCSSDK_CONN_TYPES connectionType) {
        this.connectionType = connectionType;
    }

    // -------------------------------------------------------------------------
    // Object overrides
    // -------------------------------------------------------------------------

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final AvailableScanner other = (AvailableScanner) obj;
        return Objects.equals(this.scannerName, other.scannerName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(scannerName);
    }

    @Override
    public int compareTo(@NonNull AvailableScanner other) {
        return this.toString().compareTo(other.toString());
    }

    @Override
    public String toString() {
        return scannerName + "\n" + scannerAddress;
    }
}
