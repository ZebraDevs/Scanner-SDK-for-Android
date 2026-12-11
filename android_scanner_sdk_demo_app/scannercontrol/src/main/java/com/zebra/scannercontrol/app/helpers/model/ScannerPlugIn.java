package com.zebra.scannercontrol.app.helpers.model;

import java.io.File;
import java.util.List;

/**
 * Simple model describing a scanner plug-in file and its supported metadata.
 */
public class ScannerPlugIn {
    private List<String> supportedModels;
    private String revision;
    private File path;

    /**
     * Creates a plug-in model with its file, supported models, and revision.
     */
    public ScannerPlugIn(File path, List<String> supportedModels, String revision) {
        this.supportedModels = supportedModels;
        this.revision = revision;
        this.path = path;
    }

    /**
     * Returns the list of scanner models supported by this plug-in.
     */
    public List<String> getSupportedModels() {
        return supportedModels;
    }

    /**
     * Updates the list of scanner models supported by this plug-in.
     */
    public void setSupportedModels(List<String> supportedModels) {
        this.supportedModels = supportedModels;
    }

    /**
     * Returns the plug-in revision string.
     */
    public String getRevision() {
        return revision;
    }

    /**
     * Updates the plug-in revision string.
     */
    public void setRevision(String revision) {
        this.revision = revision;
    }

    /**
     * Returns the file path for this plug-in.
     */
    public File getPath() {
        return path;
    }

    /**
     * Updates the file path for this plug-in.
     */
    public void setPath(File path) {
        this.path = path;
    }
}
