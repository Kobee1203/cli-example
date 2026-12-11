import { stripAnsi } from "./ansi.js";

/**
 * Consistent emoji presentation (Variation Selector-16 U+FE0F)
 * and accurate terminal column width utilities.
 */

export const VS16 = "\uFE0F";
const VARIATION_SELECTOR_TEXT = "\uFE0E";
const ZWJ = "\u200D";
const EMOJI_PRESENTATION = /\p{Emoji_Presentation}/u;

export class Emoji {
  private constructor(public readonly rawValue: string) {}

  static of(rawValue: string): Emoji {
    if (!rawValue) {
      throw new Error("Emoji rawValue must not be empty");
    }
    return new Emoji(rawValue);
  }

  /**
   * Appends U+FE0F only to emojis whose default Unicode presentation is text
   * (!\p{Emoji_Presentation}), avoiding redundant selectors on naturally
   * emoji-presented glyphs or ZWJ sequences.
   */
  value(): string {
    if (
      this.rawValue.endsWith(VS16) ||
      this.rawValue.endsWith(VARIATION_SELECTOR_TEXT) ||
      this.rawValue.includes(ZWJ) ||
      EMOJI_PRESENTATION.test(this.rawValue)
    ) {
      return this.rawValue;
    }
    return `${this.rawValue}${VS16}`;
  }
}

export const Emojis = {
  WARNING: Emoji.of("⚠"),
  GEAR: Emoji.of("⚙"),
  TIMER: Emoji.of("⏱"),
  LABEL: Emoji.of("🏷"),
  PACKAGE: Emoji.of("📦"),
  SEARCH: Emoji.of("🔍"),
  CHECK: Emoji.of("✅"),
  DEVELOPER: Emoji.of("👨‍💻"),
} as const;

export function formatEmojiMessage(emoji: Emoji, message: string): string {
  return `${emoji.value()} ${message}`;
}

const graphemeSegmenter = new Intl.Segmenter("en", { granularity: "grapheme" });
const WIDE_EMOJI_PATTERN = /\p{Extended_Pictographic}/u;

/**
 * Computes approximate terminal display width in columns:
 * - Strips ANSI escape sequences (0 columns).
 * - Iterates grapheme clusters via Intl.Segmenter (handles surrogate pairs & ZWJ sequences).
 * - Counts emoji graphemes as 2 columns, standard characters as 1 column.
 */
export function visualWidth(text: string): number {
  const clean = stripAnsi(text);
  let width = 0;
  for (const { segment } of graphemeSegmenter.segment(clean)) {
    if (WIDE_EMOJI_PATTERN.test(segment) || segment.includes(VS16)) {
      width += 2;
    } else {
      width += 1;
    }
  }
  return width;
}

export function padEndVisual(text: string, targetColumns: number): string {
  const missing = Math.max(0, targetColumns - visualWidth(text));
  return text + " ".repeat(missing);
}
