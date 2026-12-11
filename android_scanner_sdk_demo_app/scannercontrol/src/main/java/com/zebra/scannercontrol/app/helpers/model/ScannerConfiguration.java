package com.zebra.scannercontrol.app.helpers.model;

import androidx.annotation.NonNull;

/**
 * Immutable value object encapsulating a scanner configuration name and its
 * associated configuration code.
 */
public class ScannerConfiguration {

    private final String configurationName;
    private final String configurationCode;

    /**
     * Creates a new {@code ScannerConfiguration}.
     *
     * @param configurationName human-readable name of the configuration
     * @param configurationCode the configuration code string sent to the scanner
     */
    public ScannerConfiguration(@NonNull String configurationName,
                                @NonNull String configurationCode) {
        this.configurationName = configurationName;
        this.configurationCode = configurationCode;
    }

    /**
     * Returns the human-readable configuration name.
     *
     * @return configuration name; never {@code null}
     */
    @NonNull
    public String getConfigurationName() {
        return configurationName;
    }

    /**
     * Returns the configuration code.
     *
     * @return configuration code; never {@code null}
     */
    @NonNull
    public String getConfigurationCode() {
        return configurationCode;
    }
}
