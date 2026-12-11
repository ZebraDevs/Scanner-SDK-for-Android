package com.zebra.scannercontrol.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.ActionBar;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.app.databinding.ActivityDecodeImageBinding;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.models.DecodeImageUiState;
import com.zebra.scannercontrol.app.viewmodels.DecodeImageViewModel;

public class DecodeImageActivity extends BaseActivity implements ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {
    private DecodeImageViewModel viewModel;
    private ActivityDecodeImageBinding binding;

    /**
     * Initializes the decode image screen and displays the captured bitmap.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDecodeImageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(DecodeImageViewModel.class);

        DecodeImageUiState uiState = viewModel.getUiState();
        binding.imgViewSlowestDecodeImage.setImageBitmap(uiState.getDecodeImageBitmap());

        setSupportActionBar(binding.toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(uiState.getScreenTitle());
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
        }
    }

    /**
     * Unregisters connection delegates while the screen is paused.
     */
    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
    }

    /**
     * Restores connection delegates when the screen resumes.
     */
    @Override
    protected void onResume() {
        super.onResume();
        addDevConnectionsDelegate(this);
    }

    /**
     * Handles action bar item selections such as the Up button.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item){
        if (viewModel.shouldHandleNavigateUp(item.getItemId())) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Receives scanner appearance callbacks required by the delegate.
     */
    @Override
    public boolean scannerHasAppeared(int scannerID) {
        return false;
    }

    /**
     * Receives scanner disappearance callbacks required by the delegate.
     */
    @Override
    public boolean scannerHasDisappeared(int scannerID) {
        return false;
    }

    /**
     * Receives scanner connection callbacks required by the delegate.
     */
    @Override
    public boolean scannerHasConnected(int scannerID) {
        return false;
    }

    /**
     * Clears scanner state and returns to the home screen when disconnected.
     */
    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        viewModel.clearScannerSessionState();
        Intent intent = new Intent(DecodeImageActivity.this, viewModel.getHomeDestination());
        startActivity(intent);
        finish();
        return true;
    }
}
