# Java CLI Examples (Maven, Java 21+)

All examples target Java 21 LTS and use the latest releases of **Picocli** (`4.7.7`), **JLine** (`4.7.1`), **ProgressBar** (`0.10.2`), and **JUnit** (`6.1.3`).

## Setup & Tests

```bash
mvn test
```

## Runnable Examples

Run any example via `Main`:

```bash
mvn -q compile exec:java -Dexec.args="<demo>"
```

| Topic | ❌ Bad | ✅ Good (Pure ANSI) | ✅ Good (With Library) |
| :--- | :--- | :--- | :--- |
| **Colors** | `colors-bad` | `colors-good` | `colors-lib` (JLine 4) |
| **Emojis & Width** | `emoji-bad` | `emoji-good` | — |
| **Progress Bar** | `progress-bad` | `progress-good` | `progress-lib` (`me.tongfei:progressbar`) |
| **Interactive Menu** | `menu-bad` | `menu-good` (`stty` Unix/macOS) | `menu-lib` (JLine 4) |
| **Streams (`stdout`/`stderr`)** | `streams-bad` | `streams-good` | — |
| **Full Mini-CLI** | — | — | `cli-lib deploy --help` |

> **Note for Java 22+ & JLine 4**: JLine 4 uses Java's FFM/JNI native terminal access. When running JLine examples interactively outside Maven, or if your JVM warns about restricted native methods, pass `--enable-native-access=ALL-UNNAMED`.
