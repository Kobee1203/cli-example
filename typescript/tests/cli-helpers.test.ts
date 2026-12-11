import { describe, expect, it } from "vitest";
import { formatMultiColorLogLine, formatMultiColorSummaryLine } from "../src/colors/good.js";
import { renderBar } from "../src/progress/good.js";
import {
  RESET,
  RESET_LINE,
  SGR,
  csi,
  cursorUpAndClear,
  fg256,
  fg256Code,
  fgRgb,
  fgRgbCode,
  sgr,
  stripAnsi,
  style,
} from "../src/utils/ansi.js";
import { Emoji, Emojis, VS16, formatEmojiMessage, padEndVisual, visualWidth } from "../src/utils/emoji.js";
import { resolveColorSupport } from "../src/utils/terminal.js";

describe("ANSI builder utilities", () => {
  it("builds CSI and SGR sequences from simple codes", () => {
    expect(csi("2K")).toBe("\x1b[2K");
    expect(sgr(SGR.green)).toBe("\x1b[32m");
    expect(sgr(SGR.bold, SGR.cyan)).toBe("\x1b[1;36m");
    expect(sgr()).toBe("");
    expect(cursorUpAndClear(3)).toBe("\x1b[3A\r\x1b[J");
  });

  it("builds 256-color and TrueColor sequences", () => {
    expect(fg256Code(39)).toBe("38;5;39");
    expect(fg256(39)).toBe("\x1b[38;5;39m");
    expect(fgRgbCode(255, 122, 89)).toBe("38;2;255;122;89");
    expect(fgRgb(255, 122, 89)).toBe("\x1b[38;2;255;122;89m");
  });

  it("always appends ANSI reset when enabled", () => {
    expect(style("hello", true, SGR.blue)).toBe(`\x1b[34mhello${RESET}`);
    expect(style("hello", false, SGR.blue)).toBe("hello");
    expect(style("hello", true)).toBe("hello");
  });
});

describe("Terminal support & Colors", () => {
  it("disables color when NO_COLOR is set even on a TTY", () => {
    expect(resolveColorSupport({ NO_COLOR: "1" }, true)).toBe(false);
  });

  it("enables color when FORCE_COLOR is set even when not a TTY", () => {
    expect(resolveColorSupport({ FORCE_COLOR: "1" }, false)).toBe(true);
    expect(resolveColorSupport({ FORCE_COLOR: "0" }, false)).toBe(false);
  });

  it("disables color on non-TTY or TERM=dumb", () => {
    expect(resolveColorSupport({}, false)).toBe(false);
    expect(resolveColorSupport({ TERM: "dumb" }, true)).toBe(false);
  });

  it("enables color on standard TTY without NO_COLOR", () => {
    expect(resolveColorSupport({ TERM: "xterm-256color" }, true)).toBe(true);
  });

  it("formats multi-color single lines cleanly with and without ANSI", () => {
    const logColored = formatMultiColorLogLine(true);
    expect(logColored).toContain(sgr(SGR.bold, SGR.cyan));
    expect(logColored).toContain(sgr(SGR.yellow));
    expect(logColored.endsWith(RESET)).toBe(true);

    const summaryColored = formatMultiColorSummaryLine(true);
    expect(summaryColored).toContain(sgr(SGR.bold, SGR.black, SGR.bgGreen));
    expect(summaryColored).toContain(sgr(SGR.red));

    const summaryPlain = formatMultiColorSummaryLine(false);
    expect(summaryPlain).not.toContain("\x1b[");
    expect(summaryPlain).toContain("PASS");
    expect(summaryPlain).toContain("12 passed");
  });
});

describe("Emoji & Unicode width", () => {
  it("appends U+FE0F only to text-default emojis", () => {
    expect(Emojis.WARNING.value()).toBe(`⚠${VS16}`);
    expect(Emojis.GEAR.value()).toBe(`⚙${VS16}`);
    expect(Emojis.TIMER.value()).toBe(`⏱${VS16}`);
    expect(Emojis.LABEL.value()).toBe(`🏷${VS16}`);

    expect(Emojis.PACKAGE.value()).toBe("📦");
    expect(Emojis.SEARCH.value()).toBe("🔍");
    expect(Emojis.CHECK.value()).toBe("✅");
    expect(Emojis.DEVELOPER.value()).toBe("👨‍💻");
    expect(formatEmojiMessage(Emojis.CHECK, "Done")).toBe("✅ Done");
  });

  it("is idempotent when U+FE0F is already present", () => {
    const alreadyQualified = Emoji.of(`⚠${VS16}`);
    expect(alreadyQualified.value()).toBe(`⚠${VS16}`);
  });

  it("computes visual width ignoring ANSI codes and handling ZWJ emojis", () => {
    expect(stripAnsi("\x1b[31mError\x1b[0m")).toBe("Error");
    expect(visualWidth("\x1b[31mError\x1b[0m")).toBe(5);
    expect("👨‍💻".length).toBe(5);
    expect(visualWidth("👨‍💻")).toBe(2);
    expect(visualWidth(padEndVisual(Emojis.WARNING.value(), 4))).toBe(4);
  });
});

describe("Progress bar renderer", () => {
  it("starts with full-line reset and ends with a trailing space", () => {
    const line = renderBar({
      current: 5,
      total: 10,
      task: "Compiling",
      terminalWidth: 100,
      colorEnabled: false,
    });
    expect(line.startsWith(RESET_LINE)).toBe(true);
    expect(line.endsWith(" ")).toBe(true);
    expect(line).toContain("50% (5/10)");
    expect(line).toContain("Compiling");
  });

  it("truncates long task names so the line does not wrap", () => {
    const longTask = "x".repeat(200);
    const line = renderBar({
      current: 1,
      total: 4,
      task: longTask,
      terminalWidth: 60,
      colorEnabled: false,
    });
    const visibleLength = line.slice(RESET_LINE.length).length;
    expect(visibleLength).toBeLessThanOrEqual(60);
    expect(line).toContain("…");
  });
});
