package com.zebra.scannercontrol.app.helpers.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

/**
 * Encapsulates information about a single barcode symbology, including its
 * RMD attribute ID and whether it is currently enabled and supported on the connected scanner.
 */
public class Symbology {

    // -----------------------------------------------------------------------------------------
    // Fields
    // -----------------------------------------------------------------------------------------

    private String  symbologyName;
    private int     rmdAttributeID;
    private boolean isEnabled;
    private boolean isSupported;

    // -----------------------------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------------------------

    /**
     * Creates a new {@code Symbology} with the given name and RMD attribute ID.
     *
     * @param symbologyName  human-readable symbology name (e.g. "Code 128")
     * @param rmdAttributeID RMD attribute ID used to enable/query this symbology
     */
    public Symbology(@NonNull String symbologyName, int rmdAttributeID) {
        this.symbologyName  = symbologyName;
        this.rmdAttributeID = rmdAttributeID;
    }

    // -----------------------------------------------------------------------------------------
    // Getters & Setters
    // -----------------------------------------------------------------------------------------

    @NonNull
    public String getSymbologyName()                          { return symbologyName; }
    public void   setSymbologyName(@NonNull String name)      { this.symbologyName = name; }

    public int    getRmdAttributeID()                         { return rmdAttributeID; }
    public void   setRmdAttributeID(int rmdAttributeID)       { this.rmdAttributeID = rmdAttributeID; }

    public boolean isEnabled()                                { return isEnabled; }
    public void    setEnabled(boolean isEnabled)              { this.isEnabled = isEnabled; }

    public boolean isSupported()                              { return isSupported; }
    public void    setSupported(boolean isSupported)          { this.isSupported = isSupported; }

    // -----------------------------------------------------------------------------------------
    // Object overrides
    // -----------------------------------------------------------------------------------------

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Symbology other = (Symbology) obj;
        return Objects.equals(this.symbologyName, other.symbologyName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(symbologyName);
    }

    @Override
    @NonNull
    public String toString() {
        return (symbologyName != null ? symbologyName : "") + "\n" + rmdAttributeID;
    }
}
