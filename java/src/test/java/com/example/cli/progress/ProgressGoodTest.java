package com.example.cli.progress;

import com.example.cli.utils.Ansi;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressGoodTest {

    @Test
    void shouldIncludeFullLineResetAndTrailingSpace() {
        String line = ProgressGood.renderBar(5, 10, "Compiling", 100, 32, false, false);
        assertTrue(line.startsWith(Ansi.RESET_LINE));
        assertTrue(line.endsWith(" "));
        assertTrue(line.contains("50% (5/10)"));
        assertTrue(line.contains("Compiling"));
    }

    @Test
    void shouldTruncateLongTaskNamesToTerminalWidth() {
        String longTask = "a".repeat(200);
        String line = ProgressGood.renderBar(2, 4, longTask, 60, 32, false, false);
        String visible = line.substring(Ansi.RESET_LINE.length());
        assertTrue(visible.length() <= 60, "Visible length was " + visible.length());
        assertTrue(visible.contains("…"));
    }

    @Test
    void shouldOmitColorCodesWhenDisabled() {
        String line = ProgressGood.renderBar(1, 2, "Task", 80, 32, false, false);
        String afterReset = line.substring(Ansi.RESET_LINE.length());
        assertFalse(afterReset.contains("\u001B["));
    }
}
