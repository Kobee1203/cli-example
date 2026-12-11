# Libraries for Building CLIs

Libraries that already handle Windows, TTY edge cases, terminal resizing, and accessibility. This is the full list behind the article [Building Your Own CLI](article/building-your-own-cli.md).

## Argument parsing
- **JavaScript / TypeScript**: `yargs`, `commander`, built-in `node:util` `parseArgs`
- **Java**: `picocli`
- **Python**: `click`, `typer`, built-in `argparse`
- **Go**: `cobra`, `urfave/cli`
- **Rust**: `clap`
- **C# / .NET**: `System.CommandLine`, `Spectre.Console.Cli`

## Colors and styling
- **JavaScript / TypeScript**: `chalk`, `picocolors`, built-in `util.styleText`
- **Java**: `JLine` (`AttributedStyle`), `Jansi`
- **Python**: `rich`, `colorama` (Windows ANSI init)
- **Go**: `lipgloss`, `fatih/color`
- **Rust**: `owo-colors`, `colored`, `crossterm`
- **C# / .NET**: `Spectre.Console`

## Menus and prompts
- **JavaScript / TypeScript**: `@clack/prompts`, `@inquirer/prompts`
- **Java**: `JLine` (`LineReader` / widgets)
- **Python**: `questionary`, `InquirerPy`, `rich.prompt`
- **Go**: `huh`
- **Rust**: `dialoguer`, `inquire`
- **C# / .NET**: `Spectre.Console` (prompts)

## Progress and spinners
- **JavaScript / TypeScript**: `cli-progress`, `ora`, `@clack/prompts`
- **Java**: `me.tongfei:progressbar`
- **Python**: `rich.progress`, `tqdm`
- **Go**: `schollz/progressbar`, `bubbles` (progress, spinner)
- **Rust**: `indicatif`
- **C# / .NET**: `Spectre.Console` (progress, status)

## Full TUI (Terminal User Interface) frameworks
- **JavaScript / TypeScript**: `ink` (React for CLIs), `blessed`
- **Java**: `Lanterna`, `TamboUI` / `JLine`
- **Python**: `textual`
- **Go**: `bubbletea`
- **Rust**: `ratatui`
- **C# / .NET**: `Terminal.Gui`

## Complete examples in this repository
- **TypeScript (`yargs` + `@clack/prompts` + `ora` + `chalk`)**: [typescript/src/cli/with-lib.ts](typescript/src/cli/with-lib.ts)
- **Java (`picocli` + `ProgressTracker`)**: [java/src/main/java/com/example/cli/cli/CliWithLib.java](java/src/main/java/com/example/cli/cli/CliWithLib.java)
