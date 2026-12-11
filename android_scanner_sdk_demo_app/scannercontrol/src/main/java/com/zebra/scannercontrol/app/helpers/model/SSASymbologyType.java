package com.zebra.scannercontrol.app.helpers.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import static com.zebra.scannercontrol.RMDAttributes.*;

/**
 * Represents a single SSA (Scan Speed Analytics) symbology type along with its
 * associated RMD attribute IDs for decode count, decode times, slowest decode data
 * and scan-speed histogram.
 *
 * <p>Use {@link #getSSASymbologyList(List)} to build the list of supported symbologies
 * from a list of supported attribute-ID integers.</p>
 */
public class SSASymbologyType implements Serializable {

    // -----------------------------------------------------------------------------------------
    // Fields
    // -----------------------------------------------------------------------------------------

    private String  symbologyName;
    private String  attrIDDecodeCountHexValue;
    private Integer attrIDDecodeCount;
    private Integer attrIDMinDecodeTime;
    private Integer attrIDMaxDecodeTime;
    private Integer attrIDAvgDecodeTime;
    private Integer attrIDSlowestDecodeData;
    private Integer attrIDScanSpeedHistogram;

    // -----------------------------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------------------------

    /**
     * Creates a new {@code SSASymbologyType} with the given symbology name.
     *
     * @param symbologyName human-readable name of the symbology (e.g. "UPC", "QR")
     */
    public SSASymbologyType(@NonNull String symbologyName) {
        this.symbologyName = symbologyName;
    }

    // -----------------------------------------------------------------------------------------
    // Getters & Setters
    // -----------------------------------------------------------------------------------------

    public void    setSymbologyName(@NonNull String symbologyName)  { this.symbologyName = symbologyName; }
    @NonNull
    public String  getSymbologyName()                               { return symbologyName; }

    public void    setAttrIDDecodeCountHexValue(@NonNull String v)  { this.attrIDDecodeCountHexValue = v; }
    @Nullable
    public String  getAttrIDDecodeCountHexValue()                   { return attrIDDecodeCountHexValue; }

    public void    setAttrIDDecodeCount(@Nullable Integer v)        { this.attrIDDecodeCount = v; }
    @Nullable
    public Integer getAttrIDDecodeCount()                           { return attrIDDecodeCount; }

    public void    setAttrIDMinDecodeTime(@Nullable Integer v)      { this.attrIDMinDecodeTime = v; }
    @Nullable
    public Integer getAttrIDMinDecodeTime()                         { return attrIDMinDecodeTime; }

    public void    setAttrIDMaxDecodeTime(@Nullable Integer v)      { this.attrIDMaxDecodeTime = v; }
    @Nullable
    public Integer getAttrIDMaxDecodeTime()                         { return attrIDMaxDecodeTime; }

    public void    setAttrIDAvgDecodeTime(@Nullable Integer v)      { this.attrIDAvgDecodeTime = v; }
    @Nullable
    public Integer getAttrIDAvgDecodeTime()                         { return attrIDAvgDecodeTime; }

    public void    setAttrIDSlowestDecodeData(@Nullable Integer v)  { this.attrIDSlowestDecodeData = v; }
    @Nullable
    public Integer getAttrIDSlowestDecodeData()                     { return attrIDSlowestDecodeData; }

    public void    setAttrIDScanSpeedHistogram(@Nullable Integer v) { this.attrIDScanSpeedHistogram = v; }
    @Nullable
    public Integer getAttrIDScanSpeedHistogram()                    { return attrIDScanSpeedHistogram; }

    // -----------------------------------------------------------------------------------------
    // Static factory
    // -----------------------------------------------------------------------------------------

