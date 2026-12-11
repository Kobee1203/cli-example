/**
 * ❌ BAD: Mixing human logs and machine-readable data on stdout.
 *
 * Trying `pnpm --silent streams:bad | jq .` fails immediately because
 * human status lines pollute stdout alongside JSON!
 */

console.log("Fetching records...");
console.log("50% done...");
console.log(JSON.stringify({ status: "ok", items: ["a", "b", "c"] }));
console.log("Done!");
