/**
 * Reusable ANSI escape-sequence builders and constants (CSI & SGR).
 *
 * Avoids scattering raw "\x1b[" strings across CLI components and guarantees
 * clean resets after every styled segment.
 */

export const ESC = "\x1b[";

export const SGR = {
  reset: "0",
  bold: "1",
  dim: "2",
  black: "30",
  red: "31",
  green: "32",
  yellow: "33",
  blue: "34",
  cyan: "36",
  defaultFg: "39",
  bgGreen: "42",
} as const;

// eslint-disable-next-line no-control-regex
const ANSI_PATTERN = /\x1b\[[0-9;?]*[A-Za-z]/g;

/** Builds any CSI sequence: `"\x1b[" + sequence`. */
export function csi(sequence: string): string {
  return `${ESC}${sequence}`;
}

/** Builds an SGR sequence from one or more parameter codes: `"\x1b[" + codes.join(";") + "m"`. */
export function sgr(...codes: string[]): string {
  if (codes.length === 0) {
    return "";
  }
  return `${ESC}${codes.join(";")}m`;
}

export const RESET = sgr(SGR.reset);
export const SET_DEFAULT_COLOR = sgr(SGR.reset, SGR.defaultFg);
export const RESET_LINE = `\r${csi("2K")}`;
export const HIDE_CURSOR = csi("?25l");
export const SHOW_CURSOR = csi("?25h");

export function fg256Code(index: number): string {
  return `38;5;${index}`;
}

export function fgRgbCode(r: number, g: number, b: number): string {
  return `38;2;${r};${g};${b}`;
}

export function bg256Code(index: number): string {
  return `48;5;${index}`;
}

export function bgRgbCode(r: number, g: number, b: number): string {
  return `48;2;${r};${g};${b}`;
}

export function fg256(index: number): string {
  return sgr(fg256Code(index));
}

export function fgRgb(r: number, g: number, b: number): string {
  return sgr(fgRgbCode(r, g, b));
}

/** Wraps text with the given SGR codes and resets back to default attributes when enabled. */
export function style(text: string, enabled: boolean, ...codes: string[]): string {
  if (!enabled || codes.length === 0) {
    return text;
  }
  return `${sgr(...codes)}${text}${RESET}`;
}

/** Moves the cursor up `lines` rows, returns to column 0, and clears to end of screen. */
export function cursorUpAndClear(lines: number): string {
  if (lines <= 0) {
    return "";
  }
  return `${csi(`${lines}A`)}\r${csi("J")}`;
}

/** Strips ANSI CSI sequences from a string. */
export function stripAnsi(text: string): string {
  return text.replace(ANSI_PATTERN, "");
}
