import { HIDE_CURSOR, SGR, SHOW_CURSOR, cursorUpAndClear, style } from "../utils/ansi.js";
import { detectTerminalCapabilities, isDirectRun } from "../utils/terminal.js";

/**
 * ✅ GOOD: Pure Node.js raw-mode interactive menu with arrow-key navigation.
 */

export async function selectOption(title: string, options: string[]): Promise<string | null> {
  const stderrCaps = detectTerminalCapabilities(process.stderr);
  if (!process.stdin.isTTY || !stderrCaps.isTty) {
    console.error("Interactive menu requires a TTY. Pass --target <env> in non-interactive mode.");
    process.exitCode = 2;
    return null;
  }

  let selected = 0;
  let renderedLines = 0;

  const render = (): void => {
    if (renderedLines > 0) {
      process.stderr.write(cursorUpAndClear(renderedLines));
    }
    const lines = [
      title,
      ...options.map((opt, idx) =>
        idx === selected
          ? `  ${style(`❯ ${opt}`, stderrCaps.colorEnabled, SGR.cyan)}`
          : `    ${style(opt, stderrCaps.colorEnabled, SGR.dim)}`,
      ),
      style("(Use ↑/↓ or j/k to move, Enter to select, Esc/q to cancel)", stderrCaps.colorEnabled, SGR.dim),
    ];
    process.stderr.write(`${lines.join("\n")}\n`);
    renderedLines = lines.length;
  };

  process.stdin.setRawMode(true);
  process.stdin.resume();
  process.stdin.setEncoding("utf8");
  process.stderr.write(HIDE_CURSOR);
  render();

  try {
    return await new Promise<string | null>((resolve) => {
      const onData = (chunk: string): void => {
        // Ctrl+C in raw mode arrives as byte 0x03 instead of SIGINT
        if (chunk === "\x03") {
          cleanup();
          process.exitCode = 130;
          resolve(null);
          return;
        }

        if (chunk === "\x1b" || chunk === "q") {
          cleanup();
          resolve(null);
          return;
        }

        if (chunk === "\r" || chunk === "\n") {
          cleanup();
          resolve(options[selected] ?? null);
          return;
        }

        if (chunk === "\x1b[A" || chunk === "\x1bOA" || chunk === "k") {
          selected = (selected - 1 + options.length) % options.length;
          render();
          return;
        }

        if (chunk === "\x1b[B" || chunk === "\x1bOB" || chunk === "j") {
          selected = (selected + 1) % options.length;
          render();
        }
      };

      const cleanup = (): void => {
        process.stdin.off("data", onData);
      };

      process.stdin.on("data", onData);
    });
  } finally {
    if (renderedLines > 0) {
      process.stderr.write(cursorUpAndClear(renderedLines));
    }
    process.stderr.write(SHOW_CURSOR);
    process.stdin.setRawMode(false);
    process.stdin.pause();
  }
}

async function runDemo(): Promise<void> {
  const choice = await selectOption("Select target environment:", [
    "Development",
    "Staging",
    "Production",
  ]);
  if (choice === null) {
    console.error("Selection cancelled.");
    return;
  }
  console.log(`Selected target: ${choice}`);
}

if (isDirectRun(import.meta.url)) {
  void runDemo();
}
