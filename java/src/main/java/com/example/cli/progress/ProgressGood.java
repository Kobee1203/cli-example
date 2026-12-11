package com.example.cli.progress;

import com.example.cli.utils.Ansi;
import com.example.cli.utils.TerminalSupport;
import com.example.cli.utils.TerminalSupport.TerminalCapabilities;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * ✅ GOOD: Production-grade pure ANSI progress bar in Java.
 *
 * Key practices applied:
 * 1. `\r\u001B[2K` returns to column 0 and erases the entire line (eliminates ghost characters).
 * 2. Hides cursor (`\u001B[?25l`) and restores it (`\u001B[?25h`) on completion AND via a JVM shutdown hook.
 * 3. Bypasses logging frameworks (which add prefixes/newlines) and writes unbuffered to `System.err` + `flush()`.
 * 4. `synchronized` + percentage throttling (`percent > lastPercent`) prevents I/O saturation.
 * 5. Truncates task description to terminal width (`COLUMNS`) so lines never wrap.
 * 6. Resets color after each segment via {@link Ansi} and appends a trailing space `" "` as a harmless safety margin.
 * 7. Uses {@link TerminalSupport} so `--verbose` / piped runs emit clean milestone lines while TTY & IDE consoles animate.
 */
public final class ProgressGood {

    private static final String FG_DONE = Ansi.fg256Code(39);
    private static final String FG_TODO = Ansi.fg256Code(244);
    private static final String FG_COMPLETED = Ansi.fg256Code(70);
    private static final int BAR_SIZE = 32;

    public static final class ProgressTracker {

        private final int total;
        private final boolean verbose;
        private final boolean ansiOutput;
        private final boolean colorEnabled;
        private final int terminalWidth;
        private final AtomicBoolean cursorHidden = new AtomicBoolean(false);
        private final Thread shutdownHook;

        private int current = 0;
        private int lastPercent = -1;

        public ProgressTracker(
                int total,
                boolean verbose,
                boolean ansiOutput,
                boolean colorEnabled,
                int terminalWidth) {
            this.total = Math.max(1, total);
            this.verbose = verbose;
            this.ansiOutput = ansiOutput;
            this.colorEnabled = colorEnabled;
            this.terminalWidth = Math.max(40, terminalWidth);
            this.shutdownHook = new Thread(this::restoreCursor);

            init();
        }

        private synchronized void init() {
            if (verbose || !ansiOutput) {
                return;
            }
            Runtime.getRuntime().addShutdownHook(shutdownHook);
            cursorHidden.set(true);
            writeRaw(Ansi.HIDE_CURSOR + "\n");
            writeRaw(renderBar(0, total, "Initializing...", terminalWidth, BAR_SIZE, colorEnabled, false));
        }

        public synchronized void tick(String task) {
            current++;
            int percent = (int) (((double) current / total) * 100);

            if (percent <= lastPercent && current < total) {
                return;
            }
            lastPercent = percent;

            if (verbose || !ansiOutput) {
                writeRaw(String.format("[%d%%] (%d/%d) %s%n", percent, current, total, task));
                return;
            }

            if (current >= total) {
                writeRaw(renderBar(total, total, "✔ Completed", terminalWidth, BAR_SIZE, colorEnabled, true));
                restoreCursor();
                writeRaw("\n\n");
                try {
                    Runtime.getRuntime().removeShutdownHook(shutdownHook);
                } catch (IllegalStateException ignored) {
                    // JVM is already shutting down
                }
            } else {
                writeRaw(renderBar(current, total, task, terminalWidth, BAR_SIZE, colorEnabled, false));
            }
        }

        private void restoreCursor() {
            if (cursorHidden.compareAndSet(true, false)) {
                writeRaw(Ansi.SHOW_CURSOR);
            }
        }

        @SuppressWarnings("java:S106")
        private static void writeRaw(String message) {
            System.err.print(message);
            System.err.flush();
        }
    }

    public static String renderBar(
            int current,
            int total,
            String task,
            int terminalWidth,
            int barSize,
            boolean colorEnabled,
            boolean completed) {

        int safeTotal = Math.max(1, total);
        int clamped = Math.min(Math.max(0, current), safeTotal);
        int percent = (int) (((double) clamped / safeTotal) * 100);
        int completedBars = (int) Math.round((percent / 100.0) * barSize);

        StringBuilder sb = new StringBuilder(Ansi.RESET_LINE);
        sb.append(Ansi.style("█".repeat(completedBars), colorEnabled, FG_DONE));
        sb.append(Ansi.style("▒".repeat(barSize - completedBars), colorEnabled, FG_TODO));

        String info = String.format(" %d%% (%d/%d)", percent, clamped, safeTotal);
        sb.append(info);

        int prefixLen = barSize + info.length() + 1;
        if (task != null && !task.isEmpty()) {
            int available = terminalWidth - prefixLen - 3; // " > "
            String truncated = truncate(task, available);
            if (!truncated.isEmpty()) {
                sb.append(" > ");
                sb.append(Ansi.style(truncated, colorEnabled, completed ? FG_COMPLETED : Ansi.CODE_DEFAULT_FG));
            }
        }

        // Trailing space after the last ANSI reset: a harmless safety margin (not required in the terminals tested recently)
        //sb.append(" ");
        return sb.toString();
    }

    private static String truncate(String text, int maxLen) {
        if (maxLen <= 0) {
            return "";
        }
        if (text.length() <= maxLen) {
            return text;
        }
        if (maxLen <= 3) {
            return text.substring(0, maxLen);
        }
        return text.substring(0, maxLen - 1) + "…";
    }

    public static void main(String[] args) throws InterruptedException {
        List<String> argList = List.of(args);
        boolean fast = argList.contains("--fast");
        boolean verbose = argList.contains("--verbose");
        long delayMs = fast ? 15L : 80L;

        TerminalCapabilities caps = TerminalSupport.detect();
        String[] tasks = {
                "Loading schema definitions from local repository",
                "Resolving a_very_long_enterprise_configuration_descriptor_module_name.json",
                "Generating data models",
                "Compiling short task",
                "Formatting sources",
                "Running validation checks",
                "Writing artifacts to disk"
        };

        int totalSteps = 28;
        ProgressTracker tracker = new ProgressTracker(
                totalSteps, verbose, caps.supportsAnsiOutput(), caps.colorEnabled(), caps.width());
        for (int i = 0; i < totalSteps; i++) {
            Thread.sleep(delayMs);
            tracker.tick(tasks[i % tasks.length]);
        }
    }
}
