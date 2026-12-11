package com.example.cli.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmojiTest {

    @Test
    void shouldAppendVariationSelector16OnlyToTextDefaultEmojis() {
        assertEquals("⚠\uFE0F", Emojis.WARNING.value());
        assertEquals("⚙\uFE0F", Emojis.GEAR.value());
        assertEquals("⏱\uFE0F", Emojis.TIMER.value());
        assertEquals("🏷\uFE0F", Emojis.LABEL.value());

        // Naturally emoji-presented glyphs & ZWJ sequences should not receive a redundant U+FE0F
        assertEquals("📦", Emojis.PACKAGE.value());
        assertEquals("🔍", Emojis.SEARCH.value());
        assertEquals("✅", Emojis.CHECK.value());
        assertEquals("👨‍💻", Emojis.DEVELOPER.value());
        assertEquals("✅ Done", Emojis.CHECK.format("Done"));
    }

    @Test
    void shouldBeIdempotentWhenVariantSelectorAlreadyPresent() {
        Emoji alreadyQualified = Emoji.of("⚠\uFE0F");
        assertEquals("⚠\uFE0F", alreadyQualified.value());
    }

    @Test
    void shouldComputeVisualWidthAndPadConsistently() {
        assertEquals(5, Emoji.visualWidth(Ansi.style("Error", true, Ansi.CODE_RED)));
        assertEquals(5, "👨‍💻".length());
        assertEquals(2, Emoji.visualWidth("👨‍💻"));
        assertEquals(4, Emoji.visualWidth(Emoji.padEndVisual(Emojis.WARNING.value(), 4)));
    }

    @Test
    void shouldRejectBlankInput() {
        assertThrows(IllegalArgumentException.class, () -> Emoji.of(""));
    }
}
