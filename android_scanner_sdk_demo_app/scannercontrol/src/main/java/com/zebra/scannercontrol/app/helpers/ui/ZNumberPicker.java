package com.zebra.scannercontrol.app.helpers.ui;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;

/**
 * A customised {@link NumberPicker} that overrides the text size and colour of its
 * internal {@link EditText} child views to match the application's design system.
 *
 * <p>All three {@code addView} overloads are intercepted so the styling is applied
 * consistently, regardless of how children are added by the framework.</p>
 */
public class ZNumberPicker extends NumberPicker {

    // -----------------------------------------------------------------------------------------
    // Constants
    // -----------------------------------------------------------------------------------------

    /** Text size (sp) applied to the picker's internal EditText. */
    private static final float TEXT_SIZE_SP = 16f;

    /**
     * Text colour applied to the picker's internal EditText.
     * Parsed once at class-load time to avoid repeated {@link Color#parseColor} calls.
     */
    private static final int TEXT_COLOR = Color.parseColor("#333D47");

    // -----------------------------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------------------------

    /**
     * Constructs a {@code ZNumberPicker} from XML.
     *
     * @param context the view's context
     * @param attrs   the XML attribute set
     */
    public ZNumberPicker(@NonNull Context context, @NonNull AttributeSet attrs) {
        super(context, attrs);
    }

    // -----------------------------------------------------------------------------------------
    // addView overrides
    // -----------------------------------------------------------------------------------------

    @Override
    public void addView(@NonNull View child) {
        super.addView(child);
        updateView(child);
    }

    @Override
    public void addView(@NonNull View child, int index, @NonNull ViewGroup.LayoutParams params) {
        super.addView(child, index, params);
        updateView(child);
    }

    @Override
    public void addView(@NonNull View child, @NonNull ViewGroup.LayoutParams params) {
        super.addView(child, params);
        updateView(child);
    }

    // -----------------------------------------------------------------------------------------
    // Private helper
    // -----------------------------------------------------------------------------------------

    /**
     * Applies the custom text size and colour to {@code view} if it is an {@link EditText}.
     *
     * @param view the child view to style
     */
    private void updateView(@NonNull View view) {
        if (view instanceof EditText) {
            final EditText editText = (EditText) view;
            editText.setTextSize(TEXT_SIZE_SP);
            editText.setTextColor(TEXT_COLOR);
        }
    }

}