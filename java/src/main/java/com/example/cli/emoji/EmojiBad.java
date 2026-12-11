package com.example.cli.emoji;

import java.util.List;

/**
 * ❌ BAD: Emoji rendering & Unicode length pitfalls in Java.
 *
 * Pitfalls demonstrated:
 * 1. Some emojis lack Variation Selector-16 (U+FE0F) by default (⚠, ⚙, ⏱, 🏷) while others already
 *    default to emoji presentation (📦, 🔍, ✅, 👨‍💻). Across terminals and IDE/Maven logs,
 *    text-default glyphs can collide with the following text or shift column alignment.
 * 2. String.length() counts UTF-16 code units, not visual columns ("👨‍💻".length() == 5).
 */
public final class EmojiBad {

    private record Row(String icon, String label) {
    }

    private EmojiBad() {
    }

    public static void main(String[] args) {
        List<Row> rows = List.of(
                new Row("⚠", "Warning without U+FE0F (text can stick to icon)"),
                new Row("⚙", "Gear without U+FE0F (text presentation)"),
                new Row("⏱", "Stopwatch without U+FE0F"),
                new Row("🏷", "Label without U+FE0F"),
                new Row("📦", "Package (naturally emoji presentation)"),
                new Row("🔍", "Search (naturally emoji presentation)"),
                new Row("✅", "Check mark (naturally emoji presentation)"),
                new Row("👨‍💻", "ZWJ developer emoji")
        );

        System.out.println("=== BAD Emoji Example (Java) ===");
        for (Row row : rows) {
            System.out.printf("%-4s| %s (String.length=%d)%n", row.icon(), row.label(), row.icon().length());
        }
    }
}
