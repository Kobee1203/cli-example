import * as readline from "node:readline";

/**
 * ❌ BAD: Naive line-buffered menu with readline.
 *
 * Pitfalls demonstrated:
 * 1. Forces the user to type a number and press Enter instead of arrow navigation.
 * 2. Pressing Up/Down echoes raw ANSI escape garbage like `^[[A` into the input!
 * 3. Does not check `process.stdin.isTTY`: hangs or exits unexpectedly in piped/CI environments.
 * 4. Leaves prompt clutter behind.
 */

const options = ["Development", "Staging", "Production"];

async function main(): Promise<void> {
  console.log("=== BAD Menu Example ===");
  options.forEach((opt, index) => console.log(`  ${index + 1}) ${opt}`));

  const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
  });

  rl.question("Choose an environment (try pressing arrow keys!): ", (answer) => {
    const idx = Number.parseInt(answer.trim(), 10) - 1;
    const chosen = options[idx];
    if (!chosen) {
      console.error(`Invalid choice: ${JSON.stringify(answer)}`);
      rl.close();
      process.exit(1);
    }
    console.log(`Selected: ${chosen}`);
    rl.close();
  });
}

void main();
