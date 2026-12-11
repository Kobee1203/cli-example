import { RESET, SGR, bg256Code, bgRgbCode, fgRgbCode, style } from "../utils/ansi.js";
import { detectTerminalCapabilities, isDirectRun } from "../utils/terminal.js";

/**
 * Prints the full color palette of each ANSI color tier, so you can see (and screenshot)
 * what `\x1b[31m`, `\x1b[38;5;<N>m` and `\x1b[38;2;<R>;<G>;<B>m` actually produce.
 *
 *   pnpm colors:palette 16         # 16-color (3-bit/4-bit)
 *   pnpm colors:palette 256        # 256-color
 *   pnpm colors:palette truecolor  # 24-bit TrueColor (sampled)
 */

export type PaletteTier = "16" | "256" | "truecolor";
export const PALETTE_TIERS: readonly PaletteTier[] = ["16", "256", "truecolor"];

type Rgb = readonly [number, number, number];

const BASIC_NAMES = ["black", "red", "green", "yellow", "blue", "magenta", "cyan", "white"] as const;

/** Default xterm RGB values of the 16 basic colors (terminal themes may differ). */
const XTERM_BASIC_RGB: readonly Rgb[] = [
  [0, 0, 0],
  [205, 0, 0],
  [0, 205, 0],
  [205, 205, 0],
  [0, 0, 238],
  [205, 0, 205],
  [0, 205, 205],
  [229, 229, 229],
  [127, 127, 127],
  [255, 0, 0],
  [0, 255, 0],
  [255, 255, 0],
  [92, 92, 255],
  [255, 0, 255],
  [0, 255, 255],
  [255, 255, 255],
];

const CUBE_LEVELS = [0, 95, 135, 175, 215, 255] as const;
const LABEL_ON_LIGHT = SGR.black;
const LABEL_ON_DARK = "97"; // bright white

/** RGB value of an xterm 256-color palette index. */
export function xterm256Rgb(index: number): Rgb {
  if (index < 16) {
    return XTERM_BASIC_RGB[index];
  }
  if (index < 232) {
    const n = index - 16;
    return [CUBE_LEVELS[Math.floor(n / 36)], CUBE_LEVELS[Math.floor(n / 6) % 6], CUBE_LEVELS[n % 6]];
  }
  const gray = 8 + 10 * (index - 232);
  return [gray, gray, gray];
}

export function hslToRgb(h: number, s: number, l: number): Rgb {
  const a = s * Math.min(l, 1 - l);
  const channel = (n: number): number => {
    const k = (n + h / 30) % 12;
    return Math.round(255 * (l - a * Math.max(-1, Math.min(k - 3, 9 - k, 1))));
  };
  return [channel(0), channel(8), channel(4)];
}

/** Picks a readable label color (black or white) for text drawn on the given background. */
function labelColorFor([r, g, b]: Rgb): string {
  const luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b;
  return luminance > 140 ? LABEL_ON_LIGHT : LABEL_ON_DARK;
}

function center(text: string, width: number): string {
  const left = Math.floor((width - text.length) / 2);
  return " ".repeat(left) + text + " ".repeat(width - text.length - left);
}

function chunk<T>(items: readonly T[], size: number): T[][] {
  const rows: T[][] = [];
  for (let i = 0; i < items.length; i += size) {
    rows.push(items.slice(i, i + size));
  }
  return rows;
}

/** One colored cell: a background color code with a centered label in a readable color. */
function cell(label: string, width: number, bgCode: string, rgb: Rgb, enabled: boolean): string {
  return style(center(label, width), enabled, bgCode, labelColorFor(rgb));
}

/**
 * Solid color swatches with their labels printed underneath, in the terminal's default colors.
 *
 * The 16 basic colors are defined by the user's terminal theme, so a label drawn *inside* a swatch
 * could be unreadable on some themes; labels below the swatch always stay readable.
 */
function swatches(
  items: ReadonlyArray<{ bgCode: string; label: string; caption?: string }>,
  width: number,
  gap: string,
  enabled: boolean,
): string[] {
  const block = (bgCode: string): string => style(" ".repeat(width), enabled, bgCode);
  const lines = [0, 1, 2].map(() => items.map((item) => block(item.bgCode)).join(gap));
  lines.push(items.map((item) => center(item.label, width)).join(gap));
  if (items.some((item) => item.caption)) {
    lines.push(items.map((item) => center(item.caption ?? "", width)).join(gap));
  }
  return lines;
}

