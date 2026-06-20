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

    /** Approximate meters per degree of latitude. */
    public static final double METERS_PER_DEG_LAT = 111_320.0;

    /** Approximate meters per degree of longitude at mid-Bangladesh (~23.625°N). */
    public static final double METERS_PER_DEG_LNG_AT_MID = 111_320.0 * Math.cos(Math.toRadians(23.625));

    /** Target cell size in meters. */
    public static final double CELL_SIZE_METERS = 4.0;

    /** Number of latitude grid divisions for ~4m cells. */
    public static final int LAT_DIVISIONS = (int) Math.ceil(LAT_RANGE * METERS_PER_DEG_LAT / CELL_SIZE_METERS);

    /** Number of longitude grid divisions for ~4m cells at mid-latitude. */
    public static final int LNG_DIVISIONS = (int) Math.ceil(LNG_RANGE * METERS_PER_DEG_LNG_AT_MID / CELL_SIZE_METERS);

    /** Maximum linear index (LAT_DIVISIONS * LNG_DIVISIONS - 1). */
    public static final long MAX_INDEX = (long) LAT_DIVISIONS * LNG_DIVISIONS - 1;

    /** Number of base-32 characters in the encoded portion. */
    public static final int CODE_LENGTH = 7;

    /** Country prefix for formatted codes. */
    public static final String PREFIX = "BD";
}
