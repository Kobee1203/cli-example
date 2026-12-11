package com.example.cli.cli;

import com.example.cli.progress.ProgressGood.ProgressTracker;
import com.example.cli.utils.Ansi;
import com.example.cli.utils.Emojis;
import com.example.cli.utils.TerminalSupport;
import com.example.cli.utils.TerminalSupport.TerminalCapabilities;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.util.concurrent.Callable;

import static com.example.cli.utils.Ansi.CODE_BOLD;
import static com.example.cli.utils.Ansi.CODE_GREEN;

/**
 * ✅ GOOD (full mini-CLI): Combining Picocli 4.7 with clean progress & stream handling.
 */
@Command(
        name = "cli-example",
        mixinStandardHelpOptions = true,
        version = "cli-example 1.0.0",
        description = "Demonstrates a well-behaved Java CLI built with Picocli.",
        subcommands = {CliWithLib.DeployCommand.class}
)
public final class CliWithLib implements Callable<Integer> {

    @Override
    public Integer call() {
        CommandLine.usage(this, System.err);
        return 0;
    }

    @Command(
            name = "deploy",
            mixinStandardHelpOptions = true,
            description = "Simulate deploying an artifact to a target environment."
    )
    public static final class DeployCommand implements Callable<Integer> {

        enum Target {
            dev, staging, prod
        }

        @Option(names = {"-t", "--target"}, defaultValue = "dev", description = "Target environment: ${COMPLETION-CANDIDATES}")
        private Target target;

        @Option(names = {"-v", "--verbose"}, description = "Verbose diagnostic logging (disables animated progress bar)")
        private boolean verbose;

        @Option(names = "--no-color", description = "Disable ANSI color output")
        private boolean noColor;

        @Option(names = {"-y", "--yes"}, description = "Non-interactive confirmation for CI pipelines")
        private boolean yes;

        @Parameters(index = "0", arity = "0..1", defaultValue = "app.jar", description = "Artifact path")
        private String artifact;

        @Override
        public Integer call() throws Exception {
            TerminalCapabilities caps = TerminalSupport.detect();
            boolean colorEnabled = !noColor && caps.colorEnabled();

            if (target == Target.prod && !yes && !caps.nativeTty()) {
                System.err.println(Emojis.WARNING.format("Refusing production deploy in non-TTY without --yes."));
                return 2;
            }

            System.err.println(Ansi.style(
                    Emojis.PACKAGE.format("Deploying " + artifact + " to " + target),
                    colorEnabled,
                    CODE_BOLD,
                    CODE_GREEN));

            String[] steps = {"Validating manifest", "Uploading artifact", "Health checking", "Finalizing"};
            ProgressTracker tracker = new ProgressTracker(
                    steps.length, verbose, caps.supportsAnsiOutput(), colorEnabled, caps.width());
            for (String step : steps) {
                Thread.sleep(40L);
                tracker.tick(step);
            }

            // Machine-readable payload on stdout
            System.out.printf("{\"deployed\":true,\"target\":\"%s\",\"artifact\":\"%s\"}%n", target, artifact);
            return 0;
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new CliWithLib()).execute(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