export function renderPalette16(enabled: boolean): string[] {
  const lines: string[] = ["16 colors (3-bit/4-bit): foreground code / background code", ""];

  const group = (title: string, firstFg: number): void => {
    lines.push(title);
    lines.push(
      ...swatches(
        BASIC_NAMES.map((name, i) => ({
          bgCode: String(firstFg + i + 10),
          label: `${firstFg + i} / ${firstFg + i + 10}`,
          caption: name,
        })),
        10,
        " ",
        enabled,
      ),
      "",
    );
  };

  group("Standard", 30);
  group("Bright", 90);
  return lines;
}

export function renderPalette256(enabled: boolean): string[] {
  const cellWidth = 5;
  const perRow = 18;
  const lines: string[] = [
    "256 colors: \\x1b[38;5;<N>m (foreground) or \\x1b[48;5;<N>m (background)",
    "",
    "0–15: system colors (same as the 16-color tier, defined by your terminal theme)",
    ...swatches(
      Array.from({ length: 16 }, (_, i) => ({ bgCode: bg256Code(i), label: String(i) })),
      5,
      "",
      enabled,
    ),
    "",
  ];

  const grid = (title: string, indexes: number[], size: number): void => {
    lines.push(title);
    for (const row of chunk(indexes, size)) {
      lines.push(row.map((i) => cell(String(i), cellWidth, bg256Code(i), xterm256Rgb(i), enabled)).join(""));
    }
    lines.push("");
  };
  const range = (from: number, to: number): number[] =>
    Array.from({ length: to - from + 1 }, (_, i) => from + i);

  grid("16–231: 6×6×6 color cube (16 + 36·r + 6·g + b)", range(16, 231), perRow);
  grid("232–255: grayscale ramp", range(232, 255), 12);
  return lines;
}

export function renderPaletteTrueColor(enabled: boolean): string[] {
  const width = 90;
  const rows = 12; // each row uses a half block, so it shows 2 lightness steps
  const lines: string[] = [
    "24-bit TrueColor: \\x1b[38;2;<R>;<G>;<B>m (foreground) or \\x1b[48;2;<R>;<G>;<B>m (background)",
    "16,777,216 colors, sampled here: hue (→) × lightness (↓)",
    "",
  ];

  const lightnessAt = (step: number): number => 0.92 - (step / (rows * 2 - 1)) * 0.84;
  for (let y = 0; y < rows; y++) {
    let line = "";
    for (let x = 0; x < width; x++) {
      const hue = (x / width) * 360;
      const top = hslToRgb(hue, 1, lightnessAt(y * 2));
      const bottom = hslToRgb(hue, 1, lightnessAt(y * 2 + 1));
      line += style("▀", enabled, fgRgbCode(...top), bgRgbCode(...bottom));
    }
    lines.push(line);
  }

  lines.push("", "Single-channel ramps (0 → 255): gray, red, green, blue");
  const ramps: Array<(v: number) => Rgb> = [
    (v) => [v, v, v],
    (v) => [v, 0, 0],
    (v) => [0, v, 0],
    (v) => [0, 0, v],
  ];
  for (const ramp of ramps) {
    let line = "";
    for (let x = 0; x < width; x++) {
      line += style(" ", enabled, bgRgbCode(...ramp(Math.round((x / (width - 1)) * 255))));
    }
    lines.push(line);
  }
  return lines;
}

export function renderPalette(tier: PaletteTier, enabled: boolean): string[] {
  switch (tier) {
    case "16":
      return renderPalette16(enabled);
    case "256":
      return renderPalette256(enabled);
    case "truecolor":
      return renderPaletteTrueColor(enabled);
  }
}

export function isPaletteTier(value: string | undefined): value is PaletteTier {
  return PALETTE_TIERS.includes(value as PaletteTier);
}

export function runDemo(argv: string[] = process.argv.slice(2)): void {
  const tier = argv[0];
  if (!isPaletteTier(tier)) {
    process.stderr.write(`Usage: colors:palette <${PALETTE_TIERS.join("|")}>\n`);
    process.exitCode = 2;
    return;
  }

  const { colorEnabled } = detectTerminalCapabilities(process.stdout);
  if (!colorEnabled) {
    process.stderr.write("Colors are disabled (NO_COLOR, non-TTY or TERM=dumb); set FORCE_COLOR=1 to render the palette.\n");
  }
  console.log(renderPalette(tier, colorEnabled).join("\n") + RESET);
}

if (isDirectRun(import.meta.url)) {
  runDemo();
}
