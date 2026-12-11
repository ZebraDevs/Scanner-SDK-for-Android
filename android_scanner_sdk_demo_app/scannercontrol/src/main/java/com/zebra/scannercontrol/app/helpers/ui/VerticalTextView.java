package com.zebra.scannercontrol.app.helpers.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.text.Layout;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.Gravity;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;

/**
 * A custom {@link AppCompatTextView} that renders its text rotated 90 degrees,
 * producing a vertical (top-to-bottom or bottom-to-top) text view.
 *
 * <p>The rotation direction is determined by the view's gravity at construction time:
 * if the gravity is {@link Gravity#BOTTOM}, text flows bottom-to-top;
 * otherwise it flows top-to-bottom (default).</p>
 *
 * <p>Usage in XML:</p>
 * <pre>
 *   &lt;com.zebra.scannercontrol.app.helpers.ui.VerticalTextView
 *       android:layout_width="wrap_content"
 *       android:layout_height="wrap_content"
 *       android:gravity="bottom"
 *       android:text="Vertical Label" /&gt;
 * </pre>
 */
public class VerticalTextView extends AppCompatTextView {

    // -----------------------------------------------------------------------------------------
    // Fields
    // -----------------------------------------------------------------------------------------

    /** {@code true} if text flows top-to-bottom; {@code false} for bottom-to-top. */
    private final boolean topDown;

    // -----------------------------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------------------------

    /**
     * Constructs the view from XML, determining the text direction from the gravity attribute.
     *
     * @param context the view's context
     * @param attrs   the XML attribute set
     */
    public VerticalTextView(@NonNull Context context, @NonNull AttributeSet attrs) {
        super(context, attrs);
        final int gravity = getGravity();
        if (Gravity.isVertical(gravity)
                && (gravity & Gravity.VERTICAL_GRAVITY_MASK) == Gravity.BOTTOM) {
            setGravity((gravity & Gravity.HORIZONTAL_GRAVITY_MASK) | Gravity.TOP);
            topDown = false;
        } else {
            topDown = true;
        }
    }

    // -----------------------------------------------------------------------------------------
    // View overrides
    // -----------------------------------------------------------------------------------------

    /**
     * Swaps the measured width and height so the view occupies the correct space
     * after rotation.
     */
    @SuppressWarnings("SuspiciousNameCombination")
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(heightMeasureSpec, widthMeasureSpec);
        setMeasuredDimension(getMeasuredHeight(), getMeasuredWidth());
    }

    /**
     * Rotates the canvas by ±90° and draws the text layout onto it.
     *
     * @param canvas the canvas on which the view is drawn
     */
    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        final TextPaint textPaint = getPaint();
        textPaint.setColor(getCurrentTextColor());
        textPaint.drawableState = getDrawableState();

        canvas.save();
        if (topDown) {
            canvas.translate(getWidth(), 0);
            canvas.rotate(90);
        } else {
            canvas.translate(0, getHeight());
            canvas.rotate(-90);
        }
        canvas.translate(getCompoundPaddingLeft(), getExtendedPaddingTop());

        final Layout layout = getLayout();
        if (layout != null) {
            layout.draw(canvas);
        }
        canvas.restore();
    }
}
