package com.example.cli.emoji;

import com.example.cli.utils.Emoji;
import com.example.cli.utils.Emojis;

import java.util.List;

/**
 * ✅ GOOD: Consistent emoji rendering with U+FE0F (only when needed) and visual-width column padding.
 */
public final class EmojiGood {

    private record Row(Emoji emoji, String label) {
    }

    private EmojiGood() {
    }

    public static void main(String[] args) {
        List<Row> rows = List.of(
                new Row(Emojis.WARNING, "Warning with U+FE0F"),
                new Row(Emojis.GEAR, "Gear with U+FE0F"),
                new Row(Emojis.TIMER, "Stopwatch with U+FE0F"),
                new Row(Emojis.LABEL, "Label with U+FE0F"),
                new Row(Emojis.PACKAGE, "Package"),
                new Row(Emojis.SEARCH, "Search"),
                new Row(Emojis.CHECK, "Completed"),
                new Row(Emojis.DEVELOPER, "ZWJ developer (2 visual columns)")
        );

        System.out.println("=== GOOD Emoji & Visual Width Example (Java) ===");
        for (Row row : rows) {
            String cell = Emoji.padEndVisual(row.emoji().value(), 4);
            System.out.printf("%s| %s%n", cell, row.emoji().format(row.label()));
        }
    }
}
