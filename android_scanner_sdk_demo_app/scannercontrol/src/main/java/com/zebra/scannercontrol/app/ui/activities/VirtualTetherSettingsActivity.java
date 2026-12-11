package com.zebra.scannercontrol.app.ui.activities;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.navigation.NavigationView;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityVirtualTetherSettingsBinding;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.core.LifecycleCallbacksInSca;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.service.VirtualTetherAlarmService;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.VirtualTetherSettingsViewModel;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.zebra.scannercontrol.app.helpers.Constants.VIRTUAL_TETHER_AUDIO_ALARM_PATTERN;
import static com.zebra.scannercontrol.app.helpers.Constants.VIRTUAL_TETHER_EVENT_NOTIFY;


/**
 * This class is responsible for handling activities related to scanner tethering, virtual tether audio settings and virtual tether alarm indication settings
 */
public class VirtualTetherSettingsActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener, ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {
    int scannerID;
    int pauseDuration = 3000;
    int simulationDuration = 5000;

    boolean isOnPause = false;

    Boolean virtualTetherSimulationOccurred;
    Boolean virtualTetherAlarmStopped;

    static Future<?> cmdExecTask = null;
    static Future<?> myAsyncTask = null;

    private VirtualTetherSettingsViewModel viewModel;
    private final ExecutorService backgroundExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    Handler simulationHandler;
    Handler pauseAlarmHandler;

