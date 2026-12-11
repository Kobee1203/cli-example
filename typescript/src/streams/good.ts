/**
 * ✅ GOOD: Strict separation of stdout (machine data) and stderr (logs/progress) + semantic exit codes.
 *
 * Try:
 *   pnpm --silent streams:good | node -e "let s='';process.stdin.on('data',d=>s+=d).on('end',()=>console.log('Parsed:', JSON.parse(s)))"
 * or:
 *   pnpm --silent streams:good > out.json
 */

const fail = process.argv.includes("--fail");
const invalid = process.argv.includes("--invalid");

if (invalid) {
  // Exit code 2: invalid CLI usage / arguments
  console.error("Error: --invalid flag received (exit code 2 = invalid usage).");
  process.exit(2);
}

console.error("ℹ Fetching records (stderr)...");
console.error("✔ Processing complete (stderr).");

if (fail) {
  // Exit code 1: runtime failure
  console.error("✖ Downstream service unreachable (exit code 1 = runtime error).");
  process.exit(1);
}

// Pure machine-readable data goes exclusively to stdout
process.stdout.write(`${JSON.stringify({ status: "ok", items: ["a", "b", "c"] })}\n`);
