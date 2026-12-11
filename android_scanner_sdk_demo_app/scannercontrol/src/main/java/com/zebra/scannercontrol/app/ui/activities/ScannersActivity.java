package com.zebra.scannercontrol.app.ui.activities;

import android.annotation.SuppressLint;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.navigation.NavigationView;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.ui.adapters.AvailableScannerListAdapter;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityScannersBinding;
import com.zebra.scannercontrol.app.databinding.DialogClassicDiscoverableBinding;
import com.zebra.scannercontrol.app.helpers.model.AvailableScanner;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.ScannersUiState;
import com.zebra.scannercontrol.app.service.receivers.NotificationsReceiver;
import com.zebra.scannercontrol.app.viewmodels.ScannersViewModel;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScannersActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener, ScannerAppEngine.IScannerAppEngineDevListDelegate {

    private static final int EVENT = 2;
    private static final int CREATE = 3;
    private static int checkedScanner = -1;

    static boolean launchFromFCS = false;

    AvailableScannerListAdapter lastConnectedScannerListAdapter;
    AvailableScannerListAdapter availableScannerListAdapter;

    ListView lastConnectedScanner;
    ListView otherScanners;

    ArrayList<AvailableScanner> lastConnectedScannerList;
    ArrayList<AvailableScanner> scannersList;
    static AvailableScanner curAvailableScanner = null;

    private CustomProgressDialog progressDialog;
    private AlertDialog classicDiscoverableDialog;
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService scannerConnectionExecutor = Executors.newSingleThreadExecutor();
    private ScannerConnectionTask cmdExecTask = null;
    private ScannersViewModel viewModel;
    private ActivityScannersBinding binding;
    private final AppStateManager appStateManager = AppStateManager.getInstance();
    private final AdapterView.OnItemClickListener mDeviceClickListener = (av, v, position, id) -> {
        checkedScanner = position;
        AvailableScanner availableScanner = scannersList.get(position);
        ConnectToScanner(availableScanner, scannersList);
    };

    private final AdapterView.OnItemClickListener mDeviceClickListenerLastConnected = (av, v, position, id) -> {
        checkedScanner = position;
        AvailableScanner availableScanner = lastConnectedScannerList.get(position);
        ConnectToScanner(availableScanner, lastConnectedScannerList);
    };

    /**
     * Initializes the scanners screen, list adapters, and scanner discovery UI.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityScannersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(ScannersViewModel.class);
        viewModel.loadLaunchState(getIntent());
        UIEnhancer.enableEdgeToEdge(binding.linearScanners);
        UIEnhancer.configureOrientation(this);
        addDevListDelegate(this);
        configureNotificationAvailable(true);

        otherScanners = binding.otherScanners;
        scannersList = new ArrayList<>();

        // Pure MVVM: Create adapter with LiveData binding
        availableScannerListAdapter = AvailableScannerListAdapter.create(this, viewModel.getAvailableScanners());
        otherScanners.setAdapter(availableScannerListAdapter);
        otherScanners.setOnItemClickListener(mDeviceClickListener);
        otherScanners.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        lastConnectedScanner = binding.lastConnectedScanner;
        lastConnectedScannerList = new ArrayList<>();

        // Pure MVVM: Create adapter with LiveData binding
        lastConnectedScannerListAdapter = AvailableScannerListAdapter.create(this, viewModel.getLastConnectedScanners());
        lastConnectedScanner.setAdapter(lastConnectedScannerListAdapter);
        lastConnectedScanner.setOnItemClickListener(mDeviceClickListenerLastConnected);
        lastConnectedScanner.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        UpdateScannerListView(CREATE);
        cancelDefaultNotification();

        launchFromFCS = viewModel.isLaunchFromFcs();
    }

    /**
     * Refreshes scanner lists on the main thread and updates the screen state.
     */
    @SuppressLint("HandlerLeak")
    private final Handler UpdateScannersHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(@NonNull Message msg) {
            updateScannersList();
            syncCurrentConnectedScannerState();
            viewModel.refreshScannerLists(getActualScannersList(), appStateManager.getScannerState().getLastConnectedScanner(), appStateManager.getScannerState().getCurrentConnectedScanner());
            bindScannerUiState(viewModel.getUiState());

            if (!lastConnectedScannerList.isEmpty()) {
                if (lastConnectedScannerList.get(0).isConnected()) {
                    if (viewModel.shouldLaunchConnectedScannerOnEvent(msg.what)) {
                        if (cmdExecTask == null || !cmdExecTask.isRunning()) {
                            appStateManager.getScannerState().setCurrentScannerName(lastConnectedScannerList.get(0).getScannerName());
                            appStateManager.getScannerState().setCurrentScannerAddress(lastConnectedScannerList.get(0).getScannerAddress());
                            appStateManager.getScannerState().setCurrentScannerId(lastConnectedScannerList.get(0).getScannerId());
                            appStateManager.getScannerState().setCurrentAutoReconnectionState(lastConnectedScannerList.get(0).isAutoReconnection());
                            appStateManager.getScannerState().setCurrentScannerType(lastConnectedScannerList.get(0).getConnectionType().value);
                            Intent intent = new Intent(ScannersActivity.this, ActiveScannerActivity.class);
                            intent.putExtra(Constants.SCANNER_NAME, appStateManager.getScannerState().getCurrentScannerName());
                            intent.putExtra(Constants.SCANNER_TYPE, lastConnectedScannerList.get(0).getConnectionType().value);
                            intent.putExtra(Constants.SCANNER_ADDRESS, appStateManager.getScannerState().getCurrentScannerAddress());
                            intent.putExtra(Constants.SCANNER_ID, appStateManager.getScannerState().getCurrentScannerId());
                            intent.putExtra(Constants.AUTO_RECONNECTION, appStateManager.getScannerState().getCurrentAutoReconnectionState());
                            intent.putExtra(Constants.CONNECTED, true);
                            intent.putExtra(Constants.SHOW_BARCODE_VIEW, false);
                            startActivity(intent);
                        }
                    }
                }
            }
        }
    };

    private void syncCurrentConnectedScannerState() {
        for (DCSScannerInfo device : getActualScannersList()) {
            if (device.isActive()) {
                appStateManager.getScannerState().setCurrentConnectedScanner(device);
                appStateManager.getScannerState().setLastConnectedScanner(appStateManager.getScannerState().getCurrentConnectedScanner());
                break;
            }
        }
    }

    private void bindScannerUiState(@NonNull ScannersUiState uiState) {
        // Pure MVVM: Update through ViewModel → LiveData → Adapter observes → UI updates
        viewModel.updateAvailableScanners(uiState.getAvailableScanners());
        viewModel.updateLastConnectedScanners(uiState.getLastConnectedScanners());

        // Keep local references for any Activity-level operations
        scannersList.clear();
        scannersList.addAll(uiState.getAvailableScanners());
        lastConnectedScannerList.clear();
        lastConnectedScannerList.addAll(uiState.getLastConnectedScanners());

        binding.lastConnectedScanner.setEnabled(uiState.isEnableLastScannerConnection());


        if (uiState.isShowNoScannersMessage()) {
            binding.otherScanners.setVisibility(View.GONE);
            binding.noScannersMessage.setVisibility(View.VISIBLE);
        } else {
            binding.otherScanners.setVisibility(View.VISIBLE);
            binding.noScannersMessage.setVisibility(View.GONE);
        }

        if (uiState.isShowLastConnectedSection()) {
            binding.tblRowLastConnectedScanner.setVisibility(View.VISIBLE);
        } else {
            binding.tblRowLastConnectedScanner.setVisibility(View.GONE);
        }
        binding.txtLastConnectedScanner.setText(uiState.getLastConnectedScannerTitle());
    }

    /**
     * Clears the default notification shown for scanner events.
     */
    private void cancelDefaultNotification() {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.cancel(NotificationsReceiver.DEFAULT_NOTIFICATION_ID);
        }
    }

    /**
     * Cleans up dialog, executor, notifications, delegates, and LiveData observers when destroyed.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }

        if (classicDiscoverableDialog != null && classicDiscoverableDialog.isShowing()) {
            classicDiscoverableDialog.dismiss();
        }

        // Clean up LiveData observer bindings (prevents memory leaks)
        if (availableScannerListAdapter != null) {
            availableScannerListAdapter.cleanup();
        }
        if (lastConnectedScannerListAdapter != null) {
            lastConnectedScannerListAdapter.cleanup();
        }

        scannerConnectionExecutor.shutdown();
        cancelDefaultNotification();
        removeDevListDelegate(this);
    }

    /**
     * Stops discovery and unregisters delegates while the screen is paused.
     */
    @Override
    protected void onPause() {
        super.onPause();
        removeDevListDelegate(this);
        // Stop discovery when the screen is not active.
        AppStateManager.sdkHandler.dcssdkStopScanningDevices();

        // The OS's own Bluetooth pairing confirmation dialog briefly backgrounds the app while a
        // pair/connect attempt is in flight - don't finish() out from under it, or the connection
        // task's completion callback runs against a dead activity once pairing resolves.
        boolean isConnectingToScanner = cmdExecTask != null && cmdExecTask.isRunning();
        if (isInBackgroundMode(getApplicationContext()) && !isConnectingToScanner) {
            finish();
        }
    }

    /**
     * Restores delegates and clears scanner notifications when resumed.
     */
    @Override
    protected void onResume() {
        super.onResume();
        cancelDefaultNotification();
        addDevListDelegate(this);
    }

    /**
     * Opens the connection help screen.
     */
    public void OnConnHelp(View v) {
        Intent intent = new Intent(this, ConnectionHelpActivity.class);
        startActivity(intent);
    }

    /**
     * Requests a scanner list refresh through the update handler.
     */
    private void UpdateScannerListView(int what) {
        Message msg = new Message();
        msg.what = what;
        UpdateScannersHandler.sendMessage(msg);
    }

    /**
     * Inflates the scanners action bar menu.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.scanners, menu);
        return true;
    }

    /**
     * Handles action bar actions such as refresh and Up navigation.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_add) {
            updateScannersList();
            return true;
        }
        if (itemId == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Returns to the active scanner or home flow depending on connection state.
     */
    @Override
    public void onBackPressed() {
        if (viewModel.shouldOpenActiveScannerOnBack(appStateManager.getAnyScannerConnectedStatus())) {
            Intent intent = new Intent(ScannersActivity.this, ActiveScannerActivity.class);
            intent.putExtra(Constants.SCANNER_NAME, curAvailableScanner.getScannerName());
            intent.putExtra(Constants.SCANNER_ADDRESS, curAvailableScanner.getScannerAddress());
            intent.putExtra(Constants.SCANNER_ID, curAvailableScanner.getScannerId());
            intent.putExtra(Constants.AUTO_RECONNECTION, curAvailableScanner.isAutoReconnection());
            intent.putExtra(Constants.CONNECTED, true);
            startActivity(intent);
        } else {
            if (launchFromFCS) {
                Intent mainIntent = new Intent(this, HomeActivity.class);
                startActivity(mainIntent);
            } else {
                super.onBackPressed();
            }
        }
    }

    /**
     * Handles navigation drawer selections for the scanners screen.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        return false;
    }

    /**
     * Starts or resumes connection flow for the selected scanner.
     */
    private void ConnectToScanner(AvailableScanner availableScanner, ArrayList<AvailableScanner> scanners) {
        for (DCSScannerInfo device : getActualScannersList()) {
            if (device.getScannerID() == availableScanner.getScannerId()) {
                availableScanner.setIsAutoReconnection(device.isAutoCommunicationSessionReestablishment());
            }
        }
        if (availableScanner != null) {
            if (!availableScanner.isConnected()) {
                if ((curAvailableScanner != null) && (!availableScanner.getScannerAddress().equals(curAvailableScanner.getScannerAddress()))) {
                    if (curAvailableScanner.isConnected()) {
                        disconnect(curAvailableScanner.getScannerId());
                    }
                }
                cmdExecTask = new ScannerConnectionTask(availableScanner, scanners);
                cmdExecTask.start();

            } else {
                curAvailableScanner = availableScanner;
                if (curAvailableScanner.isConnected()) {
                    appStateManager.getScannerState().setCurrentScannerName(availableScanner.getScannerName());
                    appStateManager.getScannerState().setCurrentScannerAddress(availableScanner.getScannerAddress());
                    appStateManager.getScannerState().setCurrentAutoReconnectionState(availableScanner.isAutoReconnection());
                    appStateManager.getScannerState().setCurrentScannerId(availableScanner.getScannerId());
                    Intent intent = new Intent(ScannersActivity.this, ActiveScannerActivity.class);
                    intent.putExtra(Constants.SCANNER_NAME, availableScanner.getScannerName());
                    intent.putExtra(Constants.SCANNER_ADDRESS, availableScanner.getScannerAddress());
                    intent.putExtra(Constants.SCANNER_ID, availableScanner.getScannerId());
                    intent.putExtra(Constants.AUTO_RECONNECTION, availableScanner.isAutoReconnection());
                    intent.putExtra(Constants.CONNECTED, true);
                    startActivity(intent);
                }
            }
        }
    }

    /**
     * Notifies the UI that scanner list content has changed.
     */
    @Override
    public boolean scannersListHasBeenUpdated() {
        UpdateScannerListView(EVENT);
        return true;
    }

    /**
     * Performs scanner connection work and updates UI when the attempt completes.
     */
    private final class ScannerConnectionTask {
        private final AvailableScanner scanner;
        private final ArrayList<AvailableScanner> scanners;
        private volatile boolean running;

        /**
         * Creates a task for connecting to the selected scanner.
         */
        private ScannerConnectionTask(AvailableScanner availableScanner, ArrayList<AvailableScanner> scanners) {
            this.scanner = availableScanner;
            this.scanners = scanners;
        }

        /**
         * Returns whether a scanner connection attempt is currently running.
         */
        boolean isRunning() {
            return running;
        }

        /**
         * Starts the scanner connection attempt and updates the UI with the result.
         */
        void start() {
            running = true;
            progressDialog = new CustomProgressDialog(ScannersActivity.this, "Connecting To scanner. Please Wait...");
            progressDialog.setCancelable(false);
            progressDialog.show();

            scannerConnectionExecutor.execute(() -> {
                DCSSDKDefs.DCSSDK_RESULT result = connect(scanner.getScannerId());
                boolean connected = result == DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_SUCCESS;
                if (connected) {
                    curAvailableScanner = scanner;
                    curAvailableScanner.setConnected(true);
                } else {
                    curAvailableScanner = null;
                }

                mainThreadHandler.post(() -> {
                    running = false;
                    if (progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }
                    if (!connected) {
                        showEnableClassicDiscoverable(scanners);
                        Toast.makeText(getApplicationContext(), "Unable to communicate with scanner", Toast.LENGTH_SHORT).show();
                        scannersListHasBeenUpdated();
                    }
                });
            });
        }
    }

    /**
     * Shows the barcode prompt used to enable classic discoverable mode.
     */
    public void showEnableClassicDiscoverable(ArrayList<AvailableScanner> scanners) {
        // The connection attempt runs on a background executor and posts back here when it
        // finishes. By then the activity may already be finishing/destroyed (e.g. moved to
        // background), so showing a dialog on its window would leak it. Bail out in that case.
        if (isFinishing() || isDestroyed()) {
            return;
        }

        DialogClassicDiscoverableBinding dialogBinding =
                DialogClassicDiscoverableBinding.inflate(getLayoutInflater());
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogBinding.getRoot());
        classicDiscoverableDialog = builder.show();

        dialogBinding.btnDismiss.setOnClickListener(v -> classicDiscoverableDialog.dismiss());
        dialogBinding.btnConnect.setOnClickListener(v -> {
            AvailableScanner availableScanner = scanners.get(checkedScanner);
            ConnectToScanner(availableScanner, scanners);
            classicDiscoverableDialog.dismiss();
        });
    }
}
