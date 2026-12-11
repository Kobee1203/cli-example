package com.example.cli.progress;

import java.util.List;

/**
 * ❌ BAD: Common progress bar pitfalls in Java.
 *
 * Pitfalls demonstrated:
 * 1. Uses `\r` without `\u001B[2K` -> shorter task names leave ghost characters behind.
 * 2. Never hides/restores cursor (`\u001B[?25l` / `\u001B[?25h`).
 * 3. Prints directly to System.out instead of System.err (breaks piping).
 * 4. No terminal-width truncation -> long task names wrap onto 2 lines and duplicate vertically.
 */
public final class ProgressBad {

    private ProgressBad() {
    }

    public static void main(String[] args) throws InterruptedException {
        boolean fast = List.of(args).contains("--fast");
        long delayMs = fast ? 30L : 250L;

        String[] tasks = {
                "Analyzing a_very_long_enterprise_configuration_descriptor_module_name.json",
                "Compiling core",
                "Done",
                "A_long_task_that_might_wrap_on_narrow_terminals_and_break_carriage_return_completely_when_columns_are_small",
                "OK"
        };

        System.out.println("=== BAD Progress Bar (Java — watch the ghost characters!) ===");

        for (int i = 0; i < tasks.length; i++) {
            int percent = (int) (((i + 1) / (double) tasks.length) * 100);
            int filled = (int) ((percent / 100.0) * 30);
            String bar = "█".repeat(filled) + "▒".repeat(30 - filled);

            System.out.print("\r" + bar + " " + percent + "% > " + tasks[i]);
            System.out.flush();
            Thread.sleep(delayMs);
        }
        System.out.println();
    }
}
