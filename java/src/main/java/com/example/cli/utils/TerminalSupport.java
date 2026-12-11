package com.example.cli.utils;

import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.Map;

/**
 * Centralized terminal capability detection (TTY vs. IDE ANSI console, colors, width).
 *
 * <p>Distinguishes between:
 * <ul>
 *   <li>{@code nativeTty}: real OS pseudo-terminal ({@code System.console() != null}), required for raw-mode keyboard input.</li>
 *   <li>{@code ideAnsiConsole}: IDE Run Console (e.g., IntelliJ IDEA with {@code idea_rt.jar}) which renders ANSI output
 *       even when {@code stdin}/{@code stdout} are piped without a PTY.</li>
 * </ul>
 */
public final class TerminalSupport {

    private static final int DEFAULT_WIDTH = 80;

    public record TerminalCapabilities(
            boolean nativeTty,
            boolean ideAnsiConsole,
            boolean colorEnabled,
            int width) {

        /**
         * Returns {@code true} when animated/colored ANSI output (progress bars, SGR colors) is supported.
         */
        public boolean supportsAnsiOutput() {
            return nativeTty || ideAnsiConsole;
        }
    }

    private TerminalSupport() {
    }

    public static TerminalCapabilities detect() {
        Map<String, String> env = System.getenv();
        boolean nativeTty = System.console() != null;
        boolean ideConsole = isIdeAnsiConsole(
                ManagementFactory.getRuntimeMXBean().getInputArguments(),
                System.getProperty("java.class.path", ""),
                env);
        boolean colorEnabled = shouldUseColor(env, nativeTty, ideConsole);
        int width = detectWidth(env);
        return new TerminalCapabilities(nativeTty, ideConsole, colorEnabled, width);
    }

    public static boolean isIdeAnsiConsole(List<String> jvmArgs, String classPath, Map<String, String> env) {
        if (jvmArgs != null && jvmArgs.stream().anyMatch(arg -> arg.contains("idea_rt.jar"))) {
            return true;
        }
        if (classPath != null && classPath.contains("idea_rt.jar")) {
            return true;
        }
        String emulator = env != null ? env.get("TERMINAL_EMULATOR") : null;
        return emulator != null && emulator.contains("JetBrains");
    }

    public static boolean shouldUseColor(Map<String, String> env, boolean nativeTty, boolean ideAnsiConsole) {
        String noColor = env.get("NO_COLOR");
        if (noColor != null && !noColor.isEmpty()) {
            return false;
        }
        String forceColor = env.get("FORCE_COLOR");
        if (forceColor != null && !forceColor.isEmpty() && !"0".equals(forceColor)) {
            return true;
        }
        if (!nativeTty && !ideAnsiConsole) {
            return false;
        }
        return !"dumb".equals(env.get("TERM"));
    }

    public static int detectWidth(Map<String, String> env) {
        if (env == null) {
            return DEFAULT_WIDTH;
        }
        String cols = env.get("COLUMNS");
        if (cols != null) {
            try {
                int parsed = Integer.parseInt(cols.trim());
                if (parsed > 0) {
                    return parsed;
                }
            } catch (NumberFormatException ignored) {
                // fallback below
            }
        }
        return DEFAULT_WIDTH;
    }

    /**
     * Checks whether a real interactive TTY is available for raw-mode keyboard navigation.
     * Prints a tailored error to {@code System.err} when unavailable.
     */
    public static boolean requireInteractiveTty(TerminalCapabilities caps, String fallbackFlagHint) {
        if (caps.nativeTty()) {
            return true;
        }
        if (caps.ideAnsiConsole()) {
            System.err.printf(
                    "IntelliJ Run Console uses piped stdin without a PTY, so raw-mode keyboard navigation cannot read arrow keys.%n"
                            + "Run in IntelliJ's integrated Terminal tab (or a Shell Script Run Configuration with 'Execute in the terminal' checked), or pass %s.%n",
                    fallbackFlagHint);
        } else {
            System.err.printf("Interactive menu requires a TTY. Pass %s in non-interactive mode.%n", fallbackFlagHint);
        }
        return false;
    }
}
