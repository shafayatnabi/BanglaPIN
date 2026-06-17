package io.banglapin.core;

import java.util.ArrayList;
import java.util.List;

/**
 * BanglaPIN — Open-source address code system for Bangladesh.
 *
 * <p>Encodes any location within Bangladesh (and a small buffer zone) into a
 * short, memorable code like {@code BD-4HN-QR7T}. Each code represents a
 * ~2.65m × ~3.85m grid cell (well within 5m × 5m precision).
 *
 * <p>Usage:
 * <pre>{@code
 * // Encode coordinates to a BanglaPIN code
 * String code = BanglaPIN.encode(23.8103, 90.4125);
 *
 * // Decode a code back to coordinates
 * LatLng center = BanglaPIN.decode("BD-4HN-QR7T");
 *
 * // Get the grid cell bounding box
 * BoundingBox bounds = BanglaPIN.decodeBounds("BD-4HN-QR7T");
 * }</pre>
 */
public final class BanglaPIN {

    private BanglaPIN() {}

    /**
     * Encode a latitude/longitude pair into a BanglaPIN code.
     *
     * @param latitude  WGS84 latitude (20.50 to 26.75)
     * @param longitude WGS84 longitude (87.75 to 92.75)
     * @return formatted code like "BD-4HN-QR7T"
     * @throws OutOfBoundsException if coordinates are outside the coverage area
     */
    public static String encode(double latitude, double longitude) {
        return Encoder.encode(latitude, longitude);
    }

    /**
     * Decode a BanglaPIN code to the center point of its grid cell.
     *
     * @param code a BanglaPIN code (e.g., "BD-4HN-QR7T", "4HNQR7T", "bd-4hn-qr7t")
     * @return center coordinates of the grid cell
     * @throws ValidationException if the code is malformed
     */
    public static LatLng decode(String code) {
        return Decoder.decode(code);
    }

    /**
     * Decode a BanglaPIN code to the bounding box of its grid cell.
     *
     * @param code a BanglaPIN code
     * @return bounding box of the grid cell
     * @throws ValidationException if the code is malformed
     */
    public static BoundingBox decodeBounds(String code) {
        return Decoder.decodeBounds(code);
    }

    /**
     * Check if a string is a valid BanglaPIN code.
     *
     * @param code the string to validate
     * @return true if the code can be decoded
     */
    public static boolean isValid(String code) {
        try {
            Decoder.parse(code);
            return true;
        } catch (ValidationException e) {
            return false;
        }
    }

    /**
     * Get the 8 neighboring grid cell codes (N, NE, E, SE, S, SW, W, NW).
     * Neighbors that fall outside the coverage area are omitted.
     *
     * @param code a BanglaPIN code
     * @return list of neighboring codes (up to 8)
     * @throws ValidationException if the code is malformed
     */
    public static List<String> neighbors(String code) {
        long morton = Decoder.parse(code);
        int[] indices = MortonCode.deinterleave(morton);
        int latIdx = indices[0];
        int lngIdx = indices[1];

        int[][] offsets = {
                {1, 0}, {1, 1}, {0, 1}, {-1, 1},
                {-1, 0}, {-1, -1}, {0, -1}, {1, -1}
        };

        List<String> result = new ArrayList<>(8);
        for (int[] offset : offsets) {
            int nLat = latIdx + offset[0];
            int nLng = lngIdx + offset[1];
            if (nLat >= 0 && nLat < Constants.LAT_DIVISIONS
                    && nLng >= 0 && nLng < Constants.LNG_DIVISIONS) {
                long nMorton = MortonCode.interleave(nLat, nLng);
                result.add(mortonToFormatted(nMorton));
            }
        }
        return result;
    }

    /**
     * Get full information about a BanglaPIN grid cell.
     *
     * @param code a BanglaPIN code
     * @return grid cell details including code, center, bounds, and cell dimensions
     * @throws ValidationException if the code is malformed
     */
    public static GridCell info(String code) {
        // Re-encode to get normalized formatted code
        long morton = Decoder.parse(code);
        String normalized = mortonToFormatted(morton);
        BoundingBox bounds = Decoder.decodeBounds(code);
        LatLng center = bounds.center();

        return new GridCell(
                normalized,
                center,
                bounds,
                bounds.widthMeters(),
                bounds.heightMeters()
        );
    }

    /**
     * Normalize a BanglaPIN code to its canonical format (BD-XXX-XXXX, uppercase).
     *
     * @param code a BanglaPIN code in any accepted format
     * @return normalized code
     * @throws ValidationException if the code is malformed
     */
    public static String normalize(String code) {
        long morton = Decoder.parse(code);
        return mortonToFormatted(morton);
    }

    private static String mortonToFormatted(long morton) {
        char[] chars = new char[Constants.CODE_LENGTH];
        for (int i = Constants.CODE_LENGTH - 1; i >= 0; i--) {
            chars[i] = CharSet.encode((int) (morton & 0x1F));
            morton >>>= 5;
        }
        StringBuilder sb = new StringBuilder(12);
        sb.append(Constants.PREFIX).append('-');
        sb.append(chars, 0, 3).append('-');
        sb.append(chars, 3, 4);
        return sb.toString();
    }
}
