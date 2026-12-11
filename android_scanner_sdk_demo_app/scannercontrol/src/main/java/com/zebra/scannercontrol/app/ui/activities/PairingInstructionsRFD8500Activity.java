package com.zebra.scannercontrol.app.ui.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.app.databinding.ActivityPairingInstructionsRfd8500Binding;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.PairingInstructionsRfd8500UiState;
import com.zebra.scannercontrol.app.viewmodels.PairingInstructionsRfd8500ViewModel;

public class PairingInstructionsRFD8500Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityPairingInstructionsRfd8500Binding binding = ActivityPairingInstructionsRfd8500Binding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        PairingInstructionsRfd8500ViewModel viewModel = new ViewModelProvider(this).get(PairingInstructionsRfd8500ViewModel.class);
        PairingInstructionsRfd8500UiState uiState = viewModel.getUiState();
        if (uiState.shouldEnableEdgeToEdge()) {
            UIEnhancer.enableEdgeToEdge(binding.linearPairInstructions);
        }
        UIEnhancer.configureOrientation(this);
    }

}
