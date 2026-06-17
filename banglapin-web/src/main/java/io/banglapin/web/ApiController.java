package io.banglapin.web;

import io.banglapin.core.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ApiController {

    @GetMapping("/encode")
    public ResponseEntity<?> encode(@RequestParam double lat, @RequestParam double lng) {
        try {
            String code = BanglaPIN.encode(lat, lng);
            GridCell cell = BanglaPIN.info(code);
            return ResponseEntity.ok(cellToMap(cell));
        } catch (OutOfBoundsException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/decode")
    public ResponseEntity<?> decode(@RequestParam String code) {
        try {
            GridCell cell = BanglaPIN.info(code);
            return ResponseEntity.ok(cellToMap(cell));
        } catch (ValidationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/validate")
    public Map<String, Object> validate(@RequestParam String code) {
        boolean valid = BanglaPIN.isValid(code);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("valid", valid);
        if (valid) {
            result.put("normalized", BanglaPIN.normalize(code));
        }
        return result;
    }

    @GetMapping("/neighbors")
    public ResponseEntity<?> neighbors(@RequestParam String code) {
        try {
            List<String> neighbors = BanglaPIN.neighbors(code);
            return ResponseEntity.ok(Map.of("neighbors", neighbors));
        } catch (ValidationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/info")
    public ResponseEntity<?> info(@RequestParam String code) {
        try {
            GridCell cell = BanglaPIN.info(code);
            return ResponseEntity.ok(cellToMap(cell));
        } catch (ValidationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private Map<String, Object> cellToMap(GridCell cell) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", cell.code());
        result.put("center", Map.of("lat", cell.center().latitude(), "lng", cell.center().longitude()));
        result.put("bounds", Map.of(
                "south", cell.bounds().southLat(),
                "west", cell.bounds().westLng(),
                "north", cell.bounds().northLat(),
                "east", cell.bounds().eastLng()));
        result.put("cellWidth", cell.cellWidthMeters());
        result.put("cellHeight", cell.cellHeightMeters());
        return result;
    }
}
