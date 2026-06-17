package io.banglapin.cli;

import io.banglapin.core.BanglaPIN;
import io.banglapin.core.GridCell;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(name = "info", description = "Show detailed information about a BanglaPIN grid cell")
public class InfoCommand implements Runnable {

    @Parameters(index = "0", description = "BanglaPIN code")
    private String code;

    @Option(names = "--format", description = "Output format: text (default) or json")
    private String format = "text";

    @Override
    public void run() {
        GridCell cell = BanglaPIN.info(code);

        if ("json".equalsIgnoreCase(format)) {
            System.out.printf("{\"code\":\"%s\","
                            + "\"center\":{\"lat\":%.6f,\"lng\":%.6f},"
                            + "\"bounds\":{\"south\":%.6f,\"west\":%.6f,\"north\":%.6f,\"east\":%.6f},"
                            + "\"cellWidth\":%.2f,\"cellHeight\":%.2f}%n",
                    cell.code(),
                    cell.center().latitude(), cell.center().longitude(),
                    cell.bounds().southLat(), cell.bounds().westLng(),
                    cell.bounds().northLat(), cell.bounds().eastLng(),
                    cell.cellWidthMeters(), cell.cellHeightMeters());
        } else {
            System.out.println("Code:        " + cell.code());
            System.out.printf("Center:      %.6f, %.6f%n", cell.center().latitude(), cell.center().longitude());
            System.out.printf("Bounds:      SW(%.6f, %.6f) NE(%.6f, %.6f)%n",
                    cell.bounds().southLat(), cell.bounds().westLng(),
                    cell.bounds().northLat(), cell.bounds().eastLng());
            System.out.printf("Cell size:   %.2fm x %.2fm%n", cell.cellWidthMeters(), cell.cellHeightMeters());
        }
    }
}
