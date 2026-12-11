package com.zebra.scannercontrol.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.databinding.ActivityConnectionHelpBinding;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.ConnectionHelpViewModel;
import com.zebra.scannercontrol.app.viewmodels.HelpDestination;
import com.zebra.scannercontrol.app.ui.activities.SupportedScannersActivity;
import com.zebra.scannercontrol.app.ui.activities.PairingInstructionsAllActivity;
import com.zebra.scannercontrol.app.ui.activities.PairingInstructionsRFD8500Activity;

public class ConnectionHelpActivity extends AppCompatActivity {
    private ConnectionHelpViewModel viewModel;
    private ActivityConnectionHelpBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityConnectionHelpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(ConnectionHelpViewModel.class);
        UIEnhancer.enableEdgeToEdge(binding.linearHelp);
        UIEnhancer.configureOrientation(this);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.no_items, menu);
        return true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isInBackgroundMode()) {
            finish();
        }
    }

    private boolean isInBackgroundMode() {
        return viewModel.isInBackgroundMode();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void loadSupportedScanners(View view) {
        launchHelpDestination(viewModel.getHelpDestinationForSupportedScanners());
    }

    public void loadPairingHelpAll(View view) {
        launchHelpDestination(viewModel.getHelpDestinationForPairingAll());
    }

    public void loadPairingHelpRFD8500(View view) {
        launchHelpDestination(viewModel.getHelpDestinationForPairingRfd8500());
    }

    private void launchHelpDestination(HelpDestination destination) {
        Class<?> activityClass = switch (destination) {
            case SCANNER_LIST -> SupportedScannersActivity.class;
            case PAIRING_ALL -> PairingInstructionsAllActivity.class;
            case PAIRING_RFD8500 -> PairingInstructionsRFD8500Activity.class;
            default -> throw new IllegalArgumentException("Unknown destination: " + destination);
        };
        startActivity(new Intent(this, activityClass));
    }
}