package com.example.cli.streams;

/**
 * ❌ BAD: Mixing human status logs and machine-readable JSON on System.out.
 *
 * Piping `mvn -q exec:java -Dexec.args="streams-bad" | jq .` breaks immediately
 * because progress lines pollute stdout.
 */
public final class StreamsBad {

    private StreamsBad() {
    }

    public static void main(String[] args) {
        System.out.println("Fetching records...");
        System.out.println("50% done...");
        System.out.println("{\"status\":\"ok\",\"items\":[\"a\",\"b\",\"c\"]}");
        System.out.println("Done!");
    }
}
