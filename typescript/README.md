# TypeScript CLI Examples (`pnpm`)

All examples are written in TypeScript (ESM, Node 22+) and executed via `tsx`.

## Setup & Tests

```bash
pnpm install
pnpm run typecheck
pnpm test
```

## Runnable Examples

| Topic | ❌ Bad | ✅ Good (Pure ANSI / Node) | ✅ Good (With Library) |
| :--- | :--- | :--- | :--- |
| **Colors** | `pnpm run colors:bad` | `pnpm run colors:good` | `pnpm run colors:lib` (`chalk`) |
| **Emojis & Width** | `pnpm run emoji:bad` | `pnpm run emoji:good` | — |
| **Progress Bar** | `pnpm run progress:bad` | `pnpm run progress:good` | `pnpm run progress:lib` (`ora` + `cli-progress`) |
| **Interactive Menu** | `pnpm run menu:bad` | `pnpm run menu:good` | `pnpm run menu:lib` (`@clack/prompts`) |
| **Streams (`stdout`/`stderr`)** | `pnpm run streams:bad` | `pnpm run streams:good` | — |
| **Full Mini-CLI** | — | — | `pnpm run cli:lib -- deploy --help` |
| **Generate all GIFs (`vhs`)** | — | `pnpm run gifs` | — |

> **Tip**: Test `NO_COLOR` and pipe behavior on any `good` example:
> ```bash
> NO_COLOR=1 pnpm --silent colors:good
> pnpm --silent streams:good | node -e "let d='';process.stdin.on('data',c=>d+=c).on('end',()=>console.log('Valid JSON:', JSON.parse(d)))"
> pnpm --silent progress:good -- --verbose
> ```
