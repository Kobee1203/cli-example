package com.example.cli.utils;

import com.example.cli.utils.TerminalSupport.TerminalCapabilities;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TerminalSupportTest {

    @Test
    void shouldDisableColorWhenNoColorIsSetEvenOnTtyOrIde() {
        assertFalse(TerminalSupport.shouldUseColor(Map.of("NO_COLOR", "1"), true, false));
        assertFalse(TerminalSupport.shouldUseColor(Map.of("NO_COLOR", "1"), false, true));
    }

    @Test
    void shouldEnableColorWhenForceColorIsSetWithoutTty() {
        assertTrue(TerminalSupport.shouldUseColor(Map.of("FORCE_COLOR", "1"), false, false));
        assertFalse(TerminalSupport.shouldUseColor(Map.of("FORCE_COLOR", "0"), false, false));
    }

    @Test
    void shouldDisableColorWhenNotTtyNorIdeOrWhenTermIsDumb() {
        assertFalse(TerminalSupport.shouldUseColor(Map.of(), false, false));
        assertFalse(TerminalSupport.shouldUseColor(Map.of("TERM", "dumb"), true, false));
        assertFalse(TerminalSupport.shouldUseColor(Map.of("TERM", "dumb"), false, true));
    }

    @Test
    void shouldDetectIntelliJRunConsoleAndJetBrainsTerminal() {
        assertTrue(TerminalSupport.isIdeAnsiConsole(
                List.of("-javaagent:/Applications/IntelliJ IDEA.app/Contents/plugins/java/lib/idea_rt.jar=52376"),
                "",
                Map.of()));
        assertTrue(TerminalSupport.isIdeAnsiConsole(List.of(), "", Map.of("TERMINAL_EMULATOR", "JetBrains-JediTerm")));
        assertFalse(TerminalSupport.isIdeAnsiConsole(List.of("-Xmx512m"), "app.jar", Map.of()));
        assertTrue(TerminalSupport.shouldUseColor(Map.of(), false, true));
    }

    @Test
    void shouldDetectTerminalWidthSafely() {
        assertEquals(120, TerminalSupport.detectWidth(Map.of("COLUMNS", "120")));
        assertEquals(80, TerminalSupport.detectWidth(Map.of("COLUMNS", "invalid")));
        assertEquals(80, TerminalSupport.detectWidth(Map.of()));
    }

    @Test
    void shouldReportAnsiOutputSupportForTtyOrIdeConsole() {
        assertTrue(new TerminalCapabilities(true, false, true, 80).supportsAnsiOutput());
        assertTrue(new TerminalCapabilities(false, true, true, 80).supportsAnsiOutput());
        assertFalse(new TerminalCapabilities(false, false, false, 80).supportsAnsiOutput());
    }
}
