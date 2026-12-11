package com.zebra.scannercontrol.app.ui.activities;

import static android.os.Build.VERSION.SDK_INT;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import android.provider.DocumentsContract;

import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivitySettingsBinding;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.SettingsViewModel;

import java.util.List;

public class SettingsActivity extends BaseActivity implements View.OnClickListener {

    // View Binding
    private ActivitySettingsBinding binding;

    // ViewModel
    private SettingsViewModel viewModel;

    // Adapters
    private ArrayAdapter<String> protocolAdapter;
    private ArrayAdapter<String> logFormatAdapter;

    // Dialog
    private Dialog dialogAddFriendlyName;

    // State flags
    private static int SMS_DIR_CHOOSER_RESPONSE = 119;
    private Uri persistedUri;
    public static Boolean isNavigateToChooseSMSDir = false;
    private final AppStateManager appStateManager = AppStateManager.getInstance();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize View Binding
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);
        viewModel.initialize(this);

        // Configure UI
        UIEnhancer.enableEdgeToEdge(binding.linearSettings);
        UIEnhancer.configureOrientation(this);

        // Initialize UI components
        initializeViews();

        // Setup observers
        setupObservers();
    }

    private void initializeViews() {
        // Setup button click listeners
        binding.btnResetAppDefaults.setOnClickListener(v -> resetDefaultSettings());
        binding.tableRowAddFriendlyName.setOnClickListener(this);
        binding.smsDirPathButton.setOnClickListener(this);

        // Setup switch listeners
        binding.autoDetection.setOnCheckedChangeListener((buttonView, isChecked) ->
                onAutoDetectionChanged(isChecked));

        binding.autoConnection.setOnCheckedChangeListener((buttonView, isChecked) ->
                onAutoConnectionChanged(isChecked));

        binding.autoReconnect.setOnCheckedChangeListener((buttonView, isChecked) ->
                onAutoReconnectChanged(isChecked));

        binding.bluetoothScannerDetection.setOnCheckedChangeListener((buttonView, isChecked) ->
                onScannerDiscoveryChanged(isChecked));

        binding.availableScanner.setOnCheckedChangeListener((buttonView, isChecked) ->
                onAvailableScannerChanged(isChecked));

        binding.activeScanner.setOnCheckedChangeListener((buttonView, isChecked) ->
                onActiveScannerChanged(isChecked));

        binding.barcodeEvent.setOnCheckedChangeListener((buttonView, isChecked) ->
                onBarcodeEventChanged(isChecked));

        binding.setFactoryDefaults.setOnCheckedChangeListener((buttonView, isChecked) ->
                onSetFactoryDefaultsChanged(isChecked));

        binding.classicDeviceFiltration.setOnCheckedChangeListener((buttonView, isChecked) ->
                onClassicDeviceFiltrationChanged(isChecked));

        binding.throwExceptions.setOnCheckedChangeListener((buttonView, isChecked) ->
                onThrowExceptionsChanged(isChecked));

        binding.pairPopupRemove.setOnCheckedChangeListener((buttonView, isChecked) ->
                onPairPopupRemoveChanged(isChecked));

        // Setup spinners
        setupProtocolSpinner();
        setupLogFormatSpinner();
    }

    private void setupObservers() {
        // Observe UI state changes
        viewModel.getUiState().observe(this, uiState -> {
            if (uiState != null) {
                updateUIFromState(uiState);
            }
        });

        // Observe settings changed flag
        viewModel.getSettingsChanged().observe(this, changed -> {
            if (changed != null) {
                binding.btnResetAppDefaults.setEnabled(changed);
            }
        });

        // Observe custom SMS directory path
        viewModel.getCustomSmsDirPath().observe(this, path -> {
            if (path != null && !path.equals("0")) {
                pathSetInTextView(path);
            }
        });

        // Observe bluetooth address
        viewModel.getBluetoothAddressLabel().observe(this, label -> {
            if (label != null) {
                binding.txtBtAddress.setText(label);
            }
        });

        viewModel.getShowBluetoothAddress().observe(this, show -> {
            if (show != null) {
                binding.tblRowBtAddress.setVisibility(show ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void updateUIFromState(com.zebra.scannercontrol.app.models.SettingsUiState uiState) {
        // Update switches without triggering listeners
        binding.autoDetection.setOnCheckedChangeListener(null);
        binding.autoConnection.setOnCheckedChangeListener(null);
        binding.autoReconnect.setOnCheckedChangeListener(null);
        binding.bluetoothScannerDetection.setOnCheckedChangeListener(null);
        binding.availableScanner.setOnCheckedChangeListener(null);
        binding.activeScanner.setOnCheckedChangeListener(null);
        binding.barcodeEvent.setOnCheckedChangeListener(null);
        binding.setFactoryDefaults.setOnCheckedChangeListener(null);
        binding.classicDeviceFiltration.setOnCheckedChangeListener(null);
        binding.throwExceptions.setOnCheckedChangeListener(null);
        binding.pairPopupRemove.setOnCheckedChangeListener(null);

        // Set values
        binding.autoDetection.setChecked(uiState.isAutoDetectionEnabled());
        binding.autoConnection.setChecked(uiState.isAutoConnectionEnabled());
        binding.autoReconnect.setChecked(uiState.isAutoReconnectEnabled());
        binding.bluetoothScannerDetection.setChecked(uiState.isBluetoothScannerDiscoveryEnabled());
        binding.availableScanner.setChecked(uiState.isNotifyAvailableEnabled());
        binding.activeScanner.setChecked(uiState.isNotifyActiveEnabled());
        binding.barcodeEvent.setChecked(uiState.isNotifyBarcodeEnabled());
        binding.setFactoryDefaults.setChecked(uiState.isSetFactoryDefaultsEnabled());
        binding.classicDeviceFiltration.setChecked(uiState.isClassicDeviceFiltrationEnabled());
        binding.throwExceptions.setChecked(uiState.isThrowExceptionsEnabled());
        binding.pairPopupRemove.setChecked(uiState.isPairPopupRemoveEnabled());

        // Update text colors
        updateTextColor(binding.txtAutoDetection, uiState.isAutoDetectionEnabled());
        updateTextColor(binding.txtAutoConnection, uiState.isAutoConnectionEnabled());
        updateTextColor(binding.txtAutoReconnect, uiState.isAutoReconnectEnabled());
        updateTextColor(binding.txtDiscoverBluetoothScanners, uiState.isBluetoothScannerDiscoveryEnabled());
        updateTextColor(binding.txtAvailableScanner, uiState.isNotifyAvailableEnabled());
        updateTextColor(binding.txtActiveScanner, uiState.isNotifyActiveEnabled());
        updateTextColor(binding.txtBarcodeEvent, uiState.isNotifyBarcodeEnabled());
        updateTextColor(binding.setFactoryDefaultsTxt, uiState.isSetFactoryDefaultsEnabled());
        updateTextColor(binding.txtFilterDevice, uiState.isClassicDeviceFiltrationEnabled());
        updateTextColor(binding.txtExceptionsThrow, uiState.isThrowExceptionsEnabled());
        updateTextColor(binding.txtPopupPairRemove, uiState.isPairPopupRemoveEnabled());

        // Update spinners
        binding.spinnerComProtocol.setSelection(uiState.getCommunicationProtocolIndex());
        binding.spinnerLogFormat.setSelection(uiState.getLogFormatIndex());

        // Enable friendly name based on filtration
        enableAddFriendlyName(uiState.isClassicDeviceFiltrationEnabled());

        // Restore listeners
        restoreSwitchListeners();
    }

    private void restoreSwitchListeners() {
        binding.autoDetection.setOnCheckedChangeListener((buttonView, isChecked) ->
                onAutoDetectionChanged(isChecked));
        binding.autoConnection.setOnCheckedChangeListener((buttonView, isChecked) ->
                onAutoConnectionChanged(isChecked));
        binding.autoReconnect.setOnCheckedChangeListener((buttonView, isChecked) ->
                onAutoReconnectChanged(isChecked));
        binding.bluetoothScannerDetection.setOnCheckedChangeListener((buttonView, isChecked) ->
                onScannerDiscoveryChanged(isChecked));
        binding.availableScanner.setOnCheckedChangeListener((buttonView, isChecked) ->
                onAvailableScannerChanged(isChecked));
        binding.activeScanner.setOnCheckedChangeListener((buttonView, isChecked) ->
                onActiveScannerChanged(isChecked));
        binding.barcodeEvent.setOnCheckedChangeListener((buttonView, isChecked) ->
                onBarcodeEventChanged(isChecked));
        binding.setFactoryDefaults.setOnCheckedChangeListener((buttonView, isChecked) ->
                onSetFactoryDefaultsChanged(isChecked));
        binding.classicDeviceFiltration.setOnCheckedChangeListener((buttonView, isChecked) ->
                onClassicDeviceFiltrationChanged(isChecked));
        binding.throwExceptions.setOnCheckedChangeListener((buttonView, isChecked) ->
                onThrowExceptionsChanged(isChecked));
        binding.pairPopupRemove.setOnCheckedChangeListener((buttonView, isChecked) ->
                onPairPopupRemoveChanged(isChecked));
    }

    private void updateTextColor(android.widget.TextView textView, boolean isEnabled) {
        int colorRes = isEnabled ? R.color.font_color : R.color.inactive_text;
        textView.setTextColor(ContextCompat.getColor(this, colorRes));
    }

    private void setupProtocolSpinner() {
        List<String> protocolList = viewModel.getProtocolOptions(0);
        protocolAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, protocolList);
        protocolAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerComProtocol.setAdapter(protocolAdapter);

        binding.spinnerComProtocol.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @SuppressLint("ApplySharedPref")
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                viewModel.saveCommunicationProtocol(position);
                initializeDcsSdkWithAppSettings();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupLogFormatSpinner() {
        List<String> logFormatList = viewModel.getLogFormatOptions();
        logFormatAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, logFormatList);
        logFormatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerLogFormat.setAdapter(logFormatAdapter);

        binding.spinnerLogFormat.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                viewModel.saveLogFormat(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    // ========== Switch Change Handlers ==========

    private void onAutoDetectionChanged(boolean isChecked) {
        updateTextColor(binding.txtAutoDetection, isChecked);
        viewModel.saveAutoDetection(isChecked);
        initializeDcsSdkWithAppSettings();
    }

    private void onAutoConnectionChanged(boolean isChecked) {
        updateTextColor(binding.txtAutoConnection, isChecked);
        viewModel.saveAutoConnection(isChecked);
        initializeDcsSdkWithAppSettings();
    }

    private void onAutoReconnectChanged(boolean isChecked) {
        updateTextColor(binding.txtAutoReconnect, isChecked);
        viewModel.saveAutoReconnect(isChecked, appStateManager.getScannerState().getCurrentScannerId());
        initializeDcsSdkWithAppSettings();
    }

    private void onScannerDiscoveryChanged(boolean isChecked) {
        updateTextColor(binding.txtDiscoverBluetoothScanners, isChecked);
        viewModel.saveScannerDiscovery(isChecked);
        initializeDcsSdkWithAppSettings();
    }

    private void onAvailableScannerChanged(boolean isChecked) {
        updateTextColor(binding.txtAvailableScanner, isChecked);
        viewModel.saveNotifyAvailable(isChecked);
        initializeDcsSdkWithAppSettings();
    }

    private void onActiveScannerChanged(boolean isChecked) {
        updateTextColor(binding.txtActiveScanner, isChecked);
        viewModel.saveNotifyActive(isChecked);
        initializeDcsSdkWithAppSettings();
    }

    private void onBarcodeEventChanged(boolean isChecked) {
        updateTextColor(binding.txtBarcodeEvent, isChecked);
        viewModel.saveNotifyBarcode(isChecked);
        initializeDcsSdkWithAppSettings();
    }

    private void onSetFactoryDefaultsChanged(boolean isChecked) {
        updateTextColor(binding.setFactoryDefaultsTxt, isChecked);
        viewModel.saveSetFactoryDefaults(isChecked);
        initializeDcsSdkWithAppSettings();
    }

    private void onClassicDeviceFiltrationChanged(boolean isChecked) {
        updateTextColor(binding.txtFilterDevice, isChecked);
        enableAddFriendlyName(isChecked);
        viewModel.saveClassicDeviceFiltration(isChecked);
        initializeDcsSdkWithAppSettings();
    }

    private void onThrowExceptionsChanged(boolean isChecked) {
        updateTextColor(binding.txtExceptionsThrow, isChecked);
        viewModel.saveThrowExceptions(isChecked);
        initializeDcsSdkWithAppSettings();
    }

    private void onPairPopupRemoveChanged(boolean isChecked) {
        updateTextColor(binding.txtPopupPairRemove, isChecked);
        viewModel.savePairPopupRemove(isChecked);
        initializeDcsSdkWithAppSettings();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tableRowAddFriendlyName) {
            openAddFriendlyNameDialog();
        } else if (id == R.id.sms_dir_path_button) {
            isNavigateToChooseSMSDir = true;
            startActivityForResult(
                    new Intent("android.intent.action.OPEN_DOCUMENT_TREE")
                            .putExtra("android.provider.extra.INITIAL_URI",
                                    DocumentsContract.buildRootsUri("com.android.externalstorage.documents")),
                    SMS_DIR_CHOOSER_RESPONSE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SMS_DIR_CHOOSER_RESPONSE && resultCode == RESULT_OK && data != null) {
            persistedUri = data.getData();
            if (persistedUri != null) {
                getContentResolver().takePersistableUriPermission(persistedUri,
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                manageSMSDirPath();
            }
        }
    }

    private void manageSMSDirPath() {
        String smsFolderPathString = viewModel.decodeSmsFolderPath(persistedUri);
        if (viewModel.isSmsFolderPathCompatible(smsFolderPathString)) {
            viewModel.saveCustomSmsDir(smsFolderPathString);
            pathSetInTextView(smsFolderPathString);
            isNavigateToChooseSMSDir = false;
        } else {
            showAlertDialogToNavigatePermission(smsFolderPathString);
        }
    }

    private void showAlertDialogToNavigatePermission(String smsFolderPathString) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Incompatible folder Selected...!!")
                .setMessage("The selected folder is: " + smsFolderPathString +
                        ". Please select folder inside Documents or Download")
                .setCancelable(false)
                .setPositiveButton("OK", (dialog, id) -> {
                    try {
                        startActivityForResult(
                                new Intent("android.intent.action.OPEN_DOCUMENT_TREE")
                                        .putExtra("android.provider.extra.INITIAL_URI",
                                                DocumentsContract.buildRootsUri("com.android.externalstorage.documents")),
                                SMS_DIR_CHOOSER_RESPONSE);
                    } catch (Exception ex) {
                        // Handle exception
                    }
                });
        builder.create().show();
    }

    private void pathSetInTextView(String path) {
        binding.smsDirPathButton.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        binding.smsDirPathButton.setSelected(true);
        binding.smsDirPathButton.setSingleLine(true);
        binding.smsDirPathButton.setText(path);
        if (SDK_INT >= Build.VERSION_CODES.M) {
            binding.smsDirPathButton.setTextColor(getColor(R.color.font_color));
        }
    }

    private void openAddFriendlyNameDialog() {
        if (dialogAddFriendlyName == null) {
            dialogAddFriendlyName = new Dialog(SettingsActivity.this);
            dialogAddFriendlyName.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialogAddFriendlyName.setContentView(R.layout.dialog_add_friendly_name);

            android.widget.EditText editTextFriendlyName = dialogAddFriendlyName.findViewById(R.id.editTextFriendlyName);
            android.widget.TextView cancelButton = dialogAddFriendlyName.findViewById(R.id.textViewCancel);
            android.widget.TextView addButton = dialogAddFriendlyName.findViewById(R.id.textViewAdd);

            cancelButton.setOnClickListener(v -> {
                dialogAddFriendlyName.dismiss();
                dialogAddFriendlyName = null;
            });

            addButton.setOnClickListener(v -> {
                String customizedFriendlyName = editTextFriendlyName.getText().toString().trim();
                if (!customizedFriendlyName.isEmpty()) {
                    viewModel.addCustomFriendlyName(customizedFriendlyName);
                    dialogAddFriendlyName.dismiss();
                    dialogAddFriendlyName = null;
                } else {
                    Toast.makeText(SettingsActivity.this,
                            getString(R.string.enter_friendly_name),
                            Toast.LENGTH_SHORT).show();
                }
            });

            dialogAddFriendlyName.setCancelable(false);
            dialogAddFriendlyName.setCanceledOnTouchOutside(false);
            dialogAddFriendlyName.show();

            Window window = dialogAddFriendlyName.getWindow();
            if (window != null) {
                window.setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            }
        }
    }

    private void enableAddFriendlyName(boolean enable) {
        int colorRes = enable ? R.color.font_color : R.color.inactive_text;
        binding.txtAddFriendlyName.setTextColor(ContextCompat.getColor(this, colorRes));
        binding.tableRowAddFriendlyName.setEnabled(enable);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.no_items, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadSettings();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (viewModel.shouldFinishOnPause(isInBackgroundMode(getApplicationContext()), isNavigateToChooseSMSDir)) {
            finish();
        }
    }

    private void resetDefaultSettings() {
        viewModel.resetToDefaults();
        binding.spinnerComProtocol.setSelection(0);
        binding.spinnerLogFormat.setSelection(0);
    }

    @SuppressLint("ApplySharedPref")
    public void clearBTAddress(View view) {
        viewModel.clearBluetoothAddress();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}