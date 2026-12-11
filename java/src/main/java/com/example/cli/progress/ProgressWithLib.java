package com.example.cli.progress;

import me.tongfei.progressbar.ProgressBar;
import me.tongfei.progressbar.ProgressBarBuilder;
import me.tongfei.progressbar.ProgressBarStyle;

import java.util.List;

/**
 * ✅ GOOD (with library): Using {@code me.tongfei:progressbar}.
 *
 * Try-with-resources handles cursor restoration, ETA calculation,
 * terminal width adaptation, and non-TTY fallbacks automatically.
 */
public final class ProgressWithLib {

    private ProgressWithLib() {
    }

    public static void main(String[] args) throws InterruptedException {
        boolean fast = List.of(args).contains("--fast");
        long delayMs = fast ? 20L : 100L;
        String[] tasks = {"Core", "Model Parser", "Code Generator", "Formatter", "Validator"};

        try (ProgressBar pb = new ProgressBarBuilder()
                .setTaskName("Generating")
                .setInitialMax(20)
                .setStyle(ProgressBarStyle.COLORFUL_UNICODE_BLOCK)
                .build()) {
            for (int i = 0; i < 20; i++) {
                Thread.sleep(delayMs);
                pb.setExtraMessage(tasks[i % tasks.length]);
                pb.step();
            }
        }
        System.err.println("✔ Generation finished cleanly.");
    }
}
