package com.zebra.scannercontrol.app.helpers.ui;

import android.app.ProgressDialog;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Custom spinner progress dialog shown while sending commands to the scanner.
 * Falls back to a default message when none is provided.
 */
@SuppressWarnings("deprecation")
public class CustomProgressDialog extends ProgressDialog {

    private static final String DEFAULT_MESSAGE = "Saving Settings....";

    /**
     * @param context application or activity context
     * @param message message to display, or {@code null} to use the default message
     */
    public CustomProgressDialog(@NonNull Context context, @Nullable String message) {
        super(context, ProgressDialog.STYLE_SPINNER);
        setTitle(null);
        setMessage(message != null ? message : DEFAULT_MESSAGE);
        setCancelable(true);
    }
}
