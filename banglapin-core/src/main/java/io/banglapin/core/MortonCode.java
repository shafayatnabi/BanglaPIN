package io.banglapin.core;

/**
 * Morton (Z-order) curve encoding for interleaving latitude and longitude bits.
 *
 * <p>Interleaves 18 latitude bits and 17 longitude bits into a 35-bit value.
 * Bit layout (MSB to LSB):
 * <pre>
 * Bit:  34   33   32   31   30   29   28  ...  2    1    0
 *       Y17  X16  Y16  X15  Y15  X14  Y14 ...  Y1   X0   Y0
 * </pre>
 * Where Y = latitude bits, X = longitude bits.
 * The first 34 bits (0-33) interleave 17 lat bits and 17 lng bits.
 * Bit 34 holds the extra (18th) latitude bit.
 */
public final class MortonCode {

    private MortonCode() {}

    /**
     * Interleave latitude and longitude indices into a Morton code.
     *
     * @param latIdx latitude grid index (0 to 2^18 - 1)
     * @param lngIdx longitude grid index (0 to 2^17 - 1)
     * @return 35-bit Morton code
     */
    public static long interleave(int latIdx, int lngIdx) {
        long result = 0;
        // Interleave lower 17 bits: lat at odd positions, lng at even
        for (int i = 0; i < 17; i++) {
            result |= ((long) ((lngIdx >> i) & 1)) << (2 * i);
            result |= ((long) ((latIdx >> i) & 1)) << (2 * i + 1);
        }
        // 18th latitude bit goes at position 34
        result |= ((long) ((latIdx >> 17) & 1)) << 34;
        return result;
    }

    /**
     * De-interleave a Morton code back into latitude and longitude indices.
     *
     * @param morton 35-bit Morton code
     * @return array of [latIdx, lngIdx]
     */
    public static int[] deinterleave(long morton) {
        int latIdx = 0;
        int lngIdx = 0;
        for (int i = 0; i < 17; i++) {
            lngIdx |= (int) ((morton >> (2 * i)) & 1) << i;
            latIdx |= (int) ((morton >> (2 * i + 1)) & 1) << i;
        }
        // Extract 18th latitude bit from position 34
        latIdx |= (int) ((morton >> 34) & 1) << 17;
        return new int[]{latIdx, lngIdx};
    }
}
