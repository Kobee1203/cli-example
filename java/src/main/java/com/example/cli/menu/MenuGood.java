package com.example.cli.menu;

import com.example.cli.utils.Ansi;
import com.example.cli.utils.TerminalSupport;
import com.example.cli.utils.TerminalSupport.TerminalCapabilities;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static com.example.cli.utils.Ansi.CODE_CYAN;
import static com.example.cli.utils.Ansi.CODE_DIM;

/**
 * ✅ GOOD (from scratch): Pure Java ANSI menu using Unix {@code stty} raw mode.
 *
 * <p>Uses {@link TerminalSupport#requireInteractiveTty} so non-TTY pipes and IntelliJ's
 * non-PTY Run Console fail fast with actionable instructions rather than hanging.
 */
public final class MenuGood {

    private MenuGood() {
    }

    public static void main(String[] args) throws Exception {
        TerminalCapabilities caps = TerminalSupport.detect();
        if (!TerminalSupport.requireInteractiveTty(caps, "--target <env>")) {
            System.exit(2);
            return;
        }

        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            System.err.println("Pure `stty` raw mode is Unix/macOS only. Use MenuWithLib (JLine 4) on Windows.");
            System.exit(2);
            return;
        }

        List<String> options = List.of("Development", "Staging", "Production");
        String selected = selectOption("Select target environment (pure stty + ANSI):", options, caps.colorEnabled());
        if (selected == null) {
            System.err.println("Selection cancelled.");
            return;
        }
        System.out.println("Selected target: " + selected);
    }

    /**
     * Builds an inline menu frame shared by both {@link MenuGood} and {@link MenuWithLib}.
     */
    public static String formatMenu(String title, List<String> options, int selected, boolean colorEnabled) {
        StringBuilder sb = new StringBuilder(title).append('\n');
        for (int i = 0; i < options.size(); i++) {
            String item = options.get(i);
            if (i == selected) {
                sb.append("  ").append(Ansi.style("❯ " + item, colorEnabled, CODE_CYAN)).append('\n');
            } else {
                sb.append("    ").append(Ansi.style(item, colorEnabled, CODE_DIM)).append('\n');
            }
        }
        sb.append(Ansi.style("(Use ↑/↓ or j/k to move, Enter to select, Esc/q to cancel)", colorEnabled, CODE_DIM))
                .append('\n');
        return sb.toString();
    }

    private static String selectOption(String title, List<String> options, boolean colorEnabled) throws Exception {
        String originalStty = runStty("-g").trim();
        Thread restoreHook = new Thread(() -> restoreTerminal(originalStty));
        Runtime.getRuntime().addShutdownHook(restoreHook);

        int selected = 0;
        int renderedLines = 0;

        try {
            runStty("-icanon", "-echo", "min", "1");
            System.err.print(Ansi.HIDE_CURSOR);
            renderedLines = render(title, options, selected, renderedLines, colorEnabled);

            InputStream in = System.in;
            while (true) {
                int first = in.read();
                if (first == -1 || first == 3 || first == 'q') { // EOF, Ctrl+C (0x03), 'q'
                    return null;
                }
                if (first == '\r' || first == '\n') {
                    return options.get(selected);
                }
                if (first == 'k') {
                    selected = (selected - 1 + options.size()) % options.size();
                    renderedLines = render(title, options, selected, renderedLines, colorEnabled);
                    continue;
                }
                if (first == 'j') {
                    selected = (selected + 1) % options.size();
                    renderedLines = render(title, options, selected, renderedLines, colorEnabled);
                    continue;
                }
                if (first == 27) { // ESC
                    if (in.available() == 0) {
                        return null; // Bare Escape key
                    }
                    int next = in.read();
                    if (next == '[' || next == 'O') {
                        int code = in.read();
                        if (code == 'A') { // Up arrow
                            selected = (selected - 1 + options.size()) % options.size();
                            renderedLines = render(title, options, selected, renderedLines, colorEnabled);
                        } else if (code == 'B') { // Down arrow
                            selected = (selected + 1) % options.size();
                            renderedLines = render(title, options, selected, renderedLines, colorEnabled);
                        }
                    }
                }
            }
        } finally {
            if (renderedLines > 0) {
                System.err.print(Ansi.cursorUpAndClear(renderedLines));
            }
            restoreTerminal(originalStty);
            try {
                Runtime.getRuntime().removeShutdownHook(restoreHook);
            } catch (IllegalStateException ignored) {
                // JVM shutting down
            }
        }
    }

    private static int render(
            String title, List<String> options, int selected, int previousLines, boolean colorEnabled) {
        if (previousLines > 0) {
            System.err.print(Ansi.cursorUpAndClear(previousLines));
        }
        System.err.print(formatMenu(title, options, selected, colorEnabled));
        System.err.flush();
        return options.size() + 2;
    }

    private static void restoreTerminal(String originalStty) {
        System.err.print(Ansi.SHOW_CURSOR);
        System.err.flush();
        try {
            if (originalStty != null && !originalStty.isEmpty()) {
                runStty(originalStty);
            } else {
                runStty("sane");
            }
        } catch (Exception ignored) {
            // Best-effort cleanup
        }
    }

    private static String runStty(String... flags) throws IOException, InterruptedException {
        String[] cmd = new String[flags.length + 1];
        cmd[0] = "stty";
        System.arraycopy(flags, 0, cmd, 1, flags.length);
        Process process = new ProcessBuilder(cmd)
                .redirectInput(ProcessBuilder.Redirect.INHERIT)
                .start();
        byte[] out = process.getInputStream().readAllBytes();
        process.waitFor();
        return new String(out);
    }
}
