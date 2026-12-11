# CLI Example — Pitfalls & Best Practices (TypeScript & Java)

Companion repository for the article **[Building Your Own CLI: Every Pitfall to Avoid (Colors, Emojis, Progress Bars, Menus, and Libraries)](article/building-your-own-cli.md)**.

Every concept is illustrated with runnable **❌ Bad** vs **✅ Good (pure ANSI / raw mode)** vs **✅ Good (with libraries)** examples in both **TypeScript (`pnpm`)** and **Java (`Maven`)**.

---

## Repository Structure

| Topic | TypeScript (`typescript/src/`) | Java (`java/src/main/java/com/example/cli/`) |
| :--- | :--- | :--- |
| **Shared Utilities (`utils/`)** | [ansi.ts](typescript/src/utils/ansi.ts) · [terminal.ts](typescript/src/utils/terminal.ts) · [emoji.ts](typescript/src/utils/emoji.ts) | [Ansi.java](java/src/main/java/com/example/cli/utils/Ansi.java) · [TerminalSupport.java](java/src/main/java/com/example/cli/utils/TerminalSupport.java) · [Emoji.java](java/src/main/java/com/example/cli/utils/Emoji.java) · [Emojis.java](java/src/main/java/com/example/cli/utils/Emojis.java) |
| **Colors** | [bad.ts](typescript/src/colors/bad.ts) · [good.ts](typescript/src/colors/good.ts) · [with-lib.ts](typescript/src/colors/with-lib.ts) | [ColorsBad.java](java/src/main/java/com/example/cli/colors/ColorsBad.java) · [ColorsGood.java](java/src/main/java/com/example/cli/colors/ColorsGood.java) · [ColorsWithLib.java](java/src/main/java/com/example/cli/colors/ColorsWithLib.java) |
| **Emojis & Unicode Width** | [bad.ts](typescript/src/emoji/bad.ts) · [good.ts](typescript/src/emoji/good.ts) | [EmojiBad.java](java/src/main/java/com/example/cli/emoji/EmojiBad.java) · [EmojiGood.java](java/src/main/java/com/example/cli/emoji/EmojiGood.java) |
| **Progress Bars** | [bad.ts](typescript/src/progress/bad.ts) · [good.ts](typescript/src/progress/good.ts) · [with-lib.ts](typescript/src/progress/with-lib.ts) | [ProgressBad.java](java/src/main/java/com/example/cli/progress/ProgressBad.java) · [ProgressGood.java](java/src/main/java/com/example/cli/progress/ProgressGood.java) · [ProgressWithLib.java](java/src/main/java/com/example/cli/progress/ProgressWithLib.java) |
| **Interactive Menus & Keyboard** | [bad.ts](typescript/src/menu/bad.ts) · [good.ts](typescript/src/menu/good.ts) · [with-lib.ts](typescript/src/menu/with-lib.ts) | [MenuBad.java](java/src/main/java/com/example/cli/menu/MenuBad.java) · [MenuGood.java](java/src/main/java/com/example/cli/menu/MenuGood.java) · [MenuWithLib.java](java/src/main/java/com/example/cli/menu/MenuWithLib.java) |
| **Streams (`stdout`/`stderr`) & Exit Codes** | [bad.ts](typescript/src/streams/bad.ts) · [good.ts](typescript/src/streams/good.ts) | [StreamsBad.java](java/src/main/java/com/example/cli/streams/StreamsBad.java) · [StreamsGood.java](java/src/main/java/com/example/cli/streams/StreamsGood.java) |
| **Full Mini-CLI** | [with-lib.ts](typescript/src/cli/with-lib.ts) (`yargs` + `@clack/prompts` + `ora` + `chalk`) | [CliWithLib.java](java/src/main/java/com/example/cli/cli/CliWithLib.java) (`picocli` + `ProgressTracker`) |

---

## Quick Start

### TypeScript (`pnpm`, Node 22+)

```bash
cd typescript
pnpm install
pnpm test
pnpm run progress:good
```

See [typescript/README.md](typescript/README.md) for all commands.

### Java (`Maven`, Java 21+)

```bash
cd java
mvn test
mvn -q compile exec:java -Dexec.args="progress-good"
```

See [java/README.md](java/README.md) for all commands.

### Terminal GIF Recordings (`VHS`)

See [recordings/README.md](recordings/README.md) to generate before/after GIFs for the Medium article.
