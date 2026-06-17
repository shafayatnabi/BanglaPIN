package io.banglapin.core;

/**
 * Crockford Base-32 character set for BanglaPIN encoding.
 *
 * <p>Characters: 0123456789ABCDEFGHJKMNPQRSTVWXYZ (no I, L, O, U).
 * Decode is case-insensitive with aliases: O→0, I/L→1.
 */
public final class CharSet {

    private CharSet() {}

    private static final char[] ENCODE_TABLE = {
            '0', '1', '2', '3', '4', '5', '6', '7',
            '8', '9', 'A', 'B', 'C', 'D', 'E', 'F',
            'G', 'H', 'J', 'K', 'M', 'N', 'P', 'Q',
            'R', 'S', 'T', 'V', 'W', 'X', 'Y', 'Z'
    };

    private static final int[] DECODE_TABLE = new int[128];

    static {
        java.util.Arrays.fill(DECODE_TABLE, -1);
        for (int i = 0; i < ENCODE_TABLE.length; i++) {
            char c = ENCODE_TABLE[i];
            DECODE_TABLE[c] = i;
            if (Character.isLetter(c)) {
                DECODE_TABLE[Character.toLowerCase(c)] = i;
            }
        }
        // Aliases
        DECODE_TABLE['O'] = 0;
        DECODE_TABLE['o'] = 0;
        DECODE_TABLE['I'] = 1;
        DECODE_TABLE['i'] = 1;
        DECODE_TABLE['L'] = 1;
        DECODE_TABLE['l'] = 1;
    }

    /**
     * Encode a value (0-31) to its base-32 character.
     */
    public static char encode(int value) {
        if (value < 0 || value > 31) {
            throw new IllegalArgumentException("Value must be 0-31, got: " + value);
        }
        return ENCODE_TABLE[value];
    }

    /**
     * Decode a character to its value (0-31). Handles aliases and case.
     *
     * @throws ValidationException if the character is not in the alphabet
     */
    public static int decode(char c) {
        if (c < 0 || c >= 128 || DECODE_TABLE[c] == -1) {
            throw new ValidationException("Invalid BanglaPIN character: '" + c + "'");
        }
        return DECODE_TABLE[c];
    }

    /**
     * Check if a character is valid (including aliases).
     */
    public static boolean isValid(char c) {
        return c >= 0 && c < 128 && DECODE_TABLE[c] != -1;
    }
}
