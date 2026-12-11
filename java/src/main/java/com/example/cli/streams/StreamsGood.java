package com.example.cli.streams;

import java.util.List;

/**
 * ✅ GOOD: Strict separation of stdout (machine data) and stderr (logs/progress) + semantic exit codes.
 */
public final class StreamsGood {

    private StreamsGood() {
    }

    public static void main(String[] args) {
        List<String> argList = List.of(args);
        if (argList.contains("--invalid")) {
            System.err.println("Error: --invalid flag received (exit code 2 = invalid usage).");
            System.exit(2);
        }

        System.err.println("ℹ Fetching records (stderr)...");
        System.err.println("✔ Processing complete (stderr).");

        if (argList.contains("--fail")) {
            System.err.println("✖ Downstream service unreachable (exit code 1 = runtime error).");
            System.exit(1);
        }

        // Only pure machine-readable output goes to stdout
        System.out.println("{\"status\":\"ok\",\"items\":[\"a\",\"b\",\"c\"]}");
    }
}
