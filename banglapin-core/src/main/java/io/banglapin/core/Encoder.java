package io.banglapin.core;

/**
 * Encodes geographic coordinates into BanglaPIN codes.
 */
final class Encoder {

    private Encoder() {}

    /**
     * Encode a latitude/longitude pair into a formatted BanglaPIN code.
     *
     * @throws OutOfBoundsException if coordinates are outside the coverage area
     */
    static String encode(double latitude, double longitude) {
        validateBounds(latitude, longitude);

        double normLat = (latitude - Constants.MIN_LAT) / Constants.LAT_RANGE;
        double normLng = (longitude - Constants.MIN_LNG) / Constants.LNG_RANGE;

        // Clamp to [0, 1) to handle exact MAX boundary
        normLat = Math.min(normLat, 1.0 - 1e-10);
        normLng = Math.min(normLng, 1.0 - 1e-10);

        int latIdx = (int) (normLat * Constants.LAT_DIVISIONS);
        int lngIdx = (int) (normLng * Constants.LNG_DIVISIONS);

        long morton = MortonCode.interleave(latIdx, lngIdx);

        return format(mortonToChars(morton));
    }

    private static void validateBounds(double lat, double lng) {
        if (lat < Constants.MIN_LAT || lat > Constants.MAX_LAT
                || lng < Constants.MIN_LNG || lng > Constants.MAX_LNG) {
            throw new OutOfBoundsException(lat, lng);
        }
    }

    private static char[] mortonToChars(long morton) {
        char[] chars = new char[Constants.CODE_LENGTH];
        for (int i = Constants.CODE_LENGTH - 1; i >= 0; i--) {
            chars[i] = CharSet.encode((int) (morton & 0x1F));
            morton >>>= 5;
        }
        return chars;
    }

    private static String format(char[] chars) {
        // BD-XXX-XXXX
        StringBuilder sb = new StringBuilder(12);
        sb.append(Constants.PREFIX).append('-');
        sb.append(chars, 0, 3).append('-');
        sb.append(chars, 3, 4);
        return sb.toString();
    }
}
