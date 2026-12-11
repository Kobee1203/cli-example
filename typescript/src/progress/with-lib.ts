import cliProgress from "cli-progress";
import ora from "ora";

/**
 * ✅ GOOD (with libraries): `ora` v10 for indeterminate spinners + `cli-progress` v3 for determinate bars.
 *
 * Libraries handle TTY detection, cursor hiding/restoration on exit, line clearing,
 * and terminal resizing automatically.
 */

const sleep = (ms: number) => new Promise((resolve) => setTimeout(resolve, ms));

async function main(): Promise<void> {
  const fast = process.argv.includes("--fast");
  const stepDelay = fast ? 20 : 120;

  // 1. Indeterminate phase with ora (writes to stderr by default)
  const spinner = ora("Fetching package metadata...").start();
  await sleep(fast ? 50 : 600);
  spinner.succeed("Metadata resolved");

  // 2. Determinate phase with cli-progress (writes to stderr by default)
  const bar = new cliProgress.SingleBar(
    {
      format: "{bar} {percentage}% | {value}/{total} | {task}",
      hideCursor: true,
      clearOnComplete: false,
      stream: process.stderr,
    },
    cliProgress.Presets.shades_classic,
  );

  const tasks = ["Core", "Plugin API", "Type Definitions", "Documentation", "Bundle"];
  bar.start(20, 0, { task: "Starting..." });

  for (let i = 1; i <= 20; i++) {
    await sleep(stepDelay);
    bar.update(i, { task: tasks[i % tasks.length] });
  }

  bar.stop();
  console.error("✔ All tasks completed cleanly.");
}

void main();
