package com.zebra.scannercontrol.app.helpers.hardware;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.util.Log;

import androidx.annotation.NonNull;

import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Wrapper around {@link Vibrator} that tracks vibration state and handles API-level
 * differences for pattern and single-shot vibrations.
 *
 * <p>Call {@link #release()} when the owning component is destroyed to shut down
 * the internal scheduler and prevent thread leaks.</p>
 *
 * <p>Deprecation warnings at class level are suppressed intentionally: the deprecated
 * {@link Vibrator} APIs are only called inside {@code else} branches for devices running
 * below the API level at which the replacement was introduced.</p>
 */
@SuppressWarnings("deprecation")
public final class ManagedVibrator {

    // -----------------------------------------------------------------------------------------
    // Constants
    // -----------------------------------------------------------------------------------------

    private static final String TAG = ManagedVibrator.class.getSimpleName();

    // -----------------------------------------------------------------------------------------
    // Fields
    // -----------------------------------------------------------------------------------------

    private final Vibrator                    mVibrator;
    private final ScheduledThreadPoolExecutor mExecutor;

    /**
     * Tracks whether a vibration is currently in progress.
     * Declared {@code volatile} because it is written from a background scheduler thread
     * and may be read from any thread.
     */
    private volatile boolean mIsVibrating = false;

    private final Runnable mVibrationEndRunnable = () -> setVibrating(false);

    // -----------------------------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------------------------

    /**
     * Creates a {@code ManagedVibrator} using the application context to avoid memory leaks.
     *
     * @param context any context; the application context is extracted internally
     */
    public ManagedVibrator(@NonNull Context context) {
        // Use application context to avoid holding a reference to an Activity.
        final Context appContext = context.getApplicationContext();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            final VibratorManager vm =
                    (VibratorManager) appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            mVibrator = (vm != null) ? vm.getDefaultVibrator() : null;
        } else {
            mVibrator = (Vibrator) appContext.getSystemService(Context.VIBRATOR_SERVICE);
        }
        mExecutor = new ScheduledThreadPoolExecutor(1);
    }

    // -----------------------------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------------------------

    /**
     * Returns {@code true} if the device has a vibrator.
     */
    public boolean hasVibrator() {
        return mVibrator != null && mVibrator.hasVibrator();
    }

    /**
     * Vibrates for the given duration and automatically resets the vibrating state when done.
     *
     * @param milliseconds vibration duration in milliseconds
     */
    public void vibrate(long milliseconds) {
        if (mVibrator == null) {
            Log.w(TAG, "Vibrator service is unavailable");
            setVibrating(false);
            return;
        }
        setVibrating(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mVibrator.vibrate(
                    VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            mVibrator.vibrate(milliseconds);
        }
        notifyOnVibrationEnd(milliseconds);
    }

    /**
     * Vibrates with a repeating pattern.
     *
     * @param pattern timings in milliseconds (off/on alternating)
     * @param repeat  index into {@code pattern} at which to loop, or {@code -1} for no repeat
     */
    public void vibrate(long[] pattern, int repeat) {
        if (mVibrator == null) {
            Log.w(TAG, "Vibrator service is unavailable");
            setVibrating(false);
            return;
        }
        setVibrating(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mVibrator.vibrate(VibrationEffect.createWaveform(pattern, repeat));
        } else {
            mVibrator.vibrate(pattern, repeat);
        }
    }

    /**
     * Vibrates with a repeating pattern and the supplied {@link AudioAttributes} (API 26+).
     * Falls back to a plain pattern vibration on older devices.
     *
     * @param pattern    timings in milliseconds (off/on alternating)
     * @param repeat     index into {@code pattern} at which to loop, or {@code -1} for no repeat
     * @param attributes audio attributes to apply on API 26+
     */
    public void vibrate(long[] pattern, int repeat, @NonNull AudioAttributes attributes) {
        if (mVibrator == null) {
            Log.w(TAG, "Vibrator service is unavailable");
            setVibrating(false);
            return;
        }
        setVibrating(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mVibrator.vibrate(VibrationEffect.createWaveform(pattern, repeat), attributes);
        } else {
            mVibrator.vibrate(pattern, repeat);
        }
    }

    /**
     * Cancels any ongoing vibration and resets the vibrating state.
     */
    public void cancel() {
        if (mVibrator != null) {
            mVibrator.cancel();
        } else {
            Log.w(TAG, "Vibrator service is unavailable");
        }
        setVibrating(false);
    }

    /**
     * Returns {@code true} if a vibration is currently in progress.
     */
    public boolean isVibrating() {
        return mIsVibrating;
    }

    /**
     * Shuts down the internal scheduler. Must be called when the owning component
     * (Activity / Fragment / Service) is destroyed to prevent thread leaks.
     */
    public void release() {
        mExecutor.shutdownNow();
        setVibrating(false);
    }

    // -----------------------------------------------------------------------------------------
    // Private helpers
    // -----------------------------------------------------------------------------------------

    private void setVibrating(boolean isVibrating) {
        mIsVibrating = isVibrating;
    }

    private void notifyOnVibrationEnd(long milliseconds) {
        try {
            mExecutor.schedule(mVibrationEndRunnable, milliseconds, TimeUnit.MILLISECONDS);
        } catch (RejectedExecutionException e) {
            Log.e(TAG, "Failed to schedule vibration-end callback: " + e.getMessage(), e);
        }
    }

}