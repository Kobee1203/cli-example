package com.example.cli.colors;

import com.example.cli.utils.Ansi;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColorsGoodTest {

    @Test
    void shouldFormatMultiColorLogAndSummaryLinesWithAndWithoutAnsi() {
        String coloredLog = ColorsGood.formatLogLine(true);
        assertTrue(coloredLog.contains(Ansi.sgr(Ansi.CODE_BOLD, Ansi.CODE_CYAN)));
        assertTrue(coloredLog.contains(Ansi.RESET));

        String plainLog = ColorsGood.formatLogLine(false);
        assertFalse(plainLog.contains("\u001B["));
        assertTrue(plainLog.contains("POST"));

        String coloredSummary = ColorsGood.formatSummaryLine(true);
        assertTrue(coloredSummary.contains(Ansi.sgr(Ansi.CODE_BOLD, Ansi.CODE_BLACK, Ansi.CODE_BG_GREEN)));
        assertTrue(coloredSummary.contains(Ansi.sgr(Ansi.CODE_YELLOW)));
        assertTrue(coloredSummary.contains(Ansi.RESET));

        String plainSummary = ColorsGood.formatSummaryLine(false);
        assertFalse(plainSummary.contains("\u001B["));
        assertTrue(plainSummary.contains("PASS"));
        assertTrue(plainSummary.contains("12 passed"));
    }
}
