package com.zebra.scannercontrol.app.ui.activities;

import android.os.Bundle;
import android.view.Menu;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.databinding.ActivityNotificationsBinding;
import com.zebra.scannercontrol.app.models.NotificationsUiState;
import com.zebra.scannercontrol.app.viewmodels.NotificationsViewModel;

public class NotificationsActivity extends AppCompatActivity {

    private ActivityNotificationsBinding binding;
    private NotificationsViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotificationsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(NotificationsViewModel.class);
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyUiState(viewModel.getSavedSettings());
    }

    private void applyUiState(NotificationsUiState uiState) {
        binding.notAvailableScanner.setChecked(uiState.isAvailableScanner());
        binding.notActiveScanner.setChecked(uiState.isActiveScanner());
        binding.notBarcodeEvent.setChecked(uiState.isBarcodeEvent());
        binding.notImageEvent.setChecked(uiState.isImageEvent());
        binding.notVideoEvent.setChecked(uiState.isVideoEvent());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.no_items, menu);
        return true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        viewModel.saveSettings(currentUiState());
    }

    private NotificationsUiState currentUiState() {
        return new NotificationsUiState(
                binding.notAvailableScanner.isChecked(),
                binding.notActiveScanner.isChecked(),
                binding.notBarcodeEvent.isChecked(),
                binding.notImageEvent.isChecked(),
                binding.notVideoEvent.isChecked());
    }
}