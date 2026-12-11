package com.example.cli.colors;

import com.example.cli.utils.Ansi;
import com.example.cli.utils.TerminalSupport;
import com.example.cli.utils.TerminalSupport.TerminalCapabilities;

import static com.example.cli.utils.Ansi.CODE_BG_GREEN;
import static com.example.cli.utils.Ansi.CODE_BLACK;
import static com.example.cli.utils.Ansi.CODE_BOLD;
import static com.example.cli.utils.Ansi.CODE_CYAN;
import static com.example.cli.utils.Ansi.CODE_DEFAULT_FG;
import static com.example.cli.utils.Ansi.CODE_DIM;
import static com.example.cli.utils.Ansi.CODE_GREEN;
import static com.example.cli.utils.Ansi.CODE_RED;
import static com.example.cli.utils.Ansi.CODE_YELLOW;

/**
 * ✅ GOOD: Pure ANSI color management in Java using {@link Ansi} and {@link TerminalSupport}.
 */
public final class ColorsGood {

    private ColorsGood() {
    }

    public static String formatLogLine(boolean enabled) {
        return String.join(" ",
                Ansi.style("[17:08:42]", enabled, CODE_DIM),
                Ansi.style("POST", enabled, CODE_BOLD, CODE_CYAN),
                Ansi.style("/api/v1/deploy", enabled, CODE_DEFAULT_FG),
                Ansi.style("201 Created", enabled, CODE_BOLD, CODE_GREEN),
                Ansi.style("(42ms)", enabled, CODE_YELLOW));
    }

    public static String formatSummaryLine(boolean enabled) {
        String dot = Ansi.style("•", enabled, CODE_DIM);
        return String.join(" ",
                Ansi.style(" PASS ", enabled, CODE_BOLD, CODE_BLACK, CODE_BG_GREEN),
                dot,
                Ansi.style("12 passed", enabled, CODE_GREEN),
                dot,
                Ansi.style("2 warnings", enabled, CODE_YELLOW),
                dot,
                Ansi.style("0 failed", enabled, CODE_RED),
                dot,
                Ansi.style("v2.4.0", enabled, Ansi.fgRgbCode(255, 122, 89)));
    }

    public static void main(String[] args) {
        TerminalCapabilities caps = TerminalSupport.detect();
        boolean enabled = caps.colorEnabled();

        System.out.printf("=== GOOD Color Example (Java, ANSI enabled=%s, tty=%s, ideConsole=%s) ===%n",
                enabled, caps.nativeTty(), caps.ideAnsiConsole());
        System.out.println(Ansi.style("✔ Build succeeded (16-color green + reset)", enabled, CODE_BOLD, CODE_GREEN));
        System.out.println(Ansi.style("⚠ Deprecated option (16-color yellow)", enabled, CODE_YELLOW));
        System.out.println(Ansi.style("✖ Connection refused (16-color red)", enabled, CODE_RED));
        System.out.println(Ansi.style("Adaptive text using terminal default foreground", enabled, CODE_DEFAULT_FG));
        System.out.println(Ansi.style("256-color palette (38;5;39 — sky blue)", enabled, Ansi.fg256Code(39)));
        System.out.println(Ansi.style("24-bit TrueColor (38;2;255;122;89 — coral)", enabled, Ansi.fgRgbCode(255, 122, 89)));
        System.out.println("Multi-color single line (structured log): " + formatLogLine(enabled));
        System.out.println("Multi-color single line (build summary):  " + formatSummaryLine(enabled));
        System.out.println("Plain line immediately after: zero color bleed.");
    }
}
