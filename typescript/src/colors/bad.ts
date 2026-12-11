/**
 * ❌ BAD: Common color pitfalls in a CLI.
 *
 * Pitfalls demonstrated:
 * 1. Missing reset sequence (\x1b[0m) causes color bleeding into subsequent output and shell prompts.
 * 2. Hardcoded white foreground (\x1b[37m) becomes nearly invisible on light terminal themes.
 * 3. Ignores NO_COLOR, TERM=dumb, and non-TTY streams (pollutes piped/CI output with raw escape bytes).
 */

const BLUE = "\x1b[34m";
const WHITE = "\x1b[37m";
const BG_RED = "\x1b[41m";

console.log("=== BAD Color Example ===");

// Pitfall 1: Color bleed — no \x1b[0m at the end!
console.log(`${BLUE}Starting deployment...`);
console.log("Notice how this normal log line is STILL blue!");

// Pitfall 2: Hardcoded white on a light background terminal is unreadable.
console.log(`${WHITE}Important metadata in hardcoded white (\x1b[37m).`);

// Pitfall 3: Background color bleed without reset.
console.log(`${BG_RED}Warning banner that leaks its red background`);
console.log("Still leaking! (Manually resetting at script exit so your shell survives: \x1b[0m)");
