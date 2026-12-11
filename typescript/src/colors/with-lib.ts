import chalk from "chalk";

/**
 * ✅ GOOD (with library): Using `chalk` v6.
 *
 * Chalk automatically detects TTY support, respects NO_COLOR / FORCE_COLOR,
 * degrades TrueColor -> 256 -> 16 colors depending on terminal capabilities,
 * and nests/resets styles safely without color bleeding.
 */

console.log(`=== Color Example with chalk (level=${chalk.level}) ===`);
console.log(chalk.bold.green("✔ Build succeeded"));
console.log(chalk.yellow("⚠ Deprecated option"));
console.log(chalk.red("✖ Connection refused"));
console.log(chalk.rgb(255, 122, 89)("24-bit TrueColor coral text"));
console.log(
  `Nested styles: ${chalk.cyan(`prefix ${chalk.bold.underline("highlighted")} suffix`)} — cleanly reset!`,
);

// Multi-color single line (structured HTTP log)
console.log(
  `Multi-color single line (structured log): ${chalk.dim("[17:08:42]")} ${chalk.bold.cyan("POST")} /api/v1/deploy ${chalk.bold.green("201 Created")} ${chalk.yellow("(42ms)")}`,
);

// Multi-color single line (build summary badges)
console.log(
  `Multi-color single line (build summary):  ${chalk.bgGreen.black.bold(" PASS ")} ${chalk.dim("•")} ${chalk.green("12 passed")} ${chalk.dim("•")} ${chalk.yellow("2 warnings")} ${chalk.dim("•")} ${chalk.red("0 failed")} ${chalk.dim("•")} ${chalk.rgb(255, 122, 89)("v2.4.0")}`,
);
