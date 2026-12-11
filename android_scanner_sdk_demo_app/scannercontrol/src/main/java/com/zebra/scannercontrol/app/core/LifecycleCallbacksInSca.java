package com.zebra.scannercontrol.app.core;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Singleton that tracks whether the application is currently in the foreground or background
 * by listening to {@link Application.ActivityLifecycleCallbacks}.
 *
 * <p>Call {@link #init(Application)} once from {@code Application.onCreate()} before
 * using {@link #get()}, {@link #isForeground()}, or {@link #isBackground()}.</p>
 */
public class LifecycleCallbacksInSca implements Application.ActivityLifecycleCallbacks {

    // -----------------------------------------------------------------------------------------
    // Singleton
    // -----------------------------------------------------------------------------------------

    @Nullable
    private static volatile LifecycleCallbacksInSca instance;

    /**
     * Initialises the singleton and registers activity lifecycle callbacks.
     * Safe to call multiple times — registration happens only once.
     *
     * @param app the application instance used to register callbacks
     */
    public static synchronized void init(@NonNull Application app) {
        if (instance == null) {
            instance = new LifecycleCallbacksInSca();
            app.registerActivityLifecycleCallbacks(instance);
        }
    }

    /**
     * Returns the singleton instance, or {@code null} if {@link #init(Application)}
     * has not been called yet.
     *
     * @return the singleton, or {@code null}
     */
    @Nullable
    public static LifecycleCallbacksInSca get() {
        return instance;
    }

    // -----------------------------------------------------------------------------------------
    // Fields
    // -----------------------------------------------------------------------------------------

    /**
     * {@code true} while at least one activity is resumed (app is in the foreground).
     * Declared {@code volatile} so reads from background threads are always consistent.
     */
    private volatile boolean foreground;

    // -----------------------------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------------------------

    private LifecycleCallbacksInSca() {}

    // -----------------------------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------------------------

    /**
     * Returns {@code true} if the app is currently in the foreground.
     *
     * @return {@code true} if foregrounded
     */
    public boolean isForeground() {
        return foreground;
    }

    /**
     * Returns {@code true} if the app is currently in the background.
     *
     * @return {@code true} if backgrounded
     */
    public boolean isBackground() {
        return !foreground;
    }

    // -----------------------------------------------------------------------------------------
    // ActivityLifecycleCallbacks
    // -----------------------------------------------------------------------------------------

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
        // no-op
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
        // no-op
    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
        foreground = true;
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
        foreground = false;
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
        // no-op
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
        // no-op
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
        // no-op
    }
}
