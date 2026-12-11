package com.example.cli.utils;

import java.util.regex.Pattern;

/**
 * Reusable ANSI escape-sequence builders and constants (CSI & SGR).
 *
 * <p>Avoids scattering raw {@code "\u001B["} strings across CLI components and guarantees
 * clean resets after every styled segment.
 */
public final class Ansi {

    public static final String ESC = "\u001B[";
    private static final Pattern ANSI_PATTERN = Pattern.compile("\\u001B\\[[0-9;?]*[A-Za-z]");

    // SGR parameter codes (Select Graphic Rendition)
    public static final String CODE_RESET = "0";
    public static final String CODE_BOLD = "1";
    public static final String CODE_DIM = "2";
    public static final String CODE_BLACK = "30";
    public static final String CODE_RED = "31";
    public static final String CODE_GREEN = "32";
    public static final String CODE_YELLOW = "33";
    public static final String CODE_BLUE = "34";
    public static final String CODE_CYAN = "36";
    public static final String CODE_DEFAULT_FG = "39";
    public static final String CODE_BG_GREEN = "42";

    // Ready-to-use escape sequences
    public static final String RESET = sgr(CODE_RESET);
    public static final String SET_DEFAULT_COLOR = sgr(CODE_RESET, CODE_DEFAULT_FG);
    public static final String RESET_LINE = "\r" + csi("2K");
    public static final String HIDE_CURSOR = csi("?25l");
    public static final String SHOW_CURSOR = csi("?25h");

    private Ansi() {
    }

    /**
     * Builds any CSI (Control Sequence Introducer) sequence: {@code "\u001B[" + sequence}.
     */
    public static String csi(String sequence) {
        return ESC + sequence;
    }

    /**
     * Builds an SGR (Select Graphic Rendition) sequence from one or more codes:
     * {@code "\u001B[" + String.join(";", codes) + "m"}.
     */
    public static String sgr(String... codes) {
        if (codes.length == 0) {
            return "";
        }
        return ESC + String.join(";", codes) + "m";
    }

    public static String fg256Code(int index) {
        return "38;5;" + index;
    }

    public static String fgRgbCode(int r, int g, int b) {
        return "38;2;" + r + ";" + g + ";" + b;
    }

    public static String bg256Code(int index) {
        return "48;5;" + index;
    }

    public static String bgRgbCode(int r, int g, int b) {
        return "48;2;" + r + ";" + g + ";" + b;
    }

    public static String fg256(int index) {
        return sgr(fg256Code(index));
    }

    public static String fgRgb(int r, int g, int b) {
        return sgr(fgRgbCode(r, g, b));
    }

    /**
     * Wraps {@code text} with the given SGR codes and resets back to default attributes.
     */
    public static String style(String text, boolean enabled, String... codes) {
        if (!enabled || codes.length == 0) {
            return text;
        }
        return sgr(codes) + text + RESET;
    }

    /**
     * Moves the cursor up {@code lines} rows, returns to column 0, and clears to end of screen.
     */
    public static String cursorUpAndClear(int lines) {
        if (lines <= 0) {
            return "";
        }
        return csi(lines + "A") + "\r" + csi("J");
    }

    /**
     * Strips ANSI CSI sequences from {@code text}.
     */
    public static String stripAnsi(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return ANSI_PATTERN.matcher(text).replaceAll("");
    }
}
