package com.example.cli.menu;

import java.util.List;
import java.util.Scanner;

/**
 * ❌ BAD: Naive Scanner-based menu in Java.
 *
 * Pitfalls demonstrated:
 * 1. Forces the user to type a number and press Enter.
 * 2. Arrow keys echo raw ANSI garbage like `^[[A` directly into the prompt.
 * 3. Fails with NoSuchElementException or blocks if stdin is closed/non-TTY without a guard.
 */
public final class MenuBad {

    private MenuBad() {
    }

    public static void main(String[] args) {
        List<String> options = List.of("Development", "Staging", "Production");

        System.out.println("=== BAD Menu Example (Java) ===");
        for (int i = 0; i < options.size(); i++) {
            System.out.printf("  %d) %s%n", i + 1, options.get(i));
        }
        System.out.print("Choose an option (try pressing arrow keys!): ");

        try (Scanner scanner = new Scanner(System.in)) {
            String line = scanner.nextLine().trim();
            int index = Integer.parseInt(line) - 1;
            System.out.println("Selected: " + options.get(index));
        }
    }
}
