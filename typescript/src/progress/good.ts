import { HIDE_CURSOR, RESET_LINE, SGR, SHOW_CURSOR, fg256Code, style } from "../utils/ansi.js";
import { detectTerminalCapabilities, isDirectRun } from "../utils/terminal.js";

/**
 * ✅ GOOD: Production-grade pure ANSI progress bar using shared `utils/ansi` and `utils/terminal`.
 */

const FG_DONE = fg256Code(39);
const FG_TODO = fg256Code(244);
const FG_COMPLETED = fg256Code(70);
const BAR_SIZE = 32;

export interface RenderBarOptions {
  current: number;
  total: number;
  task: string;
  terminalWidth?: number;
  barSize?: number;
  colorEnabled?: boolean;
  completed?: boolean;
}

function truncateTask(task: string, maxLen: number): string {
  if (maxLen <= 0) {
    return "";
  }
  if (task.length <= maxLen) {
    return task;
  }
  if (maxLen <= 3) {
    return task.slice(0, maxLen);
  }
  return `${task.slice(0, maxLen - 1)}…`;
}

export function renderBar(options: RenderBarOptions): string {
  const {
    current,
    total,
    task,
    terminalWidth = 80,
    barSize = BAR_SIZE,
    colorEnabled = true,
    completed = false,
  } = options;

  const safeTotal = Math.max(1, total);
  const clamped = Math.min(Math.max(0, current), safeTotal);
  const percent = Math.floor((clamped / safeTotal) * 100);
  const completedBars = Math.round((percent / 100) * barSize);

  const filledPart = style("█".repeat(completedBars), colorEnabled, FG_DONE);
  const emptyPart = style("▒".repeat(barSize - completedBars), colorEnabled, FG_TODO);
  const infoPart = ` ${percent}% (${clamped}/${safeTotal})`;

  // Reserve room for bar + info + the trailing space
  const prefixLength = barSize + infoPart.length + 1;
  let taskSegment = "";
  if (task) {
    const availableForTask = terminalWidth - prefixLength - 3; // " > "
    const truncated = truncateTask(task, availableForTask);
    if (truncated) {
      const taskColor = completed ? FG_COMPLETED : SGR.defaultFg;
      taskSegment = ` > ${style(truncated, colorEnabled, taskColor)}`;
    }
  }

  // Trailing space after the last ANSI reset: a harmless safety margin (not required in the terminals tested recently)
  return `${RESET_LINE}${filledPart}${emptyPart}${infoPart}${taskSegment} `;
}

export class ProgressTracker {
  private current = 0;
  private lastPercent = -1;
  private finished = false;
  private readonly isTty: boolean;
  private readonly colorEnabled: boolean;
  private readonly verbose: boolean;
  private readonly cleanupHook: () => void;

  constructor(
    private readonly total: number,
    options: { verbose?: boolean; isTty?: boolean; colorEnabled?: boolean } = {},
  ) {
    const caps = detectTerminalCapabilities(process.stderr);
    this.verbose = options.verbose ?? false;
    this.isTty = options.isTty ?? caps.isTty;
    this.colorEnabled = options.colorEnabled ?? caps.colorEnabled;
    this.cleanupHook = () => this.restoreCursor();

    if (!this.verbose && this.isTty) {
      process.on("exit", this.cleanupHook);
      process.on("SIGINT", this.onSigInt);
      process.on("SIGTERM", this.onSigTerm);
      process.stderr.write(`${HIDE_CURSOR}\n`);
      this.writeBar("Initializing...", false);
    }
  }

  private readonly onSigInt = (): void => {
    this.restoreCursor();
    process.stderr.write("\n");
    process.exit(130);
  };

  private readonly onSigTerm = (): void => {
    this.restoreCursor();
    process.stderr.write("\n");
    process.exit(143);
  };

  private restoreCursor(): void {
    if (!this.finished && !this.verbose && this.isTty) {
      this.finished = true;
      process.stderr.write(SHOW_CURSOR);
    }
  }

  tick(task: string): void {
    this.current++;
    const percent = Math.floor((this.current / Math.max(1, this.total)) * 100);

    if (percent <= this.lastPercent && this.current < this.total) {
      return;
    }
    this.lastPercent = percent;

    if (this.verbose || !this.isTty) {
      process.stderr.write(`[${percent}%] (${this.current}/${this.total}) ${task}\n`);
      return;
    }

    if (this.current >= this.total) {
      this.writeBar("✔ Completed", true);
      this.restoreCursor();
      process.stderr.write("\n\n");
      process.off("exit", this.cleanupHook);
      process.off("SIGINT", this.onSigInt);
      process.off("SIGTERM", this.onSigTerm);
    } else {
      this.writeBar(task, false);
    }
  }

  private writeBar(task: string, completed: boolean): void {
    const line = renderBar({
      current: this.current,
      total: this.total,
      task,
      terminalWidth: process.stderr.columns || 80,
      colorEnabled: this.colorEnabled,
      completed,
    });
    process.stderr.write(line);
  }
}

async function runDemo(): Promise<void> {
  const fast = process.argv.includes("--fast");
  const verbose = process.argv.includes("--verbose");
  const delay = fast ? 15 : 80;

  const tasks = [
    "Loading schema definitions from local repository",
    "Resolving a_very_long_enterprise_configuration_descriptor_module_name.json",
    "Generating data models",
    "Compiling short task",
    "Formatting sources",
    "Running validation checks",
    "Writing artifacts to disk",
  ];

  const totalSteps = 28;
  const tracker = new ProgressTracker(totalSteps, { verbose });

  for (let i = 0; i < totalSteps; i++) {
    const task = tasks[i % tasks.length]!;
    await new Promise((resolve) => setTimeout(resolve, delay));
    tracker.tick(task);
  }
}

if (isDirectRun(import.meta.url)) {
  void runDemo();
}
