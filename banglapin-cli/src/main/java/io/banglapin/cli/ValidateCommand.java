package io.banglapin.cli;

import io.banglapin.core.BanglaPIN;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(name = "validate", description = "Validate a BanglaPIN code")
public class ValidateCommand implements Runnable {

    @Parameters(index = "0", description = "BanglaPIN code to validate")
    private String code;

    @Option(names = "--format", description = "Output format: text (default) or json")
    private String format = "text";

    @Override
    public void run() {
        boolean valid = BanglaPIN.isValid(code);

        if ("json".equalsIgnoreCase(format)) {
            if (valid) {
                String normalized = BanglaPIN.normalize(code);
                System.out.printf("{\"valid\":true,\"normalized\":\"%s\"}%n", normalized);
            } else {
                System.out.println("{\"valid\":false}");
            }
        } else {
            if (valid) {
                String normalized = BanglaPIN.normalize(code);
                System.out.println("VALID");
                if (!code.equals(normalized)) {
                    System.out.println("Normalized: " + normalized);
                }
            } else {
                System.out.println("INVALID");
            }
        }
    }
}
