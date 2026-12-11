import { SGR, fg256Code, fgRgbCode, style } from "../utils/ansi.js";
import { detectTerminalCapabilities, isDirectRun } from "../utils/terminal.js";

/**
 * ✅ GOOD: Pure ANSI color handling using shared `utils/ansi` and `utils/terminal`.
 */

export function formatMultiColorLogLine(enabled: boolean): string {
  return [
    style("[17:08:42]", enabled, SGR.dim),
    style("POST", enabled, SGR.bold, SGR.cyan),
    style("/api/v1/deploy", enabled, SGR.defaultFg),
    style("201 Created", enabled, SGR.bold, SGR.green),
    style("(42ms)", enabled, SGR.yellow),
  ].join(" ");
}

export function formatMultiColorSummaryLine(enabled: boolean): string {
  const dot = style("•", enabled, SGR.dim);
  return [
    style(" PASS ", enabled, SGR.bold, SGR.black, SGR.bgGreen),
    dot,
    style("12 passed", enabled, SGR.green),
    dot,
    style("2 warnings", enabled, SGR.yellow),
    dot,
    style("0 failed", enabled, SGR.red),
    dot,
    style("v2.4.0", enabled, fgRgbCode(255, 122, 89)),
  ].join(" ");
}

export function runDemo(): void {
  const { colorEnabled } = detectTerminalCapabilities(process.stdout);

  console.log(`=== GOOD Color Example (ANSI enabled: ${colorEnabled}) ===`);
  console.log(style("✔ Build succeeded (16-color green + reset)", colorEnabled, SGR.bold, SGR.green));
  console.log(style("⚠ Deprecated option (16-color yellow)", colorEnabled, SGR.yellow));
  console.log(style("✖ Connection refused (16-color red)", colorEnabled, SGR.red));
  console.log(
    style(
      "Adaptive text using terminal default foreground (works on light & dark themes)",
      colorEnabled,
      SGR.defaultFg,
    ),
  );
  console.log(style("256-color palette (38;5;39 — vivid sky blue)", colorEnabled, fg256Code(39)));
  console.log(style("24-bit TrueColor (38;2;255;122;89 — coral)", colorEnabled, fgRgbCode(255, 122, 89)));
  console.log(`Multi-color single line (structured log): ${formatMultiColorLogLine(colorEnabled)}`);
  console.log(`Multi-color single line (build summary):  ${formatMultiColorSummaryLine(colorEnabled)}`);
  console.log("Plain line immediately after: zero color bleed.");
}

if (isDirectRun(import.meta.url)) {
  runDemo();
}
