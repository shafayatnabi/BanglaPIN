package io.banglapin.cli;

import io.banglapin.core.BanglaPIN;
import io.banglapin.core.GridCell;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(name = "encode", description = "Encode latitude/longitude to a BanglaPIN code")
public class EncodeCommand implements Runnable {

    @Parameters(index = "0", description = "Latitude")
    private double latitude;

    @Parameters(index = "1", description = "Longitude")
    private double longitude;

    @Option(names = "--format", description = "Output format: text (default) or json")
    private String format = "text";

    @Option(names = "--bare", description = "Output code without BD- prefix and dashes")
    private boolean bare;

    @Override
    public void run() {
        String code = BanglaPIN.encode(latitude, longitude);

        if ("json".equalsIgnoreCase(format)) {
            GridCell cell = BanglaPIN.info(code);
            System.out.printf("{\"code\":\"%s\",\"center\":{\"lat\":%.6f,\"lng\":%.6f},"
                            + "\"bounds\":{\"south\":%.6f,\"west\":%.6f,\"north\":%.6f,\"east\":%.6f}}%n",
                    cell.code(),
                    cell.center().latitude(), cell.center().longitude(),
                    cell.bounds().southLat(), cell.bounds().westLng(),
                    cell.bounds().northLat(), cell.bounds().eastLng());
        } else if (bare) {
            System.out.println(code.replace("BD-", "").replace("-", ""));
        } else {
            System.out.println(code);
        }
    }
}
