import { cancel, confirm, intro, isCancel, outro, select, spinner } from "@clack/prompts";

/**
 * ✅ GOOD (with library): `@clack/prompts` v1.9+
 *
 * Handles raw mode, multi-byte escape sequences, Ctrl+C cancellation,
 * cursor restoration, and clean inline rendering out of the box.
 */

async function main(): Promise<void> {
  if (!process.stdin.isTTY) {
    console.error("Non-interactive terminal detected. Pass --target and --yes flags instead.");
    process.exit(2);
  }

  intro("CLI Deployment Wizard");

  const target = await select({
    message: "Choose target environment",
    options: [
      { value: "dev", label: "Development", hint: "fast local sandbox" },
      { value: "staging", label: "Staging", hint: "pre-production verification" },
      { value: "prod", label: "Production", hint: "requires confirmation" },
    ],
  });

  if (isCancel(target)) {
    cancel("Operation cancelled.");
    process.exit(130);
  }

  if (target === "prod") {
    const confirmed = await confirm({
      message: "Are you sure you want to deploy to Production?",
      initialValue: false,
    });
    if (isCancel(confirmed) || !confirmed) {
      cancel("Production deployment aborted.");
      process.exit(0);
    }
  }

  const s = spinner();
  s.start(`Deploying to ${target}`);
  await new Promise((resolve) => setTimeout(resolve, 400));
  s.stop(`Deployed to ${target}`);

  outro("✔ Done!");
}

void main();
