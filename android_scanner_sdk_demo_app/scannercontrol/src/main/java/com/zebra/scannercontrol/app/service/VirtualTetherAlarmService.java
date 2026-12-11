package com.zebra.scannercontrol.app.service;

import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;
import static com.zebra.scannercontrol.app.helpers.Constants.VIRTUAL_TETHER_HOST_NOTIFICATION_CHANNEL_ID;

import android.Manifest;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.zebra.scannercontrol.app.viewmodels.BackgroundSoundWorkerViewModel;

public class VirtualTetherAlarmService extends Service {

    private static final String TAG = VirtualTetherAlarmService.class.getSimpleName();
    private static final String ACTION_START = "com.zebra.scannercontrol.app.action.VIRTUAL_TETHER_ALARM_START";
    private static final String EXTRA_RUN_AS_FOREGROUND =
            "com.zebra.scannercontrol.app.extra.VIRTUAL_TETHER_RUN_AS_FOREGROUND";
    private static final String EXTRA_SCANNER_ID =
            "com.zebra.scannercontrol.app.extra.VIRTUAL_TETHER_SCANNER_ID";

    private final BackgroundSoundWorkerViewModel viewModel = new BackgroundSoundWorkerViewModel();
    private boolean isAlarmRunning;
    private boolean isForegroundService;

    public static void start(@Nullable Context context, boolean runAsForeground) {
        start(context, runAsForeground, INVALID_SCANNER_ID, null);
    }

    public static void start(@Nullable Context context, boolean runAsForeground, int scannerId) {
        start(context, runAsForeground, scannerId, null);
    }

    public static void start(@Nullable Context context, boolean runAsForeground, int scannerId,
                             @Nullable StartCallback callback) {
        if (context == null) {
            return;
        }

        final boolean isFGSSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O;
        
        if (runAsForeground && isFGSSupported) {
            if (!hasConnectedDevicePermission(context)) {
                Log.w(TAG, "Cannot start foreground service; required connected device permissions not granted");
                invokeCallback(callback, null);
                return;
            }
            
            attemptForegroundStart(context, scannerId, callback);
            return;
        }

        if (runAsForeground) {
            Log.w(TAG, "Foreground service not supported on this Android version; skipping start");
            invokeCallback(callback, null);
            return;
        }

        attemptBackgroundStart(context, scannerId, callback);
    }

    private static void attemptForegroundStart(@NonNull Context context, int scannerId,
                                               @Nullable StartCallback callback) {
        final Intent fgIntent = buildStartIntent(context, true, scannerId);
        try {
            ContextCompat.startForegroundService(context, fgIntent);
            invokeCallback(callback, true, null);
        } catch (RuntimeException e) {
            if (isForegroundStartBlocked(e)) {
                Log.w(TAG, "Foreground service start blocked; app is in background or platform restrictions apply");
                invokeCallback(callback, null);
            } else {
                Log.e(TAG, "Error starting foreground service", e);
                invokeCallback(callback, null, e);
            }
        }
    }

    private static void attemptBackgroundStart(@NonNull Context context, int scannerId,
                                               @Nullable StartCallback callback) {
        final Intent intent = buildStartIntent(context, false, scannerId);
        try {
            context.startService(intent);
            invokeCallback(callback, false, null);
        } catch (RuntimeException e) {
            Log.e(TAG, "Error starting background service", e);
            invokeCallback(callback, null, e);
        }
    }

    private static void invokeCallback(@Nullable StartCallback callback, @Nullable Boolean isForeground) {
        invokeCallback(callback, isForeground, null);
    }

    private static void invokeCallback(@Nullable StartCallback callback, @Nullable Boolean isForeground,
                                       @Nullable Exception error) {
        if (callback == null) {
            return;
        }
        if (error != null) {
            callback.onError(error);
        } else if (isForeground != null) {
            callback.onStarted(isForeground);
        } else {
            callback.onStartBlocked();
        }
    }

    public interface StartCallback {
        void onStarted(boolean isForeground);
        void onStartBlocked();
        void onError(Exception e);
    }

    private static Intent buildStartIntent(@NonNull Context context,
                                           boolean runAsForeground,
                                           int scannerId) {
        final Intent intent = new Intent(context, VirtualTetherAlarmService.class);
        intent.setAction(ACTION_START);
        intent.putExtra(EXTRA_RUN_AS_FOREGROUND, runAsForeground);
        intent.putExtra(EXTRA_SCANNER_ID, scannerId);
        return intent;
    }

    private static boolean isForegroundStartBlocked(@NonNull RuntimeException exception) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && "android.app.ForegroundServiceStartNotAllowedException"
                .equals(exception.getClass().getName());
    }

    private static boolean hasConnectedDevicePermission(@NonNull Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return true;
        }
        return hasAnyPermission(context,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE);
    }

    private static boolean hasAnyPermission(@NonNull Context context, @NonNull String... permissions) {
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(context, permission)
                    == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return true;
            }
        }
        return false;
    }

    public static void stop(@Nullable Context context) {
        if (context == null) {
            return;
        }
        context.stopService(new Intent(context, VirtualTetherAlarmService.class));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || !ACTION_START.equals(intent.getAction())) {
            return START_NOT_STICKY;
        }

        final boolean runAsForeground = intent.getBooleanExtra(EXTRA_RUN_AS_FOREGROUND, false);
        final int scannerId = intent.getIntExtra(EXTRA_SCANNER_ID, INVALID_SCANNER_ID);

        if (runAsForeground && !isForegroundService) {
            if (!hasConnectedDevicePermission(this)) {
                Log.e(TAG, "Cannot start foreground service; required connected device permissions not granted");
                stopSelf(startId);
                return START_NOT_STICKY;
            }

            viewModel.createNotificationChannel(this);
            boolean fgsStarted = false;
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    startForeground(
                            VIRTUAL_TETHER_HOST_NOTIFICATION_CHANNEL_ID,
                            viewModel.buildNotification(this, scannerId),
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
                    );
                    fgsStarted = true;
                    isForegroundService = true;
                } catch (RuntimeException e) {
                    Log.e(TAG, "Failed to start foreground service; stopping", e);
                }
            } else {
                try {
                    startForeground(
                            VIRTUAL_TETHER_HOST_NOTIFICATION_CHANNEL_ID,
                            viewModel.buildNotification(this, scannerId)
                    );
                    fgsStarted = true;
                    isForegroundService = true;
                } catch (RuntimeException e) {
                    Log.e(TAG, "Failed to start foreground service; stopping", e);
                }
            }

            if (!fgsStarted) {
                stopSelf(startId);
                return START_NOT_STICKY;
            }
        }

        if (!isAlarmRunning) {
            viewModel.start(getApplicationContext());
            isAlarmRunning = true;
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        viewModel.stopMusic(getApplicationContext());
        viewModel.releaseAudioFocus(getApplicationContext());
        if (isForegroundService) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                stopForeground(Service.STOP_FOREGROUND_REMOVE);
            } else {
                stopForeground(true);
            }
            isForegroundService = false;
        }
        isAlarmRunning = false;
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
