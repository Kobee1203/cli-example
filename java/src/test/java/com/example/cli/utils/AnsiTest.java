package com.example.cli.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnsiTest {

    @Test
    void shouldBuildCsiAndSgrSequencesFromSimpleCodes() {
        assertEquals("\u001B[2K", Ansi.csi("2K"));
        assertEquals("\u001B[32m", Ansi.sgr(Ansi.CODE_GREEN));
        assertEquals("\u001B[1;36m", Ansi.sgr(Ansi.CODE_BOLD, Ansi.CODE_CYAN));
        assertEquals("", Ansi.sgr());
    }

    @Test
    void shouldBuild256AndTrueColorSequences() {
        assertEquals("38;5;39", Ansi.fg256Code(39));
        assertEquals("\u001B[38;5;39m", Ansi.fg256(39));
        assertEquals("38;2;255;122;89", Ansi.fgRgbCode(255, 122, 89));
        assertEquals("\u001B[38;2;255;122;89m", Ansi.fgRgb(255, 122, 89));
        assertEquals("48;5;236", Ansi.bg256Code(236));
        assertEquals("48;2;10;20;30", Ansi.bgRgbCode(10, 20, 30));
    }

    @Test
    void shouldStyleWithResetOnlyWhenEnabled() {
        assertEquals("\u001B[32mok\u001B[0m", Ansi.style("ok", true, Ansi.CODE_GREEN));
        assertEquals("ok", Ansi.style("ok", false, Ansi.CODE_GREEN));
        assertEquals("ok", Ansi.style("ok", true));
    }

    @Test
    void shouldBuildCursorUpAndClearSequence() {
        assertEquals("\u001B[4A\r\u001B[J", Ansi.cursorUpAndClear(4));
        assertEquals("", Ansi.cursorUpAndClear(0));
    }

    @Test
    void shouldStripAnsiSequences() {
        assertEquals("Error", Ansi.stripAnsi(Ansi.style("Error", true, Ansi.CODE_RED)));
        assertEquals("", Ansi.stripAnsi(null));
    }
}
