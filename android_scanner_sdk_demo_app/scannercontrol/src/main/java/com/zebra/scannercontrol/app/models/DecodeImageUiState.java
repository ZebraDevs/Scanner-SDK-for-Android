package com.zebra.scannercontrol.app.models;

import android.graphics.Bitmap;

import androidx.annotation.Nullable;

public class DecodeImageUiState {
    @Nullable
    private final Bitmap decodeImageBitmap;
    private final String screenTitle;

    public DecodeImageUiState(@Nullable Bitmap decodeImageBitmap, String screenTitle) {
        this.decodeImageBitmap = decodeImageBitmap;
        this.screenTitle = screenTitle;
    }

    @Nullable
    public Bitmap getDecodeImageBitmap() {
        return decodeImageBitmap;
    }

    public String getScreenTitle() {
        return screenTitle;
    }
}

