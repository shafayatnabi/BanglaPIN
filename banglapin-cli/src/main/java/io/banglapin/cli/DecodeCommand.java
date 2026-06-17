package io.banglapin.cli;

import io.banglapin.core.BanglaPIN;
import io.banglapin.core.BoundingBox;
import io.banglapin.core.LatLng;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(name = "decode", description = "Decode a BanglaPIN code to coordinates")
public class DecodeCommand implements Runnable {

    @Parameters(index = "0", description = "BanglaPIN code")
    private String code;

    @Option(names = "--format", description = "Output format: text (default) or json")
    private String format = "text";

    @Option(names = "--bounds", description = "Include bounding box in output")
    private boolean bounds;

    @Override
    public void run() {
        LatLng center = BanglaPIN.decode(code);

        if ("json".equalsIgnoreCase(format)) {
            BoundingBox bbox = BanglaPIN.decodeBounds(code);
            System.out.printf("{\"center\":{\"lat\":%.6f,\"lng\":%.6f},"
                            + "\"bounds\":{\"south\":%.6f,\"west\":%.6f,\"north\":%.6f,\"east\":%.6f}}%n",
                    center.latitude(), center.longitude(),
                    bbox.southLat(), bbox.westLng(), bbox.northLat(), bbox.eastLng());
        } else if (bounds) {
            BoundingBox bbox = BanglaPIN.decodeBounds(code);
            System.out.printf("%.6f, %.6f%n", center.latitude(), center.longitude());
            System.out.printf("Bounds: SW(%.6f, %.6f) NE(%.6f, %.6f)%n",
                    bbox.southLat(), bbox.westLng(), bbox.northLat(), bbox.eastLng());
        } else {
            System.out.printf("%.6f, %.6f%n", center.latitude(), center.longitude());
        }
    }
}
