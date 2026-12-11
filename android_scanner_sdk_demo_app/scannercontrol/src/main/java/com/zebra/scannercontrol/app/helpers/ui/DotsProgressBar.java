package com.zebra.scannercontrol.app.helpers.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.zebra.scannercontrol.app.R;

/**
 * A custom View that displays an animated bouncing-dots progress indicator.
 * The active dot cycles left and right through the dot row to indicate ongoing progress.
 */
public class DotsProgressBar extends View {

    // -----------------------------------------------------------------------------------------
    // Constants
    // -----------------------------------------------------------------------------------------
    private static final int  DEFAULT_DOT_COUNT  = 3;
    private static final int  DOT_MARGIN         = 4;
    private static final long ANIMATION_DELAY_MS = 300L;

    // -----------------------------------------------------------------------------------------
    // Fields
    // -----------------------------------------------------------------------------------------
    private float mRadius;
    private int   mIndex    = 0;
    private int   mDotCount = DEFAULT_DOT_COUNT;
    private int   step      = 1;
    private int   widthSize;
    private int   heightSize;

    private final Paint   mPaintFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint   mPaint     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Handler mHandler   = new Handler(Looper.getMainLooper());

    private final Runnable mRunnable = new Runnable() {
        @Override
        public void run() {
            mIndex += step;
            if (mIndex < 0) {
                mIndex = 1;
                step = 1;
            } else if (mIndex > (mDotCount - 1)) {
                if ((mDotCount - 2) >= 0) {
                    mIndex = mDotCount - 2;
                    step = -1;
                } else {
                    mIndex = 0;
                    step = 1;
                }
            }
            invalidate();
            mHandler.postDelayed(this, ANIMATION_DELAY_MS);
        }
    };

    // -----------------------------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------------------------

    public DotsProgressBar(@NonNull Context context) {
        super(context);
        init(context);
    }

    public DotsProgressBar(@NonNull Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public DotsProgressBar(@NonNull Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(context);
    }

    // -----------------------------------------------------------------------------------------
    // Initialisation
    // -----------------------------------------------------------------------------------------

    private void init(@NonNull Context context) {
        mRadius = context.getResources().getDimension(R.dimen.circle_indicator_radius);
        // Active (filled) dot colour
        mPaintFill.setStyle(Paint.Style.FILL);
        mPaintFill.setColor(ContextCompat.getColor(context, R.color.blue));
        // Inactive dot colour
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setColor(ContextCompat.getColor(context, R.color.light_gray));
        start();
    }

    // -----------------------------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------------------------

    /**
     * Sets the total number of dots to display.
     *
     * @param count number of dots (must be >= 1)
     */
    public void setDotsCount(int count) {
        mDotCount = count;
    }

    /**
     * Starts (or restarts) the bouncing-dot animation.
     */
    public void start() {
        mIndex = -1;
        mHandler.removeCallbacks(mRunnable);
        mHandler.post(mRunnable);
    }

    /**
     * Stops the animation and removes any pending callbacks.
     */
    public void stop() {
        mHandler.removeCallbacks(mRunnable);
    }

    // -----------------------------------------------------------------------------------------
    // View overrides
    // -----------------------------------------------------------------------------------------

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        widthSize  = MeasureSpec.getSize(widthMeasureSpec);
        heightSize = (int) mRadius * 2 + getPaddingBottom() + getPaddingTop();
        setMeasuredDimension(widthSize, heightSize);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float dX = (widthSize - mDotCount * mRadius * 2 - (mDotCount - 1) * DOT_MARGIN) / 2.0f;
        final float dY = heightSize / 2f;
        for (int i = 0; i < mDotCount; i++) {
            canvas.drawCircle(dX, dY, mRadius, i == mIndex ? mPaintFill : mPaint);
            dX += (2 * mRadius + DOT_MARGIN);
        }

    }
}
