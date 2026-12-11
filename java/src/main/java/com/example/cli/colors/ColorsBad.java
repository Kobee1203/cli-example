package com.example.cli.colors;

/**
 * ❌ BAD: Common color pitfalls in a Java CLI.
 *
 * Pitfalls demonstrated:
 * 1. Missing reset sequence (\u001B[0m) causes color bleeding across lines and into the shell prompt.
 * 2. Hardcoded white foreground (\u001B[37m) is unreadable on light terminal themes.
 * 3. Ignores NO_COLOR, TERM=dumb, and non-TTY streams.
 */
public final class ColorsBad {

    private static final String BLUE = "\u001B[34m";
    private static final String WHITE = "\u001B[37m";
    private static final String BG_RED = "\u001B[41m";

    private ColorsBad() {
    }

    public static void main(String[] args) {
        System.out.println("=== BAD Color Example (Java) ===");
        System.out.println(BLUE + "Starting code generation...");
        System.out.println("This plain line is STILL blue because reset was omitted!");
        System.out.println(WHITE + "Hardcoded white foreground (invisible on light themes).");
        System.out.println(BG_RED + "Background leak!");
        System.out.println("Resetting at the very end so your shell survives.\u001B[0m");
    }
}
