package com.zebra.scannercontrol.app.ui.activities;

import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;

import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.CheckedTextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.databinding.ActivityBeeperSettingsBinding;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.BeeperSettingsUiState;
import com.zebra.scannercontrol.app.viewmodels.BeeperSettingsViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BeeperSettingsActivity extends BaseActivity implements View.OnClickListener {
    private static final String EXECUTE_COMMAND_MESSAGE = "Execute Command...";
    private static final ExecutorService COMMAND_EXECUTOR = Executors.newSingleThreadExecutor();

    private BeeperSettingsViewModel viewModel;
    private CustomProgressDialog progressDialog;
    private CheckedTextView lowVolumeView;
    private CheckedTextView mediumVolumeView;
    private CheckedTextView highVolumeView;
    private CheckedTextView lowFrequencyView;
    private CheckedTextView mediumFrequencyView;
    private CheckedTextView highFrequencyView;
    private ActivityBeeperSettingsBinding binding;

    /**
     * Initializes the beeper settings screen and its option views.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBeeperSettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(BeeperSettingsViewModel.class);
        viewModel.loadScannerInfo(getIntent());

        initializeOptionViews();
        renderUiState();
    }

    /**
     * Inflates the action bar menu for this screen.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.no_items, menu);
        return true;
    }

    /**
     * Refreshes beeper settings whenever the screen resumes.
     */
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadScannerInfo(getIntent());
        fetchBeeperSettings();
    }

    /**
     * Finds and wires up the beeper volume and frequency option views.
     */
    private void initializeOptionViews() {
        lowVolumeView = binding.lowVolume;
        mediumVolumeView = binding.mediumVolume;
        highVolumeView = binding.highVolume;
        lowFrequencyView = binding.lowFrequency;
        mediumFrequencyView = binding.mediumFrequency;
        highFrequencyView = binding.highFrequency;

        lowVolumeView.setOnClickListener(this);
        mediumVolumeView.setOnClickListener(this);
        highVolumeView.setOnClickListener(this);
        lowFrequencyView.setOnClickListener(this);
        mediumFrequencyView.setOnClickListener(this);
        highFrequencyView.setOnClickListener(this);
    }

    /**
     * Requests the current beeper settings from the selected scanner.
     */
    private void fetchBeeperSettings() {
        int scannerId = viewModel.getScannerId();

        if (scannerId != INVALID_SCANNER_ID) {
            executeCommandAsync(scannerId, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET,
                    viewModel.createFetchInXml());
        } else {
            Toast.makeText(this, Constants.INVALID_SCANNER_ID_MSG, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Sends a beeper setting update request to the scanner.
     */
    private void performBeeperSettings(String inXML) {
        int scannerId = viewModel.getScannerId();
        if (scannerId != INVALID_SCANNER_ID) {
            executeCommandAsync(scannerId, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET, inXML);
        }
    }

    /**
     * Executes a beeper-related command on a background thread.
     */
    private void executeCommandAsync(final int scannerId, final DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode,
                                     final String inXml) {
        showProgressDialog();
        COMMAND_EXECUTOR.execute(() -> {
            StringBuilder outXml = new StringBuilder();
            boolean result = executeCommand(opcode, inXml, outXml, scannerId);
            if (opcode == DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET && result) {
                viewModel.parseBeeperSettings(outXml.toString());
                postRenderUiState();
            }
            postCommandResult(opcode, result);
        });
    }

    /**
     * Displays the progress dialog while a beeper command is running.
     */
    private void showProgressDialog() {
        progressDialog = new CustomProgressDialog(BeeperSettingsActivity.this, EXECUTE_COMMAND_MESSAGE);
        progressDialog.show();
    }

    /**
     * Posts the command result back to the UI thread and shows any errors.
     */
    private void postCommandResult(final DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode, final boolean result) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                dismissDialog();
                if (!result) {
                    if (opcode == DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET) {
                        Toast.makeText(BeeperSettingsActivity.this, "Unable to fetch beeper settings", Toast.LENGTH_SHORT).show();
                    } else if (opcode == DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET) {
                        Toast.makeText(BeeperSettingsActivity.this, "Cannot perform the action", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    /**
     * Prepares and sends an XML request for the selected beeper setting value.
     */
    private void prepareInXML(int attribId, int attribValue) {
        if (viewModel.areSettingsFetched()) {
            performBeeperSettings(viewModel.createSetInXml(attribId, attribValue));
        } else {
            Toast.makeText(this, "Beeper settings have not been retrieved. Action will not be performed", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Handles taps on beeper setting options and updates the selected state.
     */
    @Override
    public void onClick(View view) {
        if (viewModel.isSelectionAlreadyActive(view.getId())) {
            Toast.makeText(this, "Already Active!!", Toast.LENGTH_SHORT).show();
        } else {
            BeeperSettingsViewModel.SelectionResult selectionResult = viewModel.selectOption(view.getId());
            renderUiState();
            if (selectionResult.isValid()) {
                prepareInXML(selectionResult.getAttribId(), selectionResult.getAttribValue());
            }
        }
    }

    /**
     * Marks one option as selected and clears the other related options.
     */
    private void updateCheckedState(CheckedTextView selectedView, CheckedTextView firstUncheckedView,
                                    CheckedTextView secondUncheckedView) {
        selectedView.setChecked(true);
        firstUncheckedView.setChecked(false);
        secondUncheckedView.setChecked(false);
    }

    private void renderUiState() {
        BeeperSettingsUiState uiState = viewModel.getUiState();
        renderVolumeSelection(uiState.getBeeperVolumeValue());
        renderFrequencySelection(uiState.getBeeperFrequencyValue());
    }

    private void postRenderUiState() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                renderUiState();
            }
        });
    }

    private void renderVolumeSelection(int volumeValue) {
        if (volumeValue == com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_VOLUME_LOW) {
            updateCheckedState(lowVolumeView, mediumVolumeView, highVolumeView);
        } else if (volumeValue == com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_VOLUME_MEDIUM) {
            updateCheckedState(mediumVolumeView, lowVolumeView, highVolumeView);
        } else if (volumeValue == com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_VOLUME_HIGH) {
            updateCheckedState(highVolumeView, lowVolumeView, mediumVolumeView);
        }
    }

    private void renderFrequencySelection(int frequencyValue) {
        if (frequencyValue == com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_FREQ_LOW) {
            updateCheckedState(lowFrequencyView, mediumFrequencyView, highFrequencyView);
        } else if (frequencyValue == com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_FREQ_MEDIUM) {
            updateCheckedState(mediumFrequencyView, lowFrequencyView, highFrequencyView);
        } else if (frequencyValue == com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_FREQ_HIGH) {
            updateCheckedState(highFrequencyView, lowFrequencyView, mediumFrequencyView);
        }
    }

    // Guard dialog dismissal when the activity is already finishing.
    private void dismissDialog() {
        if (progressDialog != null && progressDialog.isShowing() && !isFinishing()) {
            progressDialog.cancel();
        }
    }
}
