package com.example.cli.menu;

import com.example.cli.utils.Ansi;
import com.example.cli.utils.TerminalSupport;
import com.example.cli.utils.TerminalSupport.TerminalCapabilities;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp;
import org.jline.utils.NonBlockingReader;

import java.util.List;

/**
 * ✅ GOOD (with library): Cross-platform interactive menu with JLine 4.
 *
 * JLine handles raw mode portably on macOS, Linux, and Windows (via JNI/FFM in JLine 4),
 * saves/restores terminal attributes cleanly, and provides a {@link NonBlockingReader}
 * with read timeouts for disambiguating bare Esc vs escape sequences.
 */
public final class MenuWithLib {

    private MenuWithLib() {
    }

    public static void main(String[] args) throws Exception {
        TerminalCapabilities caps = TerminalSupport.detect();
        if (!TerminalSupport.requireInteractiveTty(caps, "--target <env>")) {
            System.exit(2);
            return;
        }

        List<String> options = List.of("Development", "Staging", "Production");

        try (Terminal terminal = TerminalBuilder.builder().system(true).build()) {
            if (Terminal.TYPE_DUMB.equals(terminal.getType()) || Terminal.TYPE_DUMB_COLOR.equals(terminal.getType())) {
                System.err.println("JLine attached to a dumb terminal without raw-mode support. Pass --target <env>.");
                System.exit(2);
                return;
            }
            String choice = selectOption(terminal, "Select target environment (JLine 4):", options, caps.colorEnabled());
            if (choice == null) {
                System.err.println("Selection cancelled.");
                return;
            }
            System.out.println("Selected target: " + choice);
        }
    }

    private static String selectOption(
            Terminal terminal, String title, List<String> options, boolean colorEnabled) throws Exception {
        Attributes originalAttributes = terminal.enterRawMode();
        NonBlockingReader reader = terminal.reader();
        int selected = 0;
        int renderedLines = 0;

        terminal.puts(InfoCmp.Capability.cursor_invisible);
        terminal.flush();

        try {
            renderedLines = render(terminal, title, options, selected, renderedLines, colorEnabled);
            while (true) {
                int ch = reader.read();
                if (ch == -1 || ch == 3 || ch == 'q') {
                    return null;
                }
                if (ch == '\r' || ch == '\n') {
                    return options.get(selected);
                }
                if (ch == 'k') {
                    selected = (selected - 1 + options.size()) % options.size();
                    renderedLines = render(terminal, title, options, selected, renderedLines, colorEnabled);
                    continue;
                }
                if (ch == 'j') {
                    selected = (selected + 1) % options.size();
                    renderedLines = render(terminal, title, options, selected, renderedLines, colorEnabled);
                    continue;
                }
                if (ch == 27) {
                    // Timeout-based peek distinguishes bare Esc from \x1b[A arrow sequences
                    int next = reader.read(50L);
                    if (next == NonBlockingReader.READ_EXPIRED || next == -1) {
                        return null;
                    }
                    if (next == '[' || next == 'O') {
                        int arrow = reader.read(50L);
                        if (arrow == 'A') {
                            selected = (selected - 1 + options.size()) % options.size();
                            renderedLines = render(terminal, title, options, selected, renderedLines, colorEnabled);
                        } else if (arrow == 'B') {
                            selected = (selected + 1) % options.size();
                            renderedLines = render(terminal, title, options, selected, renderedLines, colorEnabled);
                        }
                    }
                }
            }
        } finally {
            if (renderedLines > 0) {
                terminal.writer().print(Ansi.cursorUpAndClear(renderedLines));
            }
            terminal.puts(InfoCmp.Capability.cursor_normal);
            terminal.setAttributes(originalAttributes);
            terminal.flush();
        }
    }

    private static int render(
            Terminal terminal,
            String title,
            List<String> options,
            int selected,
            int previousLines,
            boolean colorEnabled) {
        if (previousLines > 0) {
            terminal.writer().print(Ansi.cursorUpAndClear(previousLines));
        }
        terminal.writer().print(MenuGood.formatMenu(title, options, selected, colorEnabled));
        terminal.flush();
        return options.size() + 2;
    }
}
