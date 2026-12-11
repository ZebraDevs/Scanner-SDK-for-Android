package com.zebra.scannercontrol.app.models;

import androidx.annotation.Nullable;

/**
 * Wraps data that should be handled only once by the UI layer.
 */
public class UiEvent<T> {
    @Nullable
    private final T content;
    private boolean handled;

    public UiEvent(@Nullable T content) {
        this.content = content;
    }

    @Nullable
    public synchronized T getContentIfNotHandled() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }

    @Nullable
    public T peekContent() {
        return content;
    }
}

