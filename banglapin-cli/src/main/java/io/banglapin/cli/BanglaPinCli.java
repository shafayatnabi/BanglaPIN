package io.banglapin.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(
        name = "banglapin",
        mixinStandardHelpOptions = true,
        version = "BanglaPIN 0.1.0",
        description = "Open-source address code system for Bangladesh",
        subcommands = {
                EncodeCommand.class,
                DecodeCommand.class,
                ValidateCommand.class,
                NeighborsCommand.class,
                InfoCommand.class
        }
)
public class BanglaPinCli implements Runnable {

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new BanglaPinCli()).execute(args);
        System.exit(exitCode);
    }
}