    MenuItem pairNewScannerMenu;
    Menu menu;
    SwitchCompat enableVirtualTetherSwitch;
    SwitchCompat simulationSwitch;
    SwitchCompat virtualTetherHostFeedback;
    SwitchCompat virtualTetherHostVibrate;
    SwitchCompat virtualTetherHostAudioAlarm;
    SwitchCompat virtualTetherHostFlashingScreen;
    SwitchCompat virtualTetherHostPopUPMessage;
    Button pauseAlarmVirtualTetherButton;
    Button stopAlarmVirtualTetherButton;
    AlertDialog.Builder alertDialogForVirtualTetherPopupMessage;
    LinearLayout linearLayoutVirtualThether;
    ValueAnimator colorAnimation;
    AlertDialog alertDialogVirtualTetherPopupMessage;
    private ActivityVirtualTetherSettingsBinding binding;
    private SharedPreferences appPrefs;
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVirtualTetherSettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(VirtualTetherSettingsViewModel.class);
        viewModel.loadScannerInfo(getIntent());
        UIEnhancer.configureOrientation(this);
        appPrefs = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        setSupportActionBar(binding.appBar.subActionbar);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(R.string.title_activity_virtual_tether);
        }

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, binding.drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        binding.drawerLayout.setDrawerListener(toggle);
        toggle.syncState();

        linearLayoutVirtualThether = binding.appBar.contentVirtualTetherSettings.linearLayoutVirtualThether;

        UIEnhancer.enableEdgeForNavigationDrawer(binding.navView, this);
        binding.navView.setNavigationItemSelectedListener(this);
        menu = binding.navView.getMenu();
        pairNewScannerMenu = menu.findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        scannerID = viewModel.getScannerId();


        simulationSwitch = binding.appBar.contentVirtualTetherSettings.switchSimulation;
        enableVirtualTetherSwitch = binding.appBar.contentVirtualTetherSettings.switchEnableVirtualTether;
        virtualTetherHostFeedback = binding.appBar.contentVirtualTetherSettings.virtualTetherHostFeedback;
        virtualTetherHostVibrate = binding.appBar.contentVirtualTetherSettings.virtualTetherHostVibrate;
        virtualTetherHostAudioAlarm = binding.appBar.contentVirtualTetherSettings.virtualTetherHostAudioAlarm;
        virtualTetherHostFlashingScreen = binding.appBar.contentVirtualTetherSettings.virtualTetherHostFlashingScreen;
        virtualTetherHostPopUPMessage = binding.appBar.contentVirtualTetherSettings.virtualTetherHostPopUpMessage;

        pauseAlarmVirtualTetherButton = binding.appBar.contentVirtualTetherSettings.btnPauseAlarm;
        stopAlarmVirtualTetherButton = binding.appBar.contentVirtualTetherSettings.btnVirtualTetherStopAlarmOnHost;

        alertDialogForVirtualTetherPopupMessage = new AlertDialog.Builder(this);
        simulationHandler = new Handler();
        pauseAlarmHandler = new Handler();
        loadSavedSettings();
        appStateManager.getAppSettings().setVirtualTetherEventOccurred(getIntent().getBooleanExtra(VIRTUAL_TETHER_EVENT_NOTIFY, false));
        if(appStateManager.getAppSettings().isVirtualTetherEventOccurred() || appStateManager.getAppSettings().isVirtualTetherHostActivated()) {
            appStateManager.getAppSettings().setVirtualTetherHostActivated(false);
            stopAlarmVirtualTetherButton.setEnabled(true);
            virtualTetherAlarmStopped = false;
            showVirtualTetherPopUpMessage();
            enableFlashScreen();
            startVirtualTetherAudioAlarmFunction();
            startVirtualTetherVibrateAlarm();

        }


        stopAlarmVirtualTetherButton.setOnClickListener(v -> {
            boolean hasVibrator = vibrator.hasVibrator();
            if (appStateManager.getAppSettings().isVirtualTetherEventOccurred() || appStateManager.getAppSettings().isVirtualTetherHostActivated() ||virtualTetherSimulationOccurred) {
                if (hasVibrator) {
                    vibrator.cancel();
                }
                stopVirtualTetherAudioAlarmFunction();
                stopAlarmVirtualTetherButton.setEnabled(false);
                appStateManager.getAppSettings().setVirtualTetherHostActivated(false);
                virtualTetherAlarmStopped = true;

                if (colorAnimation != null) {
                    linearLayoutVirtualThether.setBackgroundColor(getResources().getColor(R.color.clear_color));
                    colorAnimation.removeAllListeners();
                    colorAnimation.cancel();
                }


            }
        });

        pauseAlarmVirtualTetherButton.setOnClickListener(v -> {
            isOnPause = true;
            simulationHandler.removeCallbacksAndMessages(null);
            stopVirtualTetherSimulation();
            pauseAlarmVirtualTetherButton.setEnabled(false);
            simulationSwitch.setClickable(false);

            pauseAlarmHandler.postDelayed(new Runnable() {
                public void run() {
                    pauseAlarmVirtualTetherButton.setEnabled(true);

                    initiateVirtualTetherSimulation();

                }
            }, pauseDuration);


        });
        enableVirtualTetherSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (isChecked) {
                enableVirtualTetherAlarm();
                enableHostFeedback();
            } else {
                disableVirtualTetherAlarm();
                disableHostFeedback();
            }
        });

        virtualTetherHostFeedback.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (isChecked) {
                appPrefs.edit().putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_FEEDBACK, true).apply();
                if (!virtualTetherHostVibrate.isChecked() || !virtualTetherHostAudioAlarm.isChecked() || !virtualTetherHostFlashingScreen.isChecked() || !virtualTetherHostPopUPMessage.isChecked()) {
                    enableHostFeedbackOptions();
                }
            } else {
                appPrefs.edit().putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_FEEDBACK, false).apply();
                disableHostFeedbackOptions();

            }
        });
        virtualTetherHostVibrate.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (isChecked) {
                appPrefs.edit().putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_VIBRATION_ALARM, true).apply();
            } else {
                appPrefs.edit().putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_VIBRATION_ALARM, false).apply();
                boolean hasVibrator = vibrator.hasVibrator();
                if (hasVibrator) {
                    vibrator.cancel();
                }
            }
            disableHostFeedbackSwitch();
        });
        virtualTetherHostAudioAlarm.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                appPrefs.edit().putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_AUDIO_ALARM, true).apply();
            } else {
                appPrefs.edit().putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_AUDIO_ALARM, false).apply();
            }
            disableHostFeedbackSwitch();
        });
        virtualTetherHostFlashingScreen.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                appPrefs.edit().putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_SCREEN_FLASH, true).apply();

            } else {
                appPrefs.edit().putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_SCREEN_FLASH, false).apply();
            }
            disableHostFeedbackSwitch();
        });
        virtualTetherHostPopUPMessage.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                appPrefs.edit().putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_POPUP_MESSAGE, true).apply();
            } else {
                appPrefs.edit().putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_POPUP_MESSAGE, false).apply();
            }
            disableHostFeedbackSwitch();
        });

        simulationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (isChecked) {
                pauseAlarmHandler.removeCallbacksAndMessages(null);
                initiateVirtualTetherSimulation();

                simulateVirtualTetherHostFeedback();
                virtualTetherSimulationOccurred=true;
                stopVirtualTetherHostFeedbackSimulation();
            }

        });

    }

    /**
     * Enable the screen flashing
     */
    private void enableFlashScreen() {
        if (appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_SCREEN_FLASH, true)) {
            int colorFrom = getResources().getColor(R.color.light_gray);
            int colorTo = getResources().getColor(R.color.blue);
            colorAnimation = ObjectAnimator.ofInt(linearLayoutVirtualThether, Constants.PREF_VIRTUAL_TETHER_HOST_BACKGROUND_COLOR, colorFrom, colorTo);
            colorAnimation.setDuration(Constants.VIRTUAL_TETHER_HOST_ANIMATION_DURATION);
            colorAnimation.setEvaluator(new ArgbEvaluator());
            colorAnimation.setRepeatCount(ValueAnimator.INFINITE);
            colorAnimation.setRepeatMode(ValueAnimator.REVERSE);
            colorAnimation.start();
        }
    }

    /**
     * This method is used to validate host feedback slider button with host feedback options
     */
    private void disableHostFeedbackSwitch() {
        if (!virtualTetherHostVibrate.isChecked() && !virtualTetherHostAudioAlarm.isChecked() && !virtualTetherHostFlashingScreen.isChecked() && !virtualTetherHostPopUPMessage.isChecked()) {
            virtualTetherHostFeedback.setChecked(false);
        } else if (virtualTetherHostVibrate.isChecked() || virtualTetherHostAudioAlarm.isChecked() || virtualTetherHostFlashingScreen.isChecked() || virtualTetherHostPopUPMessage.isChecked()) {
            virtualTetherHostFeedback.setChecked(true);
        }
    }

    /**
     * This method is used to enable all virtual tether host feedback slider buttons
     */
    private void enableHostFeedback() {

        virtualTetherHostFeedback.setEnabled(true);
        virtualTetherHostVibrate.setEnabled(true);
        virtualTetherHostAudioAlarm.setEnabled(true);
        virtualTetherHostFlashingScreen.setEnabled(true);
        virtualTetherHostPopUPMessage.setEnabled(true);

        virtualTetherHostFeedback.setChecked(true);
        virtualTetherHostVibrate.setChecked(true);
        virtualTetherHostAudioAlarm.setChecked(true);
        virtualTetherHostFlashingScreen.setChecked(true);
        virtualTetherHostPopUPMessage.setChecked(true);
    }

    /**
     * This method is used to enable all virtual tether host feedback options slider buttons
     */
    private void enableHostFeedbackOptions() {
        if (enableVirtualTetherSwitch.isChecked()) {
            virtualTetherHostVibrate.setChecked(true);
            virtualTetherHostAudioAlarm.setChecked(true);
            virtualTetherHostFlashingScreen.setChecked(true);
            virtualTetherHostPopUPMessage.setChecked(true);
        }
    }

    /**
     * This method is used to disable all virtual tether host feedback options slider buttons
     */
    private void disableHostFeedbackOptions() {
        virtualTetherHostVibrate.setChecked(false);
        virtualTetherHostAudioAlarm.setChecked(false);
        virtualTetherHostFlashingScreen.setChecked(false);
        virtualTetherHostPopUPMessage.setChecked(false);
    }

    /**
     * This method is used to disable all virtual tether host feedback slider buttons
     */
    private void disableHostFeedback() {
        virtualTetherHostFeedback.setEnabled(false);
        virtualTetherHostVibrate.setEnabled(false);
        virtualTetherHostAudioAlarm.setEnabled(false);
        virtualTetherHostFlashingScreen.setEnabled(false);
        virtualTetherHostPopUPMessage.setEnabled(false);
        virtualTetherHostFeedback.setChecked(false);
        virtualTetherHostVibrate.setChecked(false);
        virtualTetherHostAudioAlarm.setChecked(false);
        virtualTetherHostFlashingScreen.setChecked(false);
        virtualTetherHostPopUPMessage.setChecked(false);
    }

    /**
     * This method is responsible for simulating the Virtual Tether audio, LED, haptics and illumination alarms.
     */
    public void startVirtualTetherSimulation() {
        pauseAlarmVirtualTetherButton.setEnabled(true);
        pauseAlarmVirtualTetherButton.setClickable(true);
        simulationSwitch.setChecked(true);
        simulationSwitch.setClickable(false);
        String in_xml_for_simulation = viewModel.buildStartSimulationRequestXml();
        cmdExecTask = runFireAndForgetCommand(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, in_xml_for_simulation);
    }

    /**
     * This method is responsible for stopping the simulation of the Virtual Tether audio, LED, haptics and illumination alarms.
     */
    public void stopVirtualTetherSimulation() {

        String in_xml_for_simulation = viewModel.buildStopSimulationRequestXml();
        cmdExecTask = runFireAndForgetCommand(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_SET_ACTION, in_xml_for_simulation);
        pauseAlarmVirtualTetherButton.setEnabled(false);
        pauseAlarmVirtualTetherButton.setClickable(false);

        if (!isOnPause) {
            simulationSwitch.setChecked(false);
            simulationSwitch.setClickable(true);
        }

    }
    /**
     * This method is responsible for stopping the simulation of the Virtual Tether host alarms.
     */
    public void stopVirtualTetherHostFeedbackSimulation() {


        final Handler simulationHandler = new Handler(Looper.getMainLooper());
        simulationHandler.postDelayed(new Runnable() {
            @Override
            public void run() {

                boolean hasVibrator = vibrator.hasVibrator();
                if (appStateManager.getAppSettings().isVirtualTetherEventOccurred() ||virtualTetherSimulationOccurred) {
                    if(virtualTetherHostPopUPMessage.isChecked()) {
                        alertDialogVirtualTetherPopupMessage.dismiss();
                    }
                    if (hasVibrator) {
                        vibrator.cancel();
                    }
                    stopVirtualTetherAudioAlarmFunction();
                    stopAlarmVirtualTetherButton.setEnabled(false);
                    appStateManager.getAppSettings().setVirtualTetherHostActivated(false);
                    virtualTetherAlarmStopped = true;

                    if (colorAnimation != null) {
                        linearLayoutVirtualThether.setBackgroundColor(getResources().getColor(R.color.clear_color));
                        colorAnimation.removeAllListeners();
                        colorAnimation.cancel();
                    }
                    virtualTetherSimulationOccurred=false;
                }
            }
        }, simulationDuration);


    }
    /**
     * This method is responsible for initiating the simulation process of Virtual Tether audio, LED ,haptics , illumination alarms
     */
    public void initiateVirtualTetherSimulation() {

        isOnPause = false;
        startVirtualTetherSimulation();

        simulationHandler.postDelayed(() -> stopVirtualTetherSimulation(), simulationDuration);

    }

    /**
     * Method to simulate virtual tether host feedback
     */
    private void simulateVirtualTetherHostFeedback() {

        if(virtualTetherHostFeedback.isChecked()) {
            stopAlarmVirtualTetherButton.setEnabled(true);
            stopAlarmVirtualTetherButton.setClickable(true);
        }
        //simulate host vibration
        if(virtualTetherHostVibrate.isChecked()) {

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                AudioAttributes attributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build();
                vibrator.vibrate(VIRTUAL_TETHER_AUDIO_ALARM_PATTERN, 0, attributes);
            } else {
                vibrator.vibrate(VIRTUAL_TETHER_AUDIO_ALARM_PATTERN, 0);
            }
        }
        //simulate host audio alarm
        if(virtualTetherHostAudioAlarm.isChecked()) {
            VirtualTetherAlarmService.start(this, false, scannerID, new VirtualTetherAlarmService.StartCallback() {
                @Override
                public void onStarted(boolean isForeground) {
                    Log.i(TAG, "Virtual tether audio alarm started");
                }

                @Override
                public void onStartBlocked() {
                    Log.w(TAG, "Virtual tether audio alarm blocked. Check app permissions.");
                }

                @Override
                public void onError(Exception e) {
                    Log.e(TAG, "Failed to start audio alarm", e);
                }
            });
        }
        //simulate host Pop-Up message
        if(virtualTetherHostPopUPMessage.isChecked()) {
            showVirtualTetherPopUpMessage();
        }
        //simulate host flash screen
        if(virtualTetherHostFlashingScreen.isChecked()) {
            enableFlashScreen();
        }
    }

    /**
     * Method to show pop-up message for the virtual tether event
     */
    private void showVirtualTetherPopUpMessage() {
        if (appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_POPUP_MESSAGE, false)) {
            //Setting message manually and performing action on button click
            alertDialogForVirtualTetherPopupMessage.setMessage(R.string.virtual_tether_host_pop_up_message_description)
                    .setCancelable(false)
                    .setPositiveButton(R.string.ok, (dialog, id) -> {
                        boolean hasVibrator = vibrator.hasVibrator();
                        if (appStateManager.getAppSettings().isVirtualTetherEventOccurred() ||virtualTetherSimulationOccurred) {
                            if (hasVibrator) {
                                vibrator.cancel();
                            }
                            stopVirtualTetherAudioAlarmFunction();
                            stopAlarmVirtualTetherButton.setEnabled(false);
                            appStateManager.getAppSettings().setVirtualTetherHostActivated(false);
                            virtualTetherAlarmStopped = true;

                            if (colorAnimation != null) {
                                linearLayoutVirtualThether.setBackgroundColor(getResources().getColor(R.color.clear_color));
                                colorAnimation.removeAllListeners();
                                colorAnimation.cancel();
                            }

                        }
                    });

            //Creating dialog box
            alertDialogVirtualTetherPopupMessage = alertDialogForVirtualTetherPopupMessage.create();
            alertDialogVirtualTetherPopupMessage.show();
        }
    }

    /**
     * Starts virtual tether alarm audio.
     */
    private void startVirtualTetherAudioAlarmFunction() {
        if (appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_AUDIO_ALARM, false)) {
            VirtualTetherAlarmService.start(this, true, scannerID, new VirtualTetherAlarmService.StartCallback() {
                @Override
                public void onStarted(boolean isForeground) {
                    Log.i(TAG, "Virtual tether audio alarm started");
                }

                @Override
                public void onStartBlocked() {
                    Log.w(TAG, "Virtual tether audio alarm blocked. Check app permissions.");
                }

                @Override
                public void onError(Exception e) {
                    Log.e(TAG, "Failed to start audio alarm", e);
                }
            });
        }
    }

    /**
     * Method to start background vibration
     */
    private void startVirtualTetherVibrateAlarm() {
        if (appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_VIBRATION_ALARM, false)) {
            boolean hasVibrator = vibrator.hasVibrator();
            if (hasVibrator) {
                AudioAttributes attributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build();
                vibrator.vibrate(VIRTUAL_TETHER_AUDIO_ALARM_PATTERN, 0, attributes);
            }

        }
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.virtual_tether_configuration, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.

        switch (item.getItemId()) {
            case R.id.virtual_tether_help: {
                if (!isFinishing()) {
                    Toast.makeText(getApplicationContext(), "Help Topics", Toast.LENGTH_LONG).show();
                }
                return true;
            }
            case android.R.id.home:
                onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onBackPressed() {

        if (appStateManager.getAppSettings().isVirtualTetherEventOccurred() && !virtualTetherAlarmStopped) {
            boolean hasVibrator = vibrator.hasVibrator();

            if (hasVibrator) {
                vibrator.cancel();
            }
            stopVirtualTetherAudioAlarmFunction();
            stopAlarmVirtualTetherButton.setEnabled(false);
            appStateManager.getAppSettings().setVirtualTetherHostActivated(false);
            virtualTetherAlarmStopped = true;

            if (colorAnimation != null) {
                linearLayoutVirtualThether.setBackgroundColor(getResources().getColor(R.color.clear_color));
                colorAnimation.removeAllListeners();
                colorAnimation.cancel();
            }


        } else if (appStateManager.getAppSettings().isVirtualTetherEventOccurred() && virtualTetherAlarmStopped) {
            Intent intent = new Intent(VirtualTetherSettingsActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();

        } else {
            super.onBackPressed();
        }
    }
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        viewModel.loadScannerInfo(intent);
        scannerID = viewModel.getScannerId();
    }

    @Override
    protected void onResume() {
        super.onResume();
        addDevConnectionsDelegate(this);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent;
        if (id == R.id.nav_pair_device) {
            appStateManager.setScannerDisconnectedIntention(true);
            disconnect(scannerID);
            appStateManager.getScannerState().getBarcodeDataList().clear();
            appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            finish();
            intent = new Intent(VirtualTetherSettingsActivity.this, HomeActivity.class);
            startActivity(intent);

        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_find_cabled_scanner) {
            AlertDialog.Builder dlg = new AlertDialog.Builder(this);
            dlg.setTitle("This will disconnect your current scanner");
            //dlg.setIcon(android.R.drawable.ic_dialog_alert);
            dlg.setPositiveButton("Continue", (dialog, arg) -> {

                disconnect(scannerID);
                appStateManager.getScannerState().getBarcodeDataList().clear();
                appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
                appStateManager.setScannerDisconnectedIntention(true);
                finish();
                Intent intent_virtual = new Intent(VirtualTetherSettingsActivity.this, FindCabledScannerActivity.class);
                startActivity(intent_virtual);
            });

            dlg.setNegativeButton("Cancel", (dialog, arg) -> {

            });
            dlg.show();
        } else if (id == R.id.nav_connection_help) {
            intent = new Intent(this, ConnectionHelpActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_settings) {
            intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_about) {
            intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
        }

        binding.drawerLayout.closeDrawer(GravityCompat.START);
        binding.drawerLayout.setSelected(true);
        return true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
    }


    @Override
    public boolean scannerHasAppeared(int scannerID) {
        return false;
    }

    @Override
    public boolean scannerHasDisappeared(int scannerID) {
        return false;
    }

    @Override
    public boolean scannerHasConnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        // Once the scanner is reconnected, stop the virtual tether alarm.
        VirtualTetherAlarmService.stop(getApplicationContext());
        this.finish();
        return false;
    }

    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        appStateManager.getScannerState().getBarcodeDataList().clear();
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);
        this.finish();
        return true;
    }

    /**
     * This method is responsible for enabling Virtual Tether audio, LED,haptics, illumination alarms at page load in order to prepare for a simulation event.
     *
     * @param attributeID      - Attribute ID of the scanner
     * @param attributeIDValue - value assigned for the particular Attribute ID
     */
    public void settingAttributesInScanner(int attributeID, int attributeIDValue) {
        String in_xml = viewModel.buildSetAttributeRequestXml(attributeID, attributeIDValue);
        cmdExecTask = runFireAndForgetCommand(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_STORE, in_xml);
    }

    /**
     * This method is responsible for enabling the Virtual Tether alarm in the scanner
     *

     */
    public void enableVirtualTetherAlarm() {
        String in_xml = viewModel.buildEnableAlarmRequestXml();
        cmdExecTask = runFireAndForgetCommand(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_STORE, in_xml);
    }

    /**
     * This method is responsible for disabling the Virtual Tether alarm in the scanner
     *
     *
     */
    public void disableVirtualTetherAlarm() {
        String in_xml = viewModel.buildDisableAlarmRequestXml();
        cmdExecTask = runFireAndForgetCommand(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_STORE, in_xml);
    }
    /**
     * This method is to get virtual tether attribute from the scanner
     */
    public boolean getVirtualTetherScannerStatus() {
        String inXml = viewModel.buildGetVirtualTetherStatusRequestXml();
        StringBuilder outXML = new StringBuilder();
        myAsyncTask = runAttributeGetCommand(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, inXml, outXML);
        try {
            myAsyncTask.get();
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        }
        return viewModel.parseVirtualTetherStatus(outXML);
    }

    /**
     * Load the virtual tether configurations from application
     */

    private void loadSavedSettings() {

        boolean virtualTetherScannerStatus = getVirtualTetherScannerStatus();

        if (virtualTetherScannerStatus && !appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_SCANNER_SETTINGS, false)) {
            enableHostFeedback();
            enableVirtualTetherSwitch.setChecked(true);

            SharedPreferences.Editor settingsEditor = appPrefs.edit();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_SCANNER_SETTINGS, true).apply();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_FEEDBACK, true).apply();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_VIBRATION_ALARM, true).apply();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_AUDIO_ALARM, true).apply();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_POPUP_MESSAGE, true).apply();
            settingsEditor.putBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_SCREEN_FLASH, true).apply();

        } else if (virtualTetherScannerStatus && appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_SCANNER_SETTINGS, false)) {
            enableVirtualTetherSwitch.setChecked(true);
            virtualTetherHostFeedback.setChecked(appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_FEEDBACK, false));
            virtualTetherHostVibrate.setChecked(appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_VIBRATION_ALARM, false));
            virtualTetherHostAudioAlarm.setChecked(appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_AUDIO_ALARM, false));
            virtualTetherHostPopUPMessage.setChecked(appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_POPUP_MESSAGE, false));
            virtualTetherHostFlashingScreen.setChecked(appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_HOST_SCREEN_FLASH, false));
        } else if (!virtualTetherScannerStatus && !appPrefs.getBoolean(Constants.PREF_VIRTUAL_TETHER_SCANNER_SETTINGS, false)) {
            disableHostFeedbackSwitch();
            disableHostFeedback();
            enableVirtualTetherSwitch.setChecked(false);
        }
    }

    /**
     * Stops virtual tether alarm audio.
     */
    private void stopVirtualTetherAudioAlarmFunction() {
        VirtualTetherAlarmService.stop(this);
    }

    private Future<?> runFireAndForgetCommand(final int scannerId,
                                              final DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode,
                                              final String inXml) {
        return backgroundExecutor.submit(() -> {
            StringBuilder sb = new StringBuilder();
            executeCommand(opcode, inXml, sb, scannerId);
        });
    }

    private Future<?> runAttributeGetCommand(final int scannerId,
                                             final DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode,
                                             final String inXml,
                                             final StringBuilder outXML) {
        final CustomProgressDialog progressDialog = new CustomProgressDialog(VirtualTetherSettingsActivity.this, "Execute Command...");
        progressDialog.show();
        return backgroundExecutor.submit(() -> {
            executeCommand(opcode, inXml, outXML, scannerId);
            mainThreadHandler.post(() -> {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            });
        });
    }

    @Override
    public boolean isInBackgroundMode(Context context) {
        return LifecycleCallbacksInSca.get().isBackground();
    }

    @Override
    protected void onDestroy() {
        if(alertDialogVirtualTetherPopupMessage!= null && alertDialogVirtualTetherPopupMessage.isShowing()){
            alertDialogVirtualTetherPopupMessage.dismiss();
        }
        backgroundExecutor.shutdown();
        super.onDestroy();
    }
}