# VHS Recording Scripts for Medium GIFs

These `.tape` scripts use [Charmbracelet VHS](https://github.com/charmbracelet/vhs) to produce crisp, reproducible terminal GIFs comparing ❌ **Bad** vs ✅ **Good** CLI implementations.

## Prerequisites

```bash
brew install vhs
```

## Generating the GIFs

Generate all GIFs at once using the `pnpm` script:

```bash
pnpm --dir typescript run gifs
```

Or run individual `.tape` files from the **repository root** (`cli-example/`):

```bash
vhs recordings/colors-bad-vs-good.tape
vhs recordings/emoji-bad-vs-good.tape
vhs recordings/progress-bad-vs-good.tape
vhs recordings/menu-demo.tape
vhs recordings/colors-palette-16.tape
vhs recordings/colors-palette-256.tape
vhs recordings/colors-palette-truecolor.tape
```

The three `colors-palette-*.tape` files don't produce GIFs: each takes one PNG screenshot (`palette-16.png`, `palette-256.png`, `palette-truecolor.png`) of `pnpm --dir typescript colors:palette <16|256|truecolor>`. Each tape has its own `Set Height`, tuned to its palette so the PNG has no empty space at the bottom. Their `colors-palette-*.txt` by-products are git-ignored.

Generated `.gif` and `.png` files are written inside `recordings/` and are **committed to the repository** (they are small, ~50–140 KB each) so the article can reference them through stable `raw.githubusercontent.com` URLs. Re-generate and commit them whenever a `.tape` script or the demo code changes.
