package com.zebra.scannercontrol.app.ui.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.app.databinding.ActivitySupportedScannersBinding;
import com.zebra.scannercontrol.app.core.LifecycleCallbacksInSca;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.SupportedScannersViewModel;

public class SupportedScannersActivity extends AppCompatActivity {

    private SupportedScannersViewModel viewModel;
    private ActivitySupportedScannersBinding binding;

    /**
     * Initializes the supported scanners screen and applies shared UI settings.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySupportedScannersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(SupportedScannersViewModel.class);
        UIEnhancer.enableEdgeToEdge(binding.linearSupportScanners);
        UIEnhancer.configureOrientation(this);
    }

    /**
     * Closes the screen when the app moves to the background.
     */
    @Override
    protected void onPause() {
        super.onPause();
        if (viewModel.shouldFinishOnPause(isInBackgroundMode())) {
            finish();
        }
    }

    /**
     * Returns whether the app is currently running in the background.
     */
    public boolean isInBackgroundMode() {
        LifecycleCallbacksInSca callbacks = LifecycleCallbacksInSca.get();
        return callbacks != null && callbacks.isBackground();
    }
}
