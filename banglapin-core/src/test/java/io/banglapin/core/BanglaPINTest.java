package io.banglapin.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BanglaPINTest {

    // --- Round-trip tests for known locations ---

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Dhaka (Shahbag),       23.7387,  90.3950",
            "Chittagong (GEC),      22.3569,  91.7832",
            "Sylhet (Zindabazar),   24.8949,  91.8687",
            "Rangpur (Town Hall),   25.7439,  89.2752",
            "Khulna (Rail Station), 22.8098,  89.5403",
            "Cox's Bazar (Beach),   21.4272,  92.0058",
            "Rajshahi (Padma),      24.3745,  88.6042",
            "Barisal (Launch Ghat), 22.7010,  90.3535",
            "Mymensingh,            24.7471,  90.4203",
            "Comilla,               23.4607,  91.1809"
    })
    void encodeDecodeRoundTrip(String name, double lat, double lng) {
        String code = BanglaPIN.encode(lat, lng);

        // Code format: BD-XXX-XXXX
        assertTrue(code.matches("BD-[0-9A-Z]{3}-[0-9A-Z]{4}"),
                "Code format mismatch: " + code);

        // Decode and verify within cell bounds
        LatLng decoded = BanglaPIN.decode(code);
        BoundingBox bounds = BanglaPIN.decodeBounds(code);

        assertTrue(decoded.latitude() >= bounds.southLat());
        assertTrue(decoded.latitude() <= bounds.northLat());
        assertTrue(decoded.longitude() >= bounds.westLng());
        assertTrue(decoded.longitude() <= bounds.eastLng());

        // Re-encode should produce the same code
        String reEncoded = BanglaPIN.encode(decoded.latitude(), decoded.longitude());
        assertEquals(code, reEncoded, "Re-encoding center should produce same code");
    }

    @Test
    void encodeDecodeAccuracy() {
        // Shahbag, Dhaka
        double lat = 23.7387;
        double lng = 90.3950;

        String code = BanglaPIN.encode(lat, lng);
        LatLng decoded = BanglaPIN.decode(code);

        // Decoded center should be within ~3m of original
        double latDiffMeters = Math.abs(decoded.latitude() - lat) * Constants.METERS_PER_DEG_LAT;
        double lngDiffMeters = Math.abs(decoded.longitude() - lng) * Constants.METERS_PER_DEG_LNG_AT_MID;

        assertTrue(latDiffMeters < 3.0, "Lat error: " + latDiffMeters + "m");
        assertTrue(lngDiffMeters < 4.0, "Lng error: " + lngDiffMeters + "m");
    }

    // --- Cell size verification ---

    @Test
    void cellSizeWithin5m() {
        String code = BanglaPIN.encode(23.7387, 90.3950);
        GridCell cell = BanglaPIN.info(code);

        assertTrue(cell.cellHeightMeters() < 5.0,
                "Cell height " + cell.cellHeightMeters() + "m exceeds 5m");
        assertTrue(cell.cellWidthMeters() < 5.0,
                "Cell width " + cell.cellWidthMeters() + "m exceeds 5m");
    }

    // --- Validation ---

    @Test
    void isValidAcceptsValidCodes() {
        String code = BanglaPIN.encode(23.7387, 90.3950);
        assertTrue(BanglaPIN.isValid(code));
    }

    @Test
    void isValidAcceptsLowerCase() {
        String code = BanglaPIN.encode(23.7387, 90.3950).toLowerCase();
        assertTrue(BanglaPIN.isValid(code));
    }

    @Test
    void isValidAcceptsWithoutPrefix() {
        String code = BanglaPIN.encode(23.7387, 90.3950);
        String bare = code.substring(3).replace("-", ""); // strip "BD-" and dashes
        assertTrue(BanglaPIN.isValid(bare));
    }

    @Test
    void isValidRejectsInvalidInput() {
        assertFalse(BanglaPIN.isValid(""));
        assertFalse(BanglaPIN.isValid("BD-!!!-????"));
        assertFalse(BanglaPIN.isValid("BD-AB")); // too short
        assertFalse(BanglaPIN.isValid("BD-ABCDEFGHIJ")); // too long
    }

    // --- Alias handling ---

    @Test
    void decodeHandlesAliases() {
        // Encode a point, then replace valid chars with aliases and decode
        String code = BanglaPIN.encode(23.7387, 90.3950);
        String normalized = BanglaPIN.normalize(code);

        // Replace '0' with 'O' and '1' with 'I' in the code
        String aliased = code.replace('0', 'O').replace('1', 'I');
        String aliasedNorm = BanglaPIN.normalize(aliased);
        assertEquals(normalized, aliasedNorm);
    }

    // --- Neighbors ---

    @Test
    void neighborsReturns8ForInteriorCell() {
        String code = BanglaPIN.encode(23.7387, 90.3950); // Dhaka, interior
        List<String> neighbors = BanglaPIN.neighbors(code);
        assertEquals(8, neighbors.size());

        // All neighbors should be valid
        for (String n : neighbors) {
            assertTrue(BanglaPIN.isValid(n));
        }

        // No neighbor should equal the original
        for (String n : neighbors) {
            assertNotEquals(code, n);
        }
    }

    @Test
    void neighborsReturnsFewerAtBoundary() {
        // Encode a point at the SW corner of the coverage area (grid cell 0,0)
        String code = BanglaPIN.encode(Constants.MIN_LAT + 0.000001, Constants.MIN_LNG + 0.000001);
        List<String> neighbors = BanglaPIN.neighbors(code);
        assertTrue(neighbors.size() < 8, "SW corner should have fewer than 8 neighbors");
        assertTrue(neighbors.size() >= 3, "SW corner should have at least 3 neighbors (N, NE, E)");
    }

    // --- Spatial locality ---

    @Test
    void nearbyPointsSharePrefix() {
        // Two points ~10m apart should share most of the code
        String code1 = BanglaPIN.encode(23.73870, 90.39500);
        String code2 = BanglaPIN.encode(23.73875, 90.39505);

        String bare1 = code1.replace("BD-", "").replace("-", "");
        String bare2 = code2.replace("BD-", "").replace("-", "");

        // Should share at least first 4 characters
        int shared = 0;
        for (int i = 0; i < bare1.length(); i++) {
            if (bare1.charAt(i) == bare2.charAt(i)) shared++;
            else break;
        }
        assertTrue(shared >= 4, "Nearby points should share at least 4 chars, shared: " + shared);
    }

    // --- Out of bounds ---

    @Test
    void encodeRejectsOutOfBounds() {
        assertThrows(OutOfBoundsException.class, () -> BanglaPIN.encode(0.0, 0.0));
        assertThrows(OutOfBoundsException.class, () -> BanglaPIN.encode(27.0, 90.0)); // north of coverage
        assertThrows(OutOfBoundsException.class, () -> BanglaPIN.encode(23.0, 93.0)); // east of coverage
    }

    // --- Boundary coordinates ---

    @Test
    void encodeHandlesBoundaryCoordinates() {
        // Exact MIN boundaries
        assertDoesNotThrow(() -> BanglaPIN.encode(Constants.MIN_LAT, Constants.MIN_LNG));
        // Exact MAX boundaries
        assertDoesNotThrow(() -> BanglaPIN.encode(Constants.MAX_LAT, Constants.MAX_LNG));
    }

    // --- Info ---

    @Test
    void infoReturnsCompleteData() {
        GridCell cell = BanglaPIN.info("BD-000-0000");
        assertNotNull(cell.code());
        assertNotNull(cell.center());
        assertNotNull(cell.bounds());
        assertTrue(cell.cellWidthMeters() > 0);
        assertTrue(cell.cellHeightMeters() > 0);
    }

    // --- Normalize ---

    @Test
    void normalizeProducesCanonicalFormat() {
        String code = BanglaPIN.encode(23.7387, 90.3950);
        String bare = code.replace("BD-", "").replace("-", "").toLowerCase();

        assertEquals(code, BanglaPIN.normalize(bare));
        assertEquals(code, BanglaPIN.normalize("bd-" + bare.substring(0, 3) + "-" + bare.substring(3)));
        assertEquals(code, BanglaPIN.normalize(code));
    }
}
