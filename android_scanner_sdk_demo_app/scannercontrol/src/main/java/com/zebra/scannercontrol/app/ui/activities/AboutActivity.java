package com.zebra.scannercontrol.app.ui.activities;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.databinding.ActivityAboutBinding;
import com.zebra.scannercontrol.app.core.LifecycleCallbacksInSca;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.AboutUiState;
import com.zebra.scannercontrol.app.viewmodels.AboutViewModel;

public class AboutActivity extends AppCompatActivity {
    private ActivityAboutBinding binding;

    /**
     * Initializes the About screen and shows app and SDK version details.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        UIEnhancer.enableEdgeToEdge(binding.linearAbout);
        UIEnhancer.configureOrientation(this);

        AboutViewModel aboutViewModel = new ViewModelProvider(this).get(AboutViewModel.class);
        AboutUiState aboutUiState = aboutViewModel.getAboutUiState();
        if (aboutUiState != null) {
            binding.about.setText(getString(
                    R.string.about_screen_text,
                    aboutUiState.getAppName(),
                    aboutUiState.getVersionName(),
                    aboutUiState.getSdkVersion()));
        }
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
     * Handles action bar item selections such as the Up button.
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Closes the screen when the app moves to the background.
     */
    @Override
    protected void onPause() {
        super.onPause();
        if (isInBackgroundMode()) {
            finish();
        }
    }

    /**
     * Returns whether the app is currently running in the background.
     */
    public boolean isInBackgroundMode() {
        LifecycleCallbacksInSca lifecycleCallbacks = LifecycleCallbacksInSca.get();
        return lifecycleCallbacks != null && lifecycleCallbacks.isBackground();
    }


}
