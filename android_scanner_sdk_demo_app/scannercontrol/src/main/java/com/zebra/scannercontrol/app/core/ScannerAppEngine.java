package com.zebra.scannercontrol.app.core;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.zebra.barcode.sdk.sms.ConfigurationUpdateEvent;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.FirmwareUpdateEvent;

import java.util.List;

/**
 * Interface to be implemented by classes that communicate with the Zebra Scanner SDK.
 * Provides methods for scanner discovery, connection management, event delegation,
 * command execution, and UI notifications.
 */
public interface ScannerAppEngine {

    // -----------------------------------------------------------------------------------------
    // Nested delegate interfaces
    // -----------------------------------------------------------------------------------------

    /**
     * Delegate notified when the list of available scanners changes
     * (scanner appeared or disappeared).
     */
    interface IScannerAppEngineDevListDelegate {
        /**
         * Called when the scanner list has been updated due to a scanner appearing
         * or disappearing.
         *
         * @return {@code true} if the event was handled
         */
        boolean scannersListHasBeenUpdated();
    }

    /**
     * Delegate notified about connection-state changes on individual scanners.
     */
    interface IScannerAppEngineDevConnectionsDelegate {
        /**
         * Called when a scanner has appeared (become discoverable).
         *
         * @param scannerID ID of the scanner that appeared
         * @return {@code true} if the event was handled
         */
        boolean scannerHasAppeared(int scannerID);

        /**
         * Called when a scanner has disappeared (is no longer discoverable).
         *
         * @param scannerID ID of the scanner that disappeared
         * @return {@code true} if the event was handled
         */
        boolean scannerHasDisappeared(int scannerID);

        /**
         * Called when a connection has been established with a scanner.
         *
         * @param scannerID ID of the scanner that connected
         * @return {@code true} if the event was handled
         */
        boolean scannerHasConnected(int scannerID);

        /**
         * Called when a connection with a scanner has been terminated.
         *
         * @param scannerID ID of the scanner that disconnected
         * @return {@code true} if the event was handled
         */
        boolean scannerHasDisconnected(int scannerID);
    }

    /**
     * Delegate notified about scanner data events (barcode, firmware update, image, video,
     * configuration update).
     */
    interface IScannerAppEngineDevEventsDelegate {
        /**
         * Called when a barcode has been scanned.
         *
         * @param barcodeData raw barcode bytes
         * @param barcodeType barcode symbology type identifier
         * @param scannerID   ID of the scanner that produced the barcode
         */
        void scannerBarcodeEvent(@NonNull byte[] barcodeData, int barcodeType, int scannerID);

        /**
         * Called when a firmware-update progress event is received.
         *
         * @param firmwareUpdateEvent event carrying progress and status details
         */
        void scannerFirmwareUpdateEvent(@NonNull FirmwareUpdateEvent firmwareUpdateEvent);

        /**
         * Called when image data has been received from a scanner.
         *
         * @param imageData raw image bytes
         */
        void scannerImageEvent(@NonNull byte[] imageData);

        /**
         * Called when video data has been received from a scanner.
         *
         * @param videoData raw video bytes
         */
        void scannerVideoEvent(@NonNull byte[] videoData);

        /**
         * Called when a configuration-update event is received.
         *
         * @param configurationUpdateEvent event carrying configuration details
         */
        void scannerConfigurationUpdateEvent(
                @NonNull ConfigurationUpdateEvent configurationUpdateEvent);
    }

    // -----------------------------------------------------------------------------------------
    // Initialisation & utilities
    // -----------------------------------------------------------------------------------------

    /**
     * Initialises the DCSSDK with the application's persisted settings.
     */
    void initializeDcsSdkWithAppSettings();

    /**
     * Displays a message dialog (only valid when the app is in the foreground).
     *
     * @param message text to display
     */
    void showMessageBox(@NonNull String message);

    /**
     * Posts a status-bar notification (used when the app is in the background).
     *
     * @param text notification text
     * @return notification ID
     */
    int showBackgroundNotification(@NonNull String text);

    /**
     * Cancels all previously posted background notifications.
     *
     * @return number of notifications dismissed, or a result code
     */
    int dismissBackgroundNotifications();

    /**
     * Returns whether the application is currently running in the background.
     *
     * @param context application or activity context
     * @return {@code true} if the app is in the background
     */
    boolean isInBackgroundMode(@NonNull Context context);

    // -----------------------------------------------------------------------------------------
    // Delegate management
    // -----------------------------------------------------------------------------------------

    /**
     * Registers a {@link IScannerAppEngineDevListDelegate} to receive scanner-list updates.
     *
     * @param delegate delegate to register
     */
    void addDevListDelegate(@NonNull IScannerAppEngineDevListDelegate delegate);

    /**
     * Registers a {@link IScannerAppEngineDevConnectionsDelegate} to receive
     * connection-state events.
     *
     * @param delegate delegate to register
     */
    void addDevConnectionsDelegate(@NonNull IScannerAppEngineDevConnectionsDelegate delegate);

    /**
     * Registers a {@link IScannerAppEngineDevEventsDelegate} to receive scanner data events.
     *
     * @param delegate delegate to register
     */
    void addDevEventsDelegate(@NonNull IScannerAppEngineDevEventsDelegate delegate);

    /**
     * Unregisters a previously added {@link IScannerAppEngineDevListDelegate}.
     *
     * @param delegate delegate to unregister
     */
    void removeDevListDelegate(@NonNull IScannerAppEngineDevListDelegate delegate);