    /**
     * Builds the list of {@link SSASymbologyType} objects for each supported attribute ID.
     * Unknown / unsupported IDs are silently skipped.
     *
     * @param supportedIDList list of RMD attribute IDs returned by the scanner
     * @return populated list of symbology types; never {@code null}, may be empty
     */
    @NonNull
    public static List<SSASymbologyType> getSSASymbologyList(@NonNull List<Integer> supportedIDList) {
        final List<SSASymbologyType> resultSymList = new ArrayList<>();

        for (final int supportId : supportedIDList) {
            switch (supportId) {
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_UPC:
                    resultSymList.add(buildSymbologyType("UPC",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_UPC,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_UPC,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_UPC,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_UPC,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_UPC,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_UPC,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_UPC));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_EAN_JAN:
                    resultSymList.add(buildSymbologyType("EAN/JAN",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_EAN_JAN));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_2_OF_5:
                    resultSymList.add(buildSymbologyType("2 of 5",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_2_OF_5,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_2_OF_5,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_2_OF_5,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_2_OF_5,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_2_OF_5,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_2_OF_5,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_2_OF_5));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODEBAR:
                    resultSymList.add(buildSymbologyType("Codebar",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_CODEBAR,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODEBAR,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_CODEBAR,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_CODEBAR,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_CODEBAR,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_CODEBAR,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_CODEBAR));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_11:
                    resultSymList.add(buildSymbologyType("Code 11",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_CODE_11,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_11,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_CODE_11,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_CODE_11,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_CODE_11,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_CODE_11,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_11));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_128:
                    resultSymList.add(buildSymbologyType("Code 128",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_CODE_128,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_128,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_CODE_128,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_CODE_128,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_CODE_128,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_CODE_128,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_128));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_39:
                    resultSymList.add(buildSymbologyType("Code 39",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_CODE_39,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_39,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_CODE_39,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_CODE_39,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_CODE_39,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_CODE_39,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_39));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_93:
                    resultSymList.add(buildSymbologyType("Code 93",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_CODE_93,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_CODE_93,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_CODE_93,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_CODE_93,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_CODE_93,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_CODE_93,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_CODE_93));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_COMPOSITE:
                    resultSymList.add(buildSymbologyType("Composite",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_COMPOSITE,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_COMPOSITE,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_COMPOSITE,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_COMPOSITE,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_COMPOSITE,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_COMPOSITE,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_COMPOSITE));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_DATABAR:
                    resultSymList.add(buildSymbologyType("GS1 Databar",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_GS1_DATABAR,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_DATABAR,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_GS1_DATABAR,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_GS1_DATABAR,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_GS1_DATABAR,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_GS1_DATABAR,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_GS1_DATABAR));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_MSI:
                    resultSymList.add(buildSymbologyType("MSI",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_MSI,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_MSI,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_MSI,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_MSI,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_MSI,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_MSI,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_MSI));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_DATAMARIX:
                    resultSymList.add(buildSymbologyType("Datamatrix",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_DATAMARIX,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_DATAMARIX,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_DATAMARIX,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_DATAMARIX,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_DATAMARIX,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_DATAMARIX,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_DATAMARIX));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_PDF:
                    resultSymList.add(buildSymbologyType("PDF",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_PDF,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_PDF,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_PDF,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_PDF,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_PDF,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_PDF,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_PDF));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_POSTAL_CODES:
                    resultSymList.add(buildSymbologyType("Postal Codes",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_POSTAL_CODES,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_POSTAL_CODES,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_POSTAL_CODES,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_POSTAL_CODES,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_POSTAL_CODES,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_POSTAL_CODES,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_POSTAL_CODES));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_QR:
                    resultSymList.add(buildSymbologyType("QR",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_QR,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_QR,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_QR,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_QR,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_QR,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_QR,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_QR));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_AZTEC:
                    resultSymList.add(buildSymbologyType("Aztec",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_AZTEC,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_AZTEC,   // fix: was MIN_DECODE_TIME_AZTEC
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_AZTEC,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_AZTEC,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_AZTEC,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_AZTEC,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_AZTEC));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_OCR:
                    resultSymList.add(buildSymbologyType("OCR",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_OCR,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_OCR,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_OCR,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_OCR,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_OCR,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_OCR,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_OCR));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_MAXICODE:
                    resultSymList.add(buildSymbologyType("Maxicode",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_MAXICODE,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_MAXICODE,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_MAXICODE,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_MAXICODE,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_MAXICODE,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_MAXICODE,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_MAXICODE));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_DATAMATRIX:
                    resultSymList.add(buildSymbologyType("GS1-Datamatrix",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_GS1_DATAMATRIX,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_DATAMATRIX,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_GS1_DATAMATRIX,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_GS1_DATAMATRIX,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_GS1_DATAMATRIX,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_GS1_DATAMATRIX,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_GS1_DATAMATRIX));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_QR_CODE:
                    resultSymList.add(buildSymbologyType("GS1-QR Code",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_GS1_QR_CODE,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_GS1_QR_CODE,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_GS1_QR_CODE,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_GS1_QR_CODE,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_GS1_QR_CODE,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_GS1_QR_CODE,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_GS1_QR_CODE));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_COUPON:
                    resultSymList.add(buildSymbologyType("Coupon",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_COUPON,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_COUPON,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_COUPON,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_COUPON,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_COUPON,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_COUPON,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_COUPON));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_UPC:
                    resultSymList.add(buildSymbologyType("Digimarc UPC",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_DIGIMARC_UPC,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_UPC,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_DIGIMARC_UPC,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_DIGIMARC_UPC,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_DIGIMARC_UPC,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_DIGIMARC_UPC,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_DIGIMARC_UPC));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_EAN_JAN:
                    resultSymList.add(buildSymbologyType("Digimarc EAN/JAN",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_DIGIMARC_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_DIGIMARC_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_DIGIMARC_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_DIGIMARC_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_DIGIMARC_EAN_JAN,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_DIGIMARC_EAN_JAN));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_OTHER:
                    resultSymList.add(buildSymbologyType("Digimarc Other",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_DIGIMARC_OTHER,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_DIGIMARC_OTHER,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_DIGIMARC_OTHER,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_DIGIMARC_OTHER,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_DIGIMARC_OTHER,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_DIGIMARC_OTHER,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_DIGIMARC_OTHER));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER_1D:
                    resultSymList.add(buildSymbologyType("Other 1D",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_OTHER_1D,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER_1D,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_OTHER_1D,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_OTHER_1D,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_OTHER_1D,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_OTHER_1D,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_OTHER_1D));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER_2D:
                    resultSymList.add(buildSymbologyType("Other 2D",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_OTHER_2D,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER_2D,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_OTHER_2D,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_OTHER_2D,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_OTHER_2D,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_OTHER_2D,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_OTHER_2D));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER:
                    resultSymList.add(buildSymbologyType("Other",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_OTHER,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_OTHER,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_OTHER,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_OTHER,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_OTHER,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_OTHER,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_OTHER));
                    break;
                case RMD_ATTR_VALUE_SSA_DECODE_COUNT_UNUSED_ID:
                    resultSymList.add(buildSymbologyType("UNUSED STATISTIC ID",
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_HEX_UNUSED_ID,
                            RMD_ATTR_VALUE_SSA_DECODE_COUNT_UNUSED_ID,
                            RMD_ATTR_VALUE_SSA_MIN_DECODE_TIME_UNUSED_ID,
                            RMD_ATTR_VALUE_SSA_MAX_DECODE_TIME_UNUSED_ID,
                            RMD_ATTR_VALUE_SSA_AVG_DECODE_TIME_UNUSED_ID,
                            RMD_ATTR_VALUE_SSA_SLOW_DECODE_DATA_UNUSED_ID,
                            RMD_ATTR_VALUE_SSA_HISTOGRAM_UNUSED_ID));
                    break;
                default:
                    // Unknown / unsupported ID — skip silently
                    break;
            }
        }
        return resultSymList;
    }

