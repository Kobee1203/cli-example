import { Emoji, Emojis, formatEmojiMessage, padEndVisual } from "../utils/emoji.js";
import { isDirectRun } from "../utils/terminal.js";

/**
 * ✅ GOOD: Consistent emoji rendering with U+FE0F and accurate column width alignment.
 */

export function runDemo(): void {
  const rows: Array<[Emoji, string]> = [
    [Emojis.WARNING, "Warning with U+FE0F"],
    [Emojis.GEAR, "Gear with U+FE0F"],
    [Emojis.TIMER, "Stopwatch with U+FE0F"],
    [Emojis.LABEL, "Label with U+FE0F"],
    [Emojis.PACKAGE, "Package"],
    [Emojis.SEARCH, "Search"],
    [Emojis.CHECK, "Completed"],
    [Emojis.DEVELOPER, "ZWJ developer (2 visual columns)"],
  ];

  console.log("=== GOOD Emoji & Visual Width Example ===");
  for (const [emoji, label] of rows) {
    const cell = padEndVisual(emoji.value(), 4);
    console.log(`${cell}| ${formatEmojiMessage(emoji, label)}`);
  }
}

if (isDirectRun(import.meta.url)) {
  runDemo();
}
