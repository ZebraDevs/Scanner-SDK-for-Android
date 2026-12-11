package com.zebra.scannercontrol.app.ui.activities;

import android.content.res.Configuration;
import android.graphics.Point;
import android.os.Bundle;
import android.view.Display;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.app.helpers.ui.BarCodeView;
import com.zebra.scannercontrol.app.barcode.GenerateBarcode128B;
import com.zebra.scannercontrol.app.databinding.ActivityPairingInstructionsAllBinding;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.PairingInstructionsAllUiState;
import com.zebra.scannercontrol.app.viewmodels.PairingInstructionsAllViewModel;

public class PairingInstructionsAllActivity extends AppCompatActivity {

    private PairingInstructionsAllViewModel viewModel;
    private ActivityPairingInstructionsAllBinding binding;

    /**
     * Initializes the pairing instructions screen and renders the barcode.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPairingInstructionsAllBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(PairingInstructionsAllViewModel.class);
        UIEnhancer.enableEdgeToEdge(binding.linearPairAll);
        UIEnhancer.configureOrientation(this);

        reloadBarcode();
    }

    /**
     * Regenerates the barcode when configuration changes.
     */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        reloadBarcode();

    }

    /**
     * Creates and displays the factory-defaults pairing barcode.
     */
    private void reloadBarcode() {
        binding.setFactoryDefaultsBarcode.removeAllViews();
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -1);
        PairingInstructionsAllUiState uiState = viewModel.createUiState(getScreenWidth());
        GenerateBarcode128B barcode = new GenerateBarcode128B(uiState.getBarcodeData());
        BarCodeView barCodeView = new BarCodeView(this, barcode);
        barCodeView.setSize(uiState.getBarcodeWidth(), uiState.getBarcodeHeight());
        binding.setFactoryDefaultsBarcode.addView(barCodeView, layoutParams);
    }

    private int getScreenWidth() {
        Display display = getWindowManager().getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        return size.x;
    }

}
