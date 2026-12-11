package com.example.cli.utils;

import java.text.BreakIterator;
import java.util.Locale;
import java.util.Objects;

/**
 * Represents an emoji with smart Variation Selector-16 ({@code U+FE0F}) management
 * and terminal visual-width utilities.
 */
public record Emoji(String rawValue) {

    public static final String VS16 = "\uFE0F";
    public static final String VS15_TEXT = "\uFE0E";
    public static final String ZWJ = "\u200D";

    public Emoji {
        Objects.requireNonNull(rawValue, "rawValue must not be null");
        if (rawValue.isEmpty()) {
            throw new IllegalArgumentException("rawValue must not be empty");
        }
    }

    public static Emoji of(String rawValue) {
        return new Emoji(rawValue);
    }

    /**
     * Appends {@code U+FE0F} only to emojis whose default Unicode presentation is text
     * ({@code !Character.isEmojiPresentation}), avoiding redundant selectors on naturally
     * emoji-presented glyphs or ZWJ sequences.
     */
    public String value() {
        if (rawValue.endsWith(VS16)
                || rawValue.endsWith(VS15_TEXT)
                || rawValue.contains(ZWJ)
                || Character.isEmojiPresentation(rawValue.codePointAt(0))) {
            return rawValue;
        }
        return rawValue + VS16;
    }

    public String format(String message) {
        return value() + " " + message;
    }

    /**
     * Computes approximate terminal display width in columns:
     * strips ANSI codes, iterates grapheme clusters, and counts emojis as 2 columns.
     */
    public static int visualWidth(String text) {
        String clean = Ansi.stripAnsi(text);
        if (clean.isEmpty()) {
            return 0;
        }
        BreakIterator iterator = BreakIterator.getCharacterInstance(Locale.ROOT);
        iterator.setText(clean);
        int width = 0;
        int start = iterator.first();
        for (int end = iterator.next(); end != BreakIterator.DONE; start = end, end = iterator.next()) {
            String cluster = clean.substring(start, end);
            int cp = cluster.codePointAt(0);
            if (Character.isEmoji(cp) || cluster.contains(VS16)) {
                width += 2;
            } else {
                width += 1;
            }
        }
        return width;
    }

    public static String padEndVisual(String text, int targetColumns) {
        int missing = Math.max(0, targetColumns - visualWidth(text));
        return text + " ".repeat(missing);
    }
}
