/**
 * ❌ BAD: Emoji rendering & Unicode width pitfalls.
 *
 * Pitfalls demonstrated:
 * 1. Some emojis lack Variation Selector-16 (U+FE0F) by default (e.g., ⚠, ⚙, ⏱, 🏷),
 *    while others already include or default to emoji presentation (📦, 🔍, ✅).
 *    In several terminals (macOS Terminal, iTerm2, IntelliJ IDEA console, Maven logs),
 *    text-default symbols render 1 column wide or collide directly with the following text.
 * 2. Using String.prototype.length for column alignment fails on UTF-16 surrogate pairs
 *    and ZWJ sequences (e.g., "👨‍💻".length === 5, even though it renders as 2 columns).
 */

const rows = [
  { icon: "⚠", label: "Warning without U+FE0F (may stick to text)" },
  { icon: "⚙", label: "Gear without U+FE0F (text presentation)" },
  { icon: "⏱", label: "Stopwatch without U+FE0F" },
  { icon: "🏷", label: "Label without U+FE0F" },
  { icon: "📦", label: "Package (naturally emoji presentation)" },
  { icon: "🔍", label: "Search (naturally emoji presentation)" },
  { icon: "✅", label: "Check mark (naturally emoji presentation)" },
  { icon: "👨‍💻", label: "ZWJ developer emoji" },
];

console.log("=== BAD Emoji & Width Example ===");
for (const row of rows) {
  // Naive padEnd uses UTF-16 code-unit length, breaking column alignment!
  const naiveColumn = row.icon.padEnd(4, " ");
  console.log(`${naiveColumn}| ${row.label} (string.length=${row.icon.length})`);
}
