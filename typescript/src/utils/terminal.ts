import { pathToFileURL } from "node:url";

/**
 * Centralized terminal capability detection and entry-point helper.
 */

export interface TerminalCapabilities {
  isTty: boolean;
  colorEnabled: boolean;
  width: number;
}

/**
 * Resolves whether ANSI colors should be emitted according to standard CLI conventions:
 * - NO_COLOR (non-empty) disables color unconditionally unless overridden by an app flag.
 * - FORCE_COLOR (non-empty and not "0") enables color even on non-TTY streams.
 * - Otherwise requires an interactive TTY and TERM !== "dumb".
 */
export function resolveColorSupport(
  env: NodeJS.ProcessEnv = process.env,
  isTTY: boolean = Boolean(process.stdout.isTTY),
): boolean {
  if (env.NO_COLOR !== undefined && env.NO_COLOR !== "") {
    return false;
  }
  if (env.FORCE_COLOR !== undefined && env.FORCE_COLOR !== "" && env.FORCE_COLOR !== "0") {
    return true;
  }
  if (!isTTY) {
    return false;
  }
  return env.TERM !== "dumb";
}

export function detectTerminalCapabilities(
  stream: NodeJS.WriteStream = process.stdout,
  env: NodeJS.ProcessEnv = process.env,
): TerminalCapabilities {
  const isTty = Boolean(stream.isTTY);
  return {
    isTty,
    colorEnabled: resolveColorSupport(env, isTty),
    width: stream.columns || 80,
  };
}

/** Returns true when the current module is being executed directly (not imported by tests). */
export function isDirectRun(metaUrl: string): boolean {
  return Boolean(process.argv[1]) && metaUrl === pathToFileURL(process.argv[1]).href;
}
