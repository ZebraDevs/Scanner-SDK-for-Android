package com.zebra.scannercontrol.app.helpers.model;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Represents a scanned barcode, carrying the raw data, symbology type, and originating scanner ID.
 * Implements {@link Parcelable} to support passing between Android components.
 */
public class Barcode implements Parcelable {

    private byte[] barcodeData;
    private int barcodeType;
    private int fromScannerID;

    /**
     * @param barcodeData   raw bytes of the scanned barcode
     * @param barcodeType   symbology type identifier
     * @param fromScannerID ID of the scanner that produced this barcode
     */
    public Barcode(@NonNull byte[] barcodeData, int barcodeType, int fromScannerID) {
        this.barcodeData = barcodeData;
        this.barcodeType = barcodeType;
        this.fromScannerID = fromScannerID;
    }

    protected Barcode(@NonNull Parcel in) {
        final String data = in.readString();
        this.barcodeData = (data != null) ? data.getBytes() : new byte[0];
        this.barcodeType = in.readInt();
        this.fromScannerID = in.readInt();
    }

    // -------------------------------------------------------------------------
    // Getters & Setters
    // -------------------------------------------------------------------------

    @NonNull
    public byte[] getBarcodeData() {
        return barcodeData;
    }

    public void setBarcodeData(@NonNull byte[] barcodeData) {
        this.barcodeData = barcodeData;
    }

    public int getBarcodeType() {
        return barcodeType;
    }

    public void setBarcodeType(int barcodeType) {
        this.barcodeType = barcodeType;
    }

    public int getFromScannerID() {
        return fromScannerID;
    }

    public void setFromScannerID(int fromScannerID) {
        this.fromScannerID = fromScannerID;
    }

    // -------------------------------------------------------------------------
    // Parcelable
    // -------------------------------------------------------------------------

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel parcel, int flags) {
        parcel.writeString(new String(barcodeData));
        parcel.writeInt(barcodeType);
        parcel.writeInt(fromScannerID);
    }

    public static final Creator<Barcode> CREATOR = new Creator<Barcode>() {
        @Override
        public Barcode createFromParcel(@NonNull Parcel source) {
            return new Barcode(source);
        }

        @Override
        @Nullable
        public Barcode[] newArray(int size) {
            return new Barcode[size];
        }
    };
}
