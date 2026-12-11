import { cancel, isCancel, select } from "@clack/prompts";
import chalk from "chalk";
import ora from "ora";
import yargs from "yargs";
import { hideBin } from "yargs/helpers";
import { resolveColorSupport } from "../utils/terminal.js";

/**
 * ✅ GOOD (full mini-CLI): Combining `yargs` + `chalk` + `@clack/prompts` + `ora`.
 *
 * Demonstrates:
 * - Standard CLI flags (`--help`, `--version`, `--verbose`, `--no-color`, `--yes`, `--target`).
 * - Interactive prompt when TTY is available, and clean non-interactive execution in CI.
 * - Proper stdout vs stderr separation.
 */

type TargetEnv = "dev" | "staging" | "prod";

async function runDeploy(argv: {
  target?: string;
  yes: boolean;
  verbose: boolean;
  color: boolean;
}): Promise<void> {
  if (!argv.color) {
    chalk.level = 0;
  }

  let target = argv.target as TargetEnv | undefined;

  if (!target) {
    if (!process.stdin.isTTY || argv.yes) {
      target = "dev";
      if (argv.verbose) {
        console.error(chalk.dim(`Non-interactive/default mode: using target="${target}"`));
      }
    } else {
      const picked = await select<TargetEnv>({
        message: "Select deployment target",
        options: [
          { value: "dev", label: "Development" },
          { value: "staging", label: "Staging" },
          { value: "prod", label: "Production" },
        ],
      });
      if (isCancel(picked)) {
        cancel("Deployment cancelled.");
        process.exit(130);
      }
      target = picked;
    }
  }

  if (argv.verbose) {
    console.error(chalk.cyan(`[verbose] Preparing bundle for ${target}...`));
  }

  const spinner = ora({
    text: `Deploying to ${chalk.bold(target)}...`,
    isEnabled: Boolean(process.stderr.isTTY) && !argv.verbose,
  }).start();

  await new Promise((resolve) => setTimeout(resolve, 250));
  spinner.succeed(`Deployed to ${chalk.green(target)}`);

  // Structured result goes to stdout for downstream piping
  process.stdout.write(`${JSON.stringify({ deployed: true, target })}\n`);
}

await yargs(hideBin(process.argv))
  .scriptName("cli-example")
  .usage("$0 <command> [options]")
  .option("verbose", {
    alias: "v",
    type: "boolean",
    default: false,
    description: "Enable verbose diagnostic logs (disables animated spinner)",
  })
  .option("color", {
    type: "boolean",
    default: resolveColorSupport(process.env, Boolean(process.stderr.isTTY)),
    description: "Enable ANSI colors (supports --no-color)",
  })
  .command(
    "deploy",
    "Simulate deploying an artifact to a target environment",
    (cmd) =>
      cmd
        .option("target", {
          alias: "t",
          type: "string",
          choices: ["dev", "staging", "prod"] as const,
          description: "Target environment (required in CI without --yes)",
        })
        .option("yes", {
          alias: "y",
          type: "boolean",
          default: false,
          description: "Skip interactive prompts using defaults",
        }),
    async (args) => {
      await runDeploy(args);
    },
  )
  .demandCommand(1, "Please specify a command (try: deploy --help)")
  .strict()
  .help()
  .version("1.0.0")
  .parseAsync();
