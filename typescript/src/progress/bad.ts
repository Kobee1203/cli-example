/**
 * ❌ BAD: Common progress bar pitfalls.
 *
 * Pitfalls demonstrated:
 * 1. Uses `\r` without `\x1b[2K` (erase entire line): shorter task names leave ghost characters!
 * 2. Never hides the cursor (\x1b[?25l), causing visual flicker.
 * 3. Writes to stdout instead of stderr (breaks pipelines like `cli | jq`).
 * 4. Ignores terminal width: long task names wrap onto 2+ lines, turning `\r` into vertical spam.
 * 5. No throttling or TTY check.
 */

const sleep = (ms: number) => new Promise((resolve) => setTimeout(resolve, ms));

const tasks = [
  "Analyzing a_very_long_enterprise_configuration_descriptor_module_name.json",
  "Compiling core",
  "Done",
  "A_long_task_that_might_wrap_on_narrow_terminals_and_break_carriage_return_completely_when_columns_are_small",
  "OK",
];

async function main(): Promise<void> {
  const fast = process.argv.includes("--fast");
  const delay = fast ? 30 : 250;

  console.log("=== BAD Progress Bar (watch the ghost characters!) ===");

  for (let i = 0; i < tasks.length; i++) {
    const percent = Math.round(((i + 1) / tasks.length) * 100);
    const filled = Math.round((percent / 100) * 30);
    const bar = "█".repeat(filled) + "▒".repeat(30 - filled);

    // Pitfall: \r only moves to column 0; leftover characters from the previous line stay visible!
    process.stdout.write(`\r${bar} ${percent}% > ${tasks[i]}`);
    await sleep(delay);
  }
  process.stdout.write("\n");
}

void main();
