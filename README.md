# BanglaPIN

Open-source address code system for Bangladesh. Every ~3m x ~4m area of the country gets a unique, short code like `BD-M1T-GSN5`.

Inspired by India's [DigiPIN](https://www.indiapost.gov.in/VAS/Pages/digipin.aspx).

## Why?

Many areas in Bangladesh — especially rural and informal settlements — lack proper street addresses. This makes deliveries, emergency response, and everyday navigation difficult. BanglaPIN solves this by encoding any location into a short, memorable code that anyone can share over a phone call, type on a mobile keyboard, or remember for daily use.

## How It Works

BanglaPIN encodes latitude/longitude coordinates into a 7-character [Crockford Base-32](https://www.crockford.com/base32.html) string using [Morton (Z-order) curve](https://en.wikipedia.org/wiki/Z-order_curve) bit interleaving.

```
  23.8103°N, 90.4125°E  →  BD-M1T-GSN5
```

| Property | Value |
|----------|-------|
| Grid cell size | ~2.65m x ~3.89m |
| Code format | `BD-XXX-XXXX` |
| Character set | `0-9 A-H J K M N P-T V-Z` (no I, L, O, U) |
| Coverage | Bangladesh + ~20km buffer zone |
| Dependencies | None (pure algorithm) |

Codes are **case-insensitive** and handle typo aliases: `O`→`0`, `I`/`L`→`1`.

## Quick Start

**Requirements:** Java 21+, Gradle 8.13+

```bash
# Build
./gradlew build

# Encode a location
java -jar banglapin-cli/build/libs/banglapin-cli-0.1.0-SNAPSHOT-all.jar encode 23.8103 90.4125
# BD-M1T-GSN5

# Decode a code
java -jar banglapin-cli/build/libs/banglapin-cli-0.1.0-SNAPSHOT-all.jar decode BD-M1T-GSN5
# 23.810311, 90.412487
```

## Library Usage

```java
import io.banglapin.core.*;

// Encode
String code = BanglaPIN.encode(23.8103, 90.4125);
// "BD-M1T-GSN5"

// Decode to center point
LatLng center = BanglaPIN.decode("BD-M1T-GSN5");
// 23.810311, 90.412487

// Decode to bounding box
BoundingBox bounds = BanglaPIN.decodeBounds("BD-M1T-GSN5");

// Validate
BanglaPIN.isValid("BD-M1T-GSN5"); // true
BanglaPIN.isValid("INVALID");      // false

// Get 8 neighboring cells
List<String> neighbors = BanglaPIN.neighbors("BD-M1T-GSN5");

// Full cell info
GridCell cell = BanglaPIN.info("BD-M1T-GSN5");
```

## CLI

```bash
banglapin encode <lat> <lng>        # Encode coordinates
banglapin decode <code>             # Decode to coordinates
banglapin validate <code>           # Check if a code is valid
banglapin neighbors <code>          # List 8 neighboring cells
banglapin info <code>               # Full cell details
```

All commands support `--format=json`. The `encode` command supports `--bare` for output without the `BD-` prefix.

## Web Demo

```bash
./gradlew :banglapin-web:bootRun
```

Open http://localhost:8080 — click the map to encode locations, enter a code to decode and fly to it.

## Project Structure

```
banglapin/
├── banglapin-core/     Zero-dependency encoding/decoding library
├── banglapin-cli/      Command-line tool (picocli)
├── banglapin-web/      Web demo (Spring Boot + Leaflet.js)
└── test-fixtures/      Golden test vectors for cross-language ports
```

## Example Codes

| Location | Coordinates | BanglaPIN |
|----------|------------|-----------|
| Dhaka (Motijheel) | 23.7104, 90.4074 | `BD-M0T-5AZP` |
| Chittagong (GEC) | 22.3569, 91.7832 | `BD-D5N-0QZN` |
| Cox's Bazar (Beach) | 21.4272, 92.0058 | `BD-73J-ZY67` |

## Algorithm

1. Validate coordinates are within Bangladesh's bounding box (20.50–26.75°N, 87.75–92.75°E)
2. Normalize to `[0, 1)` within the bounding box
3. Quantize to grid indices: 2^18 latitude divisions, 2^17 longitude divisions
4. Interleave bits using Morton Z-order curve (35 bits total)
5. Encode as 7 Crockford Base-32 characters
6. Format as `BD-XXX-XXXX`

Decoding is the exact reverse. See [test-fixtures/golden-vectors.csv](test-fixtures/golden-vectors.csv) for reference test vectors.

## License

[MIT](LICENSE)
