package com.example.cli.colors;

import com.example.cli.utils.TerminalSupport;
import com.example.cli.utils.TerminalSupport.TerminalCapabilities;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;

/**
 * ✅ GOOD (with library): Using JLine 4 {@link AttributedStringBuilder} & {@link AttributedStyle}.
 *
 * JLine adapts ANSI escape sequences to the detected terminal capabilities automatically.
 * When launched inside an IDE Run Console without a native PTY (e.g. IntelliJ IDEA),
 * JLine falls back to {@code dumb}; {@link TerminalSupport} detects that case so ANSI colors
 * still render cleanly while honoring {@code NO_COLOR}.
 */
public final class ColorsWithLib {

    private ColorsWithLib() {
    }

    private static String render(AttributedString attributed, Terminal terminal, TerminalCapabilities caps) {
        if (!caps.colorEnabled()) {
            return attributed.toString();
        }
        if (caps.ideAnsiConsole() && Terminal.TYPE_DUMB.equals(terminal.getType())) {
            return attributed.toAnsi();
        }
        return attributed.toAnsi(terminal);
    }

    public static void main(String[] args) throws Exception {
        TerminalCapabilities caps = TerminalSupport.detect();

        try (Terminal terminal = TerminalBuilder.builder().system(true).build()) {
            AttributedString singleLineMix = new AttributedStringBuilder()
                    .style(AttributedStyle.DEFAULT.bold().foreground(AttributedStyle.GREEN))
                    .append("✔ Build succeeded")
                    .style(AttributedStyle.DEFAULT)
                    .append(" — styled safely via JLine 4 (")
                    .style(AttributedStyle.DEFAULT.foreground(39))
                    .append("256-color sky blue")
                    .style(AttributedStyle.DEFAULT)
                    .append(")")
                    .toAttributedString();

            AttributedString structuredLog = new AttributedStringBuilder()
                    .style(AttributedStyle.DEFAULT.faint())
                    .append("[17:08:42]")
                    .style(AttributedStyle.DEFAULT)
                    .append(" ")
                    .style(AttributedStyle.DEFAULT.bold().foreground(AttributedStyle.CYAN))
                    .append("POST")
                    .style(AttributedStyle.DEFAULT)
                    .append(" /api/v1/deploy ")
                    .style(AttributedStyle.DEFAULT.bold().foreground(AttributedStyle.GREEN))
                    .append("201 Created")
                    .style(AttributedStyle.DEFAULT)
                    .append(" ")
                    .style(AttributedStyle.DEFAULT.foreground(AttributedStyle.YELLOW))
                    .append("(42ms)")
                    .style(AttributedStyle.DEFAULT)
                    .toAttributedString();

            AttributedString badgeSummary = new AttributedStringBuilder()
                    .style(AttributedStyle.DEFAULT.bold().foreground(AttributedStyle.BLACK).background(AttributedStyle.GREEN))
                    .append(" PASS ")
                    .style(AttributedStyle.DEFAULT.faint())
                    .append(" • ")
                    .style(AttributedStyle.DEFAULT.foreground(AttributedStyle.GREEN))
                    .append("12 passed")
                    .style(AttributedStyle.DEFAULT.faint())
                    .append(" • ")
                    .style(AttributedStyle.DEFAULT.foreground(AttributedStyle.YELLOW))
                    .append("2 warnings")
                    .style(AttributedStyle.DEFAULT.faint())
                    .append(" • ")
                    .style(AttributedStyle.DEFAULT.foreground(AttributedStyle.RED))
                    .append("0 failed")
                    .style(AttributedStyle.DEFAULT.faint())
                    .append(" • ")
                    .style(AttributedStyle.DEFAULT.foreground(255, 122, 89))
                    .append("v2.4.0")
                    .style(AttributedStyle.DEFAULT)
                    .toAttributedString();

            terminal.writer().println("=== Color Example with JLine 4 ===");
            terminal.writer().println(render(singleLineMix, terminal, caps));
            terminal.writer().println("Multi-color single line (structured log): " + render(structuredLog, terminal, caps));
            terminal.writer().println("Multi-color single line (build summary):  " + render(badgeSummary, terminal, caps));
            terminal.flush();
        }
    }
}
