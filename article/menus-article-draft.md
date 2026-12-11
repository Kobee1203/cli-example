<!--
Raw material for a separate article about interactive menus and keyboard navigation.
It was removed from building-your-own-cli.md to keep that article shorter.
It is a verbatim copy of the old section 5 and has not been rewritten yet.
Related files: recordings/menu-demo.tape / menu-demo.gif, typescript/src/menu/, java/src/main/java/com/example/cli/menu/.
Pitfall about prompts in CI (stdin.isTTY, exit code 2) was kept in the main article (section 5, "Prompts That Wait Forever in CI").
-->

## 5. Interactive Menus and Keyboard Navigation

If you build an arrow-key menu from scratch, you see how much work the terminal usually does for you.

### Cooked Mode vs. Raw Mode
By default, a terminal is in **canonical ("cooked") mode**: the OS keeps the keystrokes in a buffer until `Enter`, prints `^[[A` when you press `↑`, and handles `Backspace` and `Ctrl+C` before your program sees anything.

For an arrow-key menu, you need **raw mode**: your program receives each keystroke immediately, without any processing.
- In **Node.js / TypeScript**, `process.stdin.setRawMode(true)` works on macOS, Linux, and Windows.
- In **Java**, the JDK has no cross-platform raw-mode API (from scratch, you run `stty`, which doesn't work on Windows). This is why Java CLIs usually use **JLine**.

### Four Keyboard and Menu Traps

**1. Escape sequences and the `Esc` key**

The `↑` key doesn't send one character. It sends 3 bytes: `\x1b[A` (normal mode) or `\x1bOA` (application mode). The `Esc` key sends only `\x1b`. So when your program reads `\x1b`, it can't know if it's `Esc` or the start of an arrow key.

**Fix:** wait a short time for the next bytes (about 50 ms). Libraries like JLine do this.

**2. `Ctrl+C` doesn't stop the program anymore**

In raw mode, `Ctrl+C` is just the byte **`0x03`**, not a `SIGINT`. If you don't check for `\x03`, the user can't leave your menu.

**Fix:** handle `\x03` yourself, and restore the terminal before you exit.

**3. Redrawing the menu**

For a small prompt, move the cursor up `N` lines (`\x1b[<N>A\r`), clear to the end of the screen (`\x1b[J`), and erase the menu after the selection. For a full-screen TUI (Terminal User Interface, like `htop` or `k9s`), use the **alternate screen buffer** (`\x1b[?1049h` to enter, `\x1b[?1049l` to leave), so the user's scrollback is kept.

**4. CI and non-TTY**

If there is no user to answer, a prompt waits forever. Check `stdin.isTTY` (`System.console() != null` in Java) *before* you prompt. IDE Run Consoles are a special case (see the IDE trap in [section 2](#2-colors-without-breaking-users-terminals)): they show ANSI output, but **raw-mode navigation needs a real PTY**.

**Fix:** stop immediately with exit code `2`, and tell the user which flag to use (for example `--target prod --yes`). In IntelliJ IDEA, run the program in the integrated *Terminal* tab.

![Menus: raw-mode arrow navigation and @clack/prompts](https://raw.githubusercontent.com/Kobee1203/cli-example/main/recordings/menu-demo.gif)

*Raw-mode arrow navigation and `@clack/prompts` in action.*

**Code in the repo:**
- Bad, good, and with a library: [TypeScript `menu/`](https://github.com/Kobee1203/cli-example/tree/main/typescript/src/menu) (`@clack/prompts`) · [Java `menu/`](https://github.com/Kobee1203/cli-example/tree/main/java/src/main/java/com/example/cli/menu) (`stty`, then `JLine 4`)
