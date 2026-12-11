# Building Your Own CLI: Common Terminal Pitfalls and How to Avoid Them

*Colors, emojis, progress bars, streams, and libraries: what I learned while building a real CLI.*

---

You write a CLI tool. It looks good in your terminal. Then someone runs it in **IntelliJ IDEA's console**, **iTerm2**, **macOS Terminal**, **Windows Terminal**, or in **Maven / CI build logs**, and something is wrong:

- Your progress bar leaves ghost characters behind, or repeats itself down the screen.
- An emoji touches the word next to it, while another emoji just above has a nice space.
- After `Ctrl+C`, the user's cursor is invisible until they reset the shell.
- Your output piped to another tool (`my-cli | jq`) is full of raw escape sequences.

These bugs are easy to miss, and the subject matters more and more. With the massive use of AI by developers, we build more and more CLIs for all kinds of needs. A corrupted display, an output that breaks in a pipe, or a cursor that stays hidden after `Ctrl+C` are hard to spot, and AI is not infallible on these points: generated code can look correct in one terminal and break in another.

I met all these problems while building the command line generator of [schema-org-java](https://github.com/Kobee1203/schema-org-java), an open-source Java library for schema.org entities. The generator shows a progress bar and messages with emojis, and I had to make them work in the IDE console (with and without Maven), iTerm2, and macOS Terminal. This article comes from that work, not from a list of generic best practices.

Every example in this article, both **❌ Bad** and **✅ Good** (written from scratch with raw ANSI codes, and with libraries), is available as runnable code in **TypeScript (`pnpm`)** and **Java (`Maven`)** in the companion repository: **[Kobee1203/cli-example](https://github.com/Kobee1203/cli-example)**.

I used TypeScript and Java because these are the languages where I met these problems. The concepts (ANSI sequences, TTYs, Unicode widths) are the same in every language, and the libraries list in [section 6](#6-use-existing-libraries) also includes Python.

---

## In Short: A Checklist

If you are in a hurry, this is the summary. The sections below explain each point.

- [ ] Respect `NO_COLOR`, `FORCE_COLOR`, `TERM=dumb`, and `--no-color` ([section 2](#2-colors-without-breaking-users-terminals)).
- [ ] Don't hardcode white or black. Use the default foreground (`\x1b[39m`) and reset (`\x1b[0m`) after every colored segment ([section 2](#2-colors-without-breaking-users-terminals)).
- [ ] Add `U+FE0F` to ambiguous emojis, and measure the width with grapheme clusters, after removing ANSI codes ([section 3](#3-emojis-and-unicode-width-why-text-sticks-to-your-icons)).
- [ ] Erase the whole line (`\r\x1b[2K`), limit the redraws, cut the text to the terminal width, and turn off animations with `--verbose` or when the output is not a TTY ([section 4](#4-a-progress-bar-that-works-everywhere)).
- [ ] Restore the cursor (`\x1b[?25h`) on normal exit, on exceptions, and on `SIGINT` and `SIGTERM` ([section 4](#4-a-progress-bar-that-works-everywhere)).
- [ ] Provide non-interactive flags (`--yes`, explicit options) so your CLI never waits forever in CI ([section 5](#5-four-more-pitfalls)).
- [ ] Write the result to `stdout`, and logs, progress, and prompts to `stderr` ([section 5](#5-four-more-pitfalls)).
- [ ] Return meaningful exit codes (`0`, `1`, `2`, `130`) ([section 5](#5-four-more-pitfalls)).

---

## 1. How Terminals Work (A 3-Minute Primer)

A terminal emulator reads a stream of characters and decides what to display. That's all it does. Three things are worth knowing:

**1. Three standard streams**
- `stdin` (file descriptor `0`, or `FD 0`): the keyboard input, or piped data coming *into* your CLI.
- `stdout` (FD 1): the main output (the data the user asked for, or what the next program in a pipe reads).
- `stderr` (FD 2): everything else: logs, spinners, progress bars, prompts.

**2. TTY (Teletypewriter) vs. pipe**

When your program is attached to a real terminal (`isatty` is true), it talks to a human. When the output is redirected (`cli > out.txt`) or the program runs in CI, there is no screen and no cursor, so you can't redraw a line in place.

**3. ANSI escape sequences**

These are special byte strings that start with `ESC` (`\x1b` in JS/TS/Python, `\u001B` in Java) followed by `[` (the **Control Sequence Introducer**, or **CSI**). For example:
- `\x1b[32m`: set the text color to green (**SGR**, Select Graphic Rendition)
- `\x1b[0m`: reset all styles
- `\x1b[2K`: erase the whole current line
- `\x1b[?25l` / `\x1b[?25h`: hide / show the cursor

Everything a CLI shows (colors, progress bars, menus) is just bytes written to `stdout` or `stderr`, plus bytes read from `stdin`. It's simple, but a small mistake behaves differently in each terminal.

---

## 2. Colors Without Breaking Users' Terminals

Adding color looks easy: put `\x1b[34m` (`34` is the code for blue) before the text. But there are four traps.

### Pitfall 1: Color Bleeding (Forgetting to Reset)
You print `\x1b[34mStarting...` and forget the closing `\x1b[0m` (or `\x1b[39m` for the default color). Every following log line stays blue, and sometimes the user's shell prompt too, even after your program exits.

**Fix:** always close each colored segment with a reset.

### Pitfall 2: Hardcoding White or Black
White (`\x1b[37m`) is a common choice for secondary text. It looks fine on a dark background. On a **light theme** (macOS Terminal's default Basic profile, IntelliJ Light, etc.), it is white on white, so the text is almost invisible.

**Fix:** use the terminal's **default foreground** (`\x1b[39m`) for normal text, or dim (`\x1b[2m`) for secondary text. Don't hardcode white (`37`) or black (`30`).

### Pitfall 3: Ignoring `NO_COLOR`, `FORCE_COLOR`, `TERM=dumb`, and Non-TTY Output
Not every output can show colors. What happens when you send ANSI codes anyway depends on the target:

**1. Pipes and redirected logs** (`my-cli > build.log`, `my-cli | grep "^ERROR"`, `jq`)

The escape bytes end up in the text (`^[[1m^[[32m✔ Build succeeded^[[0m`). This breaks automation: `grep "^ERROR"` misses a line that really starts with `\x1b[31mERROR`.

**2. Old terminals with only 8/16 colors** (for example `TERM=vt100`)

A 256-color (`38;5;39`) or TrueColor (`38;2;...`) sequence is ignored, or read as separate attributes (`5` means **blink**, `2` means **dim**). Your sky blue text starts blinking.

**3. User preference** (`NO_COLOR`)

Some users set `NO_COLOR=1` for screen readers, contrast, or clean copy-paste. `FORCE_COLOR=1 my-cli | less -R` is the opposite: the user asks for colors in a pager that understands them.

**Fix:** decide before you print any ANSI code, in this order:
1. The user passed `--no-color`: **no colors**.
2. `NO_COLOR` is set and not empty ([no-color.org](https://no-color.org/)): **no colors**.
3. `FORCE_COLOR` is set and is not `"0"` ([force-color.org](https://force-color.org/)): **colors**.
4. The output is **not a TTY**, or `TERM=dumb`: **no colors**.
5. Otherwise: **colors**, at the level the terminal supports (see [Pitfall 4](#pitfall-4-assuming-24-bit-truecolor-works-everywhere)).

In code, it is only a few lines:

```typescript
function supportsColor(stream: NodeJS.WriteStream = process.stderr): boolean {
  if (process.argv.includes('--no-color')) return false;
  if (process.env.NO_COLOR) return false;
  if (process.env.FORCE_COLOR && process.env.FORCE_COLOR !== '0') return true;
  return Boolean(stream.isTTY) && process.env.TERM !== 'dumb';
}
```

> **The IDE Run Console trap (mostly in Java):**\
> When you click ▶ *Run* in **IntelliJ IDEA**, the IDE starts your JVM with piped streams (`idea_rt.jar`) instead of a real PTY (pseudo-terminal). Node.js and Python run configurations have an *"Emulate terminal in output console"* option, but Java Application configurations don't. So `System.console()` returns `null`, even though the Run Console shows 256-color and TrueColor output correctly. Keep two things apart: **ANSI output** works in both real terminals and IDE consoles, but **raw-mode input** needs a real PTY. If needed, pass `FORCE_COLOR=1`.

### Pitfall 4: Assuming 24-bit TrueColor Works Everywhere
ANSI has three color levels:

**16-color (3-bit/4-bit)**: `\x1b[31m`–`\x1b[37m` and bright `\x1b[90m`–`\x1b[97m` (works everywhere). Each color has a foreground code (30–37, bright 90–97) and a background code (+10). Your terminal theme defines the exact shades, so they change from one terminal to another.

![The 16 ANSI colors with their foreground and background codes](https://raw.githubusercontent.com/Kobee1203/cli-example/main/recordings/palette-16.png)

**256-color**: `\x1b[38;5;<N>m` (for example `38;5;39` is a sky blue; supported by most modern terminals). Indexes 0–15 are the 16 colors above, 16–231 form a 6×6×6 color cube, and 232–255 are a grayscale ramp.

![The 256-color palette: system colors, 6×6×6 cube and grayscale ramp](https://raw.githubusercontent.com/Kobee1203/cli-example/main/recordings/palette-256.png)

**24-bit TrueColor**: `\x1b[38;2;<R>;<G>;<B>m` (supported by most modern terminals, but not all). Any of the 16,777,216 RGB colors is possible. The image below shows a sample: hue × lightness, plus gray, red, green, and blue ramps.

![24-bit TrueColor: sampled hue and lightness, plus gray, red, green and blue ramps](https://raw.githubusercontent.com/Kobee1203/cli-example/main/recordings/palette-truecolor.png)

If the terminal supports only 16 or 256 colors, a TrueColor sequence gives wrong colors, is ignored, or is misread (see [Pitfall 3](#pitfall-3-ignoring-no_color-force_color-termdumb-and-non-tty-output)).

**Fix:** check `COLORTERM=truecolor` (or `24bit`) before you send 24-bit codes. If it's not there, fall back to 256 colors, then to 16. A library such as `chalk` or JLine does this for you.

### Mixing Several Colors on One Line
Real CLIs often put several colors on one line: a timestamp, an HTTP method, a status badge, a duration. The rule: **reset after each segment** (`\x1b[0m`) before you write the separator or the space. This matters most with background colors (for example a ` PASS ` badge followed by `12 passed • 2 warnings`). Otherwise the background or the bold style continues to the end of the line.

![Colors: bad vs. good terminal output (color bleeding, hardcoded white, mixed segments)](https://raw.githubusercontent.com/Kobee1203/cli-example/main/recordings/colors-bad-vs-good.gif)

*Bad vs. good color handling.*

**Code in the repo:**
- Shared helpers: [ansi.ts](https://github.com/Kobee1203/cli-example/blob/main/typescript/src/utils/ansi.ts) · [terminal.ts](https://github.com/Kobee1203/cli-example/blob/main/typescript/src/utils/terminal.ts) | [Ansi.java](https://github.com/Kobee1203/cli-example/blob/main/java/src/main/java/com/example/cli/utils/Ansi.java) · [TerminalSupport.java](https://github.com/Kobee1203/cli-example/blob/main/java/src/main/java/com/example/cli/utils/TerminalSupport.java)
- Bad, good, and with a library: [TypeScript `colors/`](https://github.com/Kobee1203/cli-example/tree/main/typescript/src/colors) (`chalk`) · [Java `colors/`](https://github.com/Kobee1203/cli-example/tree/main/java/src/main/java/com/example/cli/colors) (`JLine 4`)

---

## 3. Emojis and Unicode Width (Why Text Sticks to Your Icons)

In schema-org-java, the messages of the generator start with an emoji. I tested them in **IntelliJ IDEA's console**, **macOS Terminal**, **iTerm2**, and **Maven build logs**, and something looked wrong.

Some emojis (`📦`, `🔍`, `✅`) had a nice space before the text. Others (`⚠`, `⚙`, `⏱`, `🏷`) were **glued to the first letter** of the message, or shifted the columns depending on the terminal.

When I looked at the codepoints, I found the reason: **some emojis I pasted from a picker contained an invisible character (`U+FE0F`), and others didn't.**

### What `U+FE0F` (Variation Selector-16) Does
According to [Unicode Technical Standard #51](https://unicode.org/reports/tr51/), many older symbols can be shown in two ways:
- **Text presentation**: 1 terminal column, black and white (this is the default for `⚙` and `⚠`).
- **Emoji presentation**: 2 terminal columns, in color.

To ask for the emoji presentation, Unicode uses **Variation Selector-16 (`U+FE0F`)**. (`U+FE0E` asks for the text presentation.) If the terminal expects 1 column but your font draws a 2-column color glyph, or the opposite, the cursor moves by the wrong width and the next space is hidden or overlapped.

**Fix:** pass every emoji through a small helper that:
- adds `U+FE0F` only when the symbol is text by default (`!\p{Emoji_Presentation}` in JS, `!Character.isEmojiPresentation(codePoint)` in Java 21+);
- doesn't change symbols that are already emojis (`📦`, `✅`);
- doesn't change Zero-Width Joiner (ZWJ, `U+200D`) sequences (`👨‍💻` is `👨` + `U+200D` + `💻`);
- always builds messages the same way (`emoji.value() + " " + message`).

### A Related Trap: `length` Is Not the Width on Screen
Even with `U+FE0F` fixed, don't use `String.length()` or a byte count to pad or truncate text. JavaScript/TypeScript and Java strings are made of **UTF-16 code units**, and most emojis need **two** of them (a *surrogate pair*).
- `"👨‍💻".length` is **5** in JS and Java (two surrogate pairs plus the ZWJ), but it takes **2 columns** on screen.
- `\x1b[31m` has length 5, but takes **0 columns**.

**Fix:** to align columns or truncate text:
1. Remove the ANSI sequences first.
2. Go through **grapheme clusters** (what a user sees as one character, for example `👨‍💻`), not UTF-16 code units. Use `Intl.Segmenter` in JS, or `BreakIterator` / `wcwidth` helpers in Java/Python.
3. Check the result in a real terminal. IDE consoles like IntelliJ's Run window don't always keep color emojis and ZWJ sequences (`👨‍💻`) on a strict grid, while real terminals (iTerm2, macOS Terminal, Ghostty, VHS) do.

![Emoji: bad vs. good alignment and spacing](https://raw.githubusercontent.com/Kobee1203/cli-example/main/recordings/emoji-bad-vs-good.gif)

*Missing vs. normalized `U+FE0F`.*

**Code in the repo:**
- Shared helpers: [emoji.ts](https://github.com/Kobee1203/cli-example/blob/main/typescript/src/utils/emoji.ts) | [Emoji.java](https://github.com/Kobee1203/cli-example/blob/main/java/src/main/java/com/example/cli/utils/Emoji.java) · [Emojis.java](https://github.com/Kobee1203/cli-example/blob/main/java/src/main/java/com/example/cli/utils/Emojis.java)
- Bad and good: [TypeScript `emoji/`](https://github.com/Kobee1203/cli-example/tree/main/typescript/src/emoji) · [Java `emoji/`](https://github.com/Kobee1203/cli-example/tree/main/java/src/main/java/com/example/cli/emoji)

---

## 4. A Progress Bar That Works Everywhere

A progress bar looks like a 10-line loop with `\r`. In schema-org-java, I had to fix **six problems** before it worked in macOS Terminal, iTerm2, IntelliJ IDEA, and Maven:

**1. Ghost characters (`\r` vs `\r\x1b[K` vs `\r\x1b[2K`)**

`\r` only moves the cursor back to column 0. It doesn't erase anything. If step 1 prints `Analyzing long_descriptor_name.json` and step 2 prints `Done`, you see `Doneizing long_descriptor_name.json`. `\x1b[K` erases from the cursor to the end of the line, which works only if the cursor is where you expect.

**Fix:** use `\r\x1b[2K`. `\x1b[2K` erases the whole line, wherever the cursor is.

```typescript
process.stderr.write(`\r${bar} ${task}`);        // ❌ leaves ghost characters
process.stderr.write(`\r\x1b[2K${bar} ${task}`); // ✅ wipes the whole line first
```

**2. Hidden cursor and `Ctrl+C` (`\x1b[?25l` / `\x1b[?25h`)**

Hiding the cursor during the animation removes flicker. But imagine the user presses `Ctrl+C` in the middle of the work: your program stops, the cursor is still hidden, and the shell prompt comes back without it. The same happens if an exception crashes the app.

**Fix:** show the cursor again (`\x1b[?25h`) on every way out:
- in a `finally` block;
- in a **shutdown hook** (code the runtime runs when the process exits: `Runtime.addShutdownHook` in Java, `process.on('exit')` in Node);
- in handlers for **`SIGINT`** (the signal sent by `Ctrl+C`) and **`SIGTERM`** (the "please stop" signal sent by `kill` or by a CI runner).

**3. Logging frameworks and `flush()`**

My first progress bar went through a logging framework (Logback). It added timestamps and prefixes, buffered the output, and added newlines, so single-line updates were impossible.

**Fix:** write directly to the stream, and flush: `System.err.print` + `System.err.flush()` in Java, `process.stderr.write` in Node.

**4. Verbose mode and non-terminal output**

With `--verbose`, your app prints debug logs on several lines while the bar is active. The logs and the `\r\x1b[2K` redraws overwrite each other. And when the output is not a TTY (pipes, CI runners, Maven logs redirected to a file), `\r` animations make no sense at all.

**Fix:** turn off the animated bar in both cases, and print simple lines (`[25%] ...`) or nothing. Write progress to `stderr`.

**5. Too many redraws, and threads**

Redrawing for each item of a 50,000-item loop wastes CPU and floods the terminal.

**Fix:** redraw only when the integer percentage changes (or at most 10–15 times per second), and always at 100%. If several threads update the bar, protect it with a lock (`synchronized` or a mutex).

**6. Lines longer than the terminal**

If `bar + percentage + taskName` is 95 characters and the terminal has 80 columns, the line wraps onto a second row. At the next update, `\r\x1b[2K` clears only that second row. The first row stays, and a new bar is printed again and again down the screen.

**Fix:** measure the terminal width and cut the task name to fit in `width - 1`. In my CLI, I add an ellipsis (`…`) at the end, so the user can see the text is not complete.

> **Good to know:**\
> Some recent terminals (Windows Terminal, Ghostty, iTerm2) support **`OSC 9;4`** (*Operating System Command*), which shows a native progress bar on the terminal tab or window. They also support **Synchronized Output** (**DEC private mode 2026**: `\x1b[?2026h` ... `\x1b[?2026l`), which removes flicker when you redraw several lines.

![Progress bar: ghosting vs. clean redrawing vs. libraries](https://raw.githubusercontent.com/Kobee1203/cli-example/main/recordings/progress-bad-vs-good.gif)

*Ghosting vs. clean redrawing vs. libraries.*

**Code in the repo:**
- Bad, good, and with a library: [TypeScript `progress/`](https://github.com/Kobee1203/cli-example/tree/main/typescript/src/progress) (`ora` + `cli-progress`) · [Java `progress/`](https://github.com/Kobee1203/cli-example/tree/main/java/src/main/java/com/example/cli/progress) (`progressbar`)

---

## 5. Four More Pitfalls

### Mixing `stdout` and `stderr`
Imagine a `my-cli` that prints a progress message, then its result:

```typescript
// ❌ Bad: everything goes to stdout
console.log('Fetching records...');
console.log(JSON.stringify({ status: 'ok' }));
```

Piping it into `jq` fails, because `Fetching records...` is not valid JSON. `grep` or any other script would also have to filter the progress message out of the data:

```console
$ my-cli | jq .status
jq: parse error: Invalid numeric literal at line 1, column 9
```

**Fix:** send the progress message to `stderr`:

```typescript
// ✅ Good: progress on stderr, result on stdout
process.stderr.write('Fetching records...\n');
console.log(JSON.stringify({ status: 'ok' }));
```

The message still appears in the terminal, but only the JSON goes through the pipe:

```console
$ my-cli | jq .status
Fetching records...
"ok"
```

`Fetching records...` comes from `stderr` and goes straight to the screen. `jq` receives only `{"status":"ok"}` and prints `"ok"`.

- **`stdout`**: the result, or the main output requested.
- **`stderr`**: progress bars, spinners, warnings, prompts, and debug logs.

Despite its name, `stderr` ("standard error") is not only for errors. Think of it as the stream for **everything that is not the result**. You don't lose anything by using it, because you can redirect it separately: `my-cli 2> errors.log` writes it to a file, and `my-cli 2>&1 | jq .` sends both streams into the pipe. By default, a pipe (`|`) carries only `stdout`.

One Node.js detail: `console.warn` and `console.error` write to `stderr`, but `console.info` and `console.debug` write to **`stdout`**. To make your intent clear, write to the stream directly: `process.stderr.write` in Node, `System.err.println` in Java, `print(..., file=sys.stderr)` in Python.

**Code in the repo:**
- Bad and good: [TypeScript `streams/`](https://github.com/Kobee1203/cli-example/tree/main/typescript/src/streams) · [Java `streams/`](https://github.com/Kobee1203/cli-example/tree/main/java/src/main/java/com/example/cli/streams)

### Ignoring Exit Codes and Standard Flags
Scripts check `$?`: `0` means success, `1` a runtime error, `2` wrong usage or arguments, and `130` interrupted by `SIGINT`.

**Fix:** return the right code, and support the usual flags: `-h`/`--help`, `--version`, `--no-color`, `--verbose`/`--quiet`, and `--` to stop option parsing.

### Prompts That Wait Forever in CI
If your CLI asks a question and nobody can answer (CI, a script, a pipe), it waits forever. Check `stdin.isTTY` (`System.console() != null` in Java) *before* you prompt. IDE Run Consoles are a special case (see the IDE trap in [section 2](#2-colors-without-breaking-users-terminals)): they show ANSI output, but keyboard input in raw mode needs a real PTY.

**Fix:** stop immediately with exit code `2`, and tell the user which flag to use (for example `--target prod --yes`). In IntelliJ IDEA, run the program in the integrated *Terminal* tab.

### Old Windows Consoles
Old Windows consoles (`cmd.exe`) don't use UTF-8 and don't enable ANSI processing by default. Libraries like JLine 4, `chalk`, and `rich` handle this for you.

**Fix:** test your CLI in a real shell *and* in your IDE or build tool, because they all behave a little differently (line buffering, cursor movement, emoji width).

---

## 6. Use Existing Libraries

Building things from scratch shows you *why* they break. For a real project, use libraries that already handle Windows, TTY edge cases, terminal resizing, and accessibility. These are the ones I would start with:

- **JavaScript / TypeScript**: `yargs` (arguments), `chalk` (colors), `ora` and `cli-progress` (spinners and progress bars), `@clack/prompts` (prompts).
- **Java**: `picocli` (arguments), `JLine` (colors, prompts, terminal handling), `me.tongfei:progressbar` (progress bars).
- **Python**: `click` or `typer` (arguments), `rich` (colors and progress bars), `questionary` (prompts).

The full list, by category and language, is in [LIBRARIES.md](https://github.com/Kobee1203/cli-example/blob/main/LIBRARIES.md).

You can see how short a complete CLI becomes when you combine them:
- **TypeScript (`yargs` + `@clack/prompts` + `ora` + `chalk`)**: [typescript/src/cli/with-lib.ts](https://github.com/Kobee1203/cli-example/blob/main/typescript/src/cli/with-lib.ts)
- **Java (`picocli` + `ProgressTracker`)**: [java/src/main/java/com/example/cli/cli/CliWithLib.java](https://github.com/Kobee1203/cli-example/blob/main/java/src/main/java/com/example/cli/cli/CliWithLib.java)

---

## Conclusion

A terminal looks simple, but each terminal, IDE console, and CI runner handles the same bytes a little differently. Most pitfalls in this article have the same cause: code that works in the place where you tried it, and breaks somewhere else. What helped me:

- **Test in several real environments**: your usual terminal, your IDE console, your build tool, a pipe, and CI.
- **Keep the result and the messages apart**: data on `stdout`, everything else on `stderr`.
- **Always restore the terminal**: reset the colors and show the cursor again, on every way out.
- **Use a library when you can**, and build from scratch only to understand what it does.

This also applies to code written with the help of AI. It will often work in the terminal where you try it. Run it in the other places too, and use the checklist at the top of this article as a review list.

The code of all the examples is in the [companion repository](https://github.com/Kobee1203/cli-example). A ⭐ is welcome, and I'd like to know in the comments which pitfall you met.

---

## Further Reading and References

- [Build your own Command Line with ANSI escape codes](https://www.lihaoyi.com/post/BuildyourownCommandLinewithANSIescapecodes.html): Li Haoyi's walkthrough of ANSI sequences and raw-mode terminal input.
- [ANSI Color Code Generator](https://ansi-generator.pages.dev/): an interactive tool to pick colors and text styles and get the matching ANSI codes.
- [ANSI Escape Sequences Gist](https://gist.github.com/fnky/458719343aabd01cfb17a3a4f7296797): a cheat sheet of CSI, SGR, cursor, and screen sequences.
- [Command Line Interface Guidelines (clig.dev)](https://clig.dev/): an open-source guide to CLI design and conventions.
- [12 Factor CLI Apps](https://medium.com/@jdxcode/12-factor-cli-apps-dd3c227a0e46): principles for maintainable CLIs, by Jeff Dickey.
- [NO_COLOR](https://no-color.org/) & [FORCE_COLOR](https://force-color.org/): the community standards to control colored output.
- [XTerm Control Sequences](https://invisible-island.net/xterm/ctlseqs/ctlseqs.html): the full reference for CSI, OSC (including `OSC 9;4`), and DEC private modes.
- [Unicode Technical Standard #51 (Unicode Emoji)](https://unicode.org/reports/tr51/): the specification for emoji vs. text presentation (`U+FE0F` / `U+FE0E`).
- [POSIX Utility Conventions](https://pubs.opengroup.org/onlinepubs/9699919799/basedefs/V1_chap12.html): the standard conventions for options, arguments, and `--`.
