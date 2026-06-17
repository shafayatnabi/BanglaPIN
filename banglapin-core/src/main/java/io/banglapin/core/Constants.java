package io.banglapin.core;

/**
 * Geographic and encoding constants for BanglaPIN.
 */
public final class Constants {

    private Constants() {}

    /** Southern boundary (latitude) of the encoding region. */
    public static final double MIN_LAT = 20.50;
    /** Northern boundary (latitude) of the encoding region. */
    public static final double MAX_LAT = 26.75;
    /** Western boundary (longitude) of the encoding region. */
    public static final double MIN_LNG = 87.75;
    /** Eastern boundary (longitude) of the encoding region. */
    public static final double MAX_LNG = 92.75;

    /** Latitude range in degrees. */
    public static final double LAT_RANGE = MAX_LAT - MIN_LAT; // 6.25
    /** Longitude range in degrees. */
    public static final double LNG_RANGE = MAX_LNG - MIN_LNG; // 5.00

    /** Number of bits used to encode latitude. */
    public static final int LAT_BITS = 18;
    /** Number of bits used to encode longitude. */
    public static final int LNG_BITS = 17;
    /** Total bits in the Morton code. */
    public static final int TOTAL_BITS = LAT_BITS + LNG_BITS; // 35

    /** Number of latitude grid divisions (2^18 = 262144). */
    public static final int LAT_DIVISIONS = 1 << LAT_BITS;
    /** Number of longitude grid divisions (2^17 = 131072). */
    public static final int LNG_DIVISIONS = 1 << LNG_BITS;

    /** Number of base-32 characters in the encoded portion (35 / 5 = 7). */
    public static final int CODE_LENGTH = 7;

    /** Country prefix for formatted codes. */
    public static final String PREFIX = "BD";

    /** Approximate meters per degree of latitude. */
    public static final double METERS_PER_DEG_LAT = 111_320.0;

    /** Approximate meters per degree of longitude at mid-Bangladesh (~23.5°N). */
    public static final double METERS_PER_DEG_LNG_AT_MID = 111_320.0 * Math.cos(Math.toRadians(23.625));
}