    /**
     * Unregisters a previously added {@link IScannerAppEngineDevConnectionsDelegate}.
     *
     * <p><b>Note:</b> method name contains a historical typo ({@code Connectios} instead of
     * {@code Connections}); kept as-is to avoid breaking existing implementations.</p>
     *
     * @param delegate delegate to unregister
     */
    void removeDevConnectiosDelegate(@NonNull IScannerAppEngineDevConnectionsDelegate delegate);

    /**
     * Unregisters a previously added {@link IScannerAppEngineDevEventsDelegate}.
     *
     * @param delegate delegate to unregister
     */
    void removeDevEventsDelegate(@NonNull IScannerAppEngineDevEventsDelegate delegate);

    // -----------------------------------------------------------------------------------------
    // Scanner list & lookup
    // -----------------------------------------------------------------------------------------

    /**
     * Returns the current list of available (paired / discovered) scanners.
     *
     * @return list of {@link DCSScannerInfo}; never {@code null}, may be empty
     */
    @NonNull
    List<DCSScannerInfo> getActualScannersList();

    /**
     * Returns scanner information by its position in the list.
     *
     * @param dev_index zero-based index into the scanner list
     * @return {@link DCSScannerInfo} at the given index, or {@code null} if out of range
     */
    @Nullable
    DCSScannerInfo getScannerInfoByIdx(int dev_index);

    /**
     * Returns scanner information by scanner ID.
     *
     * @param scannerId unique scanner identifier
     * @return {@link DCSScannerInfo} for the scanner, or {@code null} if not found
     */
    @Nullable
    DCSScannerInfo getScannerByID(int scannerId);

    // -----------------------------------------------------------------------------------------
    // Scanner management
    // -----------------------------------------------------------------------------------------

    /**
     * Raises device notifications if any pending scanner events require user attention.
     */
    void raiseDeviceNotificationsIfNeeded();

    /**
     * Refreshes the internal scanner list from currently paired / discovered devices.
     */
    void updateScannersList();

    /**
     * Initiates a connection to the specified scanner.
     *
     * @param scannerId ID of the scanner to connect to
     * @return SDK result code
     */
    @NonNull
    DCSSDKDefs.DCSSDK_RESULT connect(int scannerId);

    /**
     * Terminates the connection with the specified scanner.
     *
     * @param scannerId ID of the scanner to disconnect from
     */
    void disconnect(int scannerId);

    /**
     * Enables or disables auto-reconnection for the specified scanner.
     *
     * @param scannerId ID of the scanner
     * @param enable    {@code true} to enable auto-reconnection, {@code false} to disable
     * @return SDK result code
     */
    @NonNull
    DCSSDKDefs.DCSSDK_RESULT setAutoReconnectOption(int scannerId, boolean enable);

    // -----------------------------------------------------------------------------------------
    // Discovery & notification configuration
    // -----------------------------------------------------------------------------------------

    /**
     * Enables or disables general scanner discovery.
     *
     * @param enable {@code true} to enable, {@code false} to disable
     */
    void enableScannersDetection(boolean enable);

    /**
     * Enables or disables Bluetooth scanner discovery.
     *
     * @param enable {@code true} to enable, {@code false} to disable
     */
    void enableBluetoothScannerDiscovery(boolean enable);

    /**
     * Configures whether "scanner available" notifications are posted.
     *
     * @param enable {@code true} to enable, {@code false} to disable
     */
    void configureNotificationAvailable(boolean enable);

    /**
     * Configures whether "scanner active" notifications are posted.
     *
     * @param enable {@code true} to enable, {@code false} to disable
     */
    void configureNotificationActive(boolean enable);

    /**
     * Configures whether "barcode received" notifications are posted.
     *
     * @param enable {@code true} to enable, {@code false} to disable
     */
    void configureNotificationBarcode(boolean enable);

    /**
     * Configures whether "image received" notifications are posted.
     *
     * @param enable {@code true} to enable, {@code false} to disable
     */
    void configureNotificationImage(boolean enable);

    /**
     * Configures whether "video received" notifications are posted.
     *
     * @param enable {@code true} to enable, {@code false} to disable
     */
    void configureNotificationVideo(boolean enable);

    /**
     * Sets the Bluetooth operational / connection mode.
     *
     * @param mode the mode to apply
     */
    void configureOperationalMode(@NonNull DCSSDKDefs.DCSSDK_MODE mode);

    // -----------------------------------------------------------------------------------------
    // Command execution
    // -----------------------------------------------------------------------------------------

    /**
     * Sends an opcode-based command to the specified scanner.
     *
     * @param opCode    operational opcode
     * @param inXML     input XML payload (may be {@code null} if not required)
     * @param outXML    {@link StringBuilder} that will receive the response XML
     * @param scannerID target scanner ID
     * @return {@code true} if the command succeeded
     */
    boolean executeCommand(@NonNull DCSSDKDefs.DCSSDK_COMMAND_OPCODE opCode,
                           @Nullable String inXML,
                           @Nullable StringBuilder outXML,
                           int scannerID);

    /**
     * Sends an SSI opcode-based command to the specified scanner.
     *
     * @param opCode    operational opcode
     * @param inXML     input XML payload (may be {@code null} if not required)
     * @param outXML    {@link StringBuilder} that will receive the response XML
     * @param scannerID target scanner ID
     * @return {@code true} if the command succeeded
     */
    boolean executeSSICommand(@NonNull DCSSDKDefs.DCSSDK_COMMAND_OPCODE opCode,
                              @Nullable String inXML,
                              @Nullable StringBuilder outXML,
                              int scannerID);
}
