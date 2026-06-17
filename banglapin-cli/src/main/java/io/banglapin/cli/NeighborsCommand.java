package io.banglapin.cli;

import io.banglapin.core.BanglaPIN;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.util.List;

@Command(name = "neighbors", description = "Get neighboring grid cell codes")
public class NeighborsCommand implements Runnable {

    @Parameters(index = "0", description = "BanglaPIN code")
    private String code;

    @Option(names = "--format", description = "Output format: text (default) or json")
    private String format = "text";

    @Override
    public void run() {
        List<String> neighbors = BanglaPIN.neighbors(code);

        if ("json".equalsIgnoreCase(format)) {
            System.out.print("{\"neighbors\":[");
            for (int i = 0; i < neighbors.size(); i++) {
                if (i > 0) System.out.print(",");
                System.out.printf("\"%s\"", neighbors.get(i));
            }
            System.out.println("]}");
        } else {
            for (String neighbor : neighbors) {
                System.out.println(neighbor);
            }
        }
    }
}