    // -----------------------------------------------------------------------------------------
    // Override
    // -----------------------------------------------------------------------------------------

    /**
     * Returns the symbology name, which is also used by {@link HintAdapter} to display
     * items in a spinner / dropdown.
     */
    @Override
    @NonNull
    public String toString() {
        return symbologyName != null ? symbologyName : "";
    }

    // -----------------------------------------------------------------------------------------
    // Private helper
    // -----------------------------------------------------------------------------------------

    /**
     * Creates a fully populated {@link SSASymbologyType} from the seven RMD attribute IDs
     * that every symbology entry requires.
     *
     * @param name              human-readable symbology name
     * @param hexValue          decode-count hex value (little-endian string)
     * @param decodeCount       RMD attribute ID for decode count
     * @param minDecodeTime     RMD attribute ID for minimum decode time
     * @param maxDecodeTime     RMD attribute ID for maximum (slowest) decode time
     * @param avgDecodeTime     RMD attribute ID for average decode time
     * @param slowestDecodeData RMD attribute ID for slowest decode data
     * @param scanSpeedHistogram RMD attribute ID for scan-speed histogram
     * @return fully initialised {@link SSASymbologyType}
     */
    @NonNull
    private static SSASymbologyType buildSymbologyType(
            @NonNull String name,
            @NonNull String hexValue,
            int decodeCount,
            int minDecodeTime,
            int maxDecodeTime,
            int avgDecodeTime,
            int slowestDecodeData,
            int scanSpeedHistogram) {
        final SSASymbologyType t = new SSASymbologyType(name);
        t.attrIDDecodeCountHexValue = hexValue;
        t.attrIDDecodeCount         = decodeCount;
        t.attrIDMinDecodeTime       = minDecodeTime;
        t.attrIDMaxDecodeTime       = maxDecodeTime;
        t.attrIDAvgDecodeTime       = avgDecodeTime;
        t.attrIDSlowestDecodeData   = slowestDecodeData;
        t.attrIDScanSpeedHistogram  = scanSpeedHistogram;
        return t;
    }
}
