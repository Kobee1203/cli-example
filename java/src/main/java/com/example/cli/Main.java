package com.example.cli;

import com.example.cli.cli.CliWithLib;
import com.example.cli.colors.ColorsBad;
import com.example.cli.colors.ColorsGood;
import com.example.cli.colors.ColorsWithLib;
import com.example.cli.emoji.EmojiBad;
import com.example.cli.emoji.EmojiGood;
import com.example.cli.menu.MenuBad;
import com.example.cli.menu.MenuGood;
import com.example.cli.menu.MenuWithLib;
import com.example.cli.progress.ProgressBad;
import com.example.cli.progress.ProgressGood;
import com.example.cli.progress.ProgressWithLib;
import com.example.cli.streams.StreamsBad;
import com.example.cli.streams.StreamsGood;

import java.util.Arrays;

/**
 * Dispatcher entry point for running any CLI example via Maven:
 * {@code mvn -q exec:java -Dexec.args="progress-good"}
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String demo = args[0];
        String[] remaining = Arrays.copyOfRange(args, 1, args.length);

        switch (demo) {
            case "colors-bad" -> ColorsBad.main(remaining);
            case "colors-good" -> ColorsGood.main(remaining);
            case "colors-lib" -> ColorsWithLib.main(remaining);
            case "emoji-bad" -> EmojiBad.main(remaining);
            case "emoji-good" -> EmojiGood.main(remaining);
            case "progress-bad" -> ProgressBad.main(remaining);
            case "progress-good" -> ProgressGood.main(remaining);
            case "progress-lib" -> ProgressWithLib.main(remaining);
            case "menu-bad" -> MenuBad.main(remaining);
            case "menu-good" -> MenuGood.main(remaining);
            case "menu-lib" -> MenuWithLib.main(remaining);
            case "streams-bad" -> StreamsBad.main(remaining);
            case "streams-good" -> StreamsGood.main(remaining);
            case "cli-lib" -> CliWithLib.main(remaining);
            default -> {
                System.err.println("Unknown demo: " + demo);
                printUsage();
                System.exit(2);
            }
        }
    }

    private static void printUsage() {
        System.err.println("""
                Available demos (run with: mvn -q exec:java -Dexec.args="<demo>"):
                  colors-bad     colors-good     colors-lib
                  emoji-bad      emoji-good
                  progress-bad   progress-good   progress-lib
                  menu-bad       menu-good       menu-lib
                  streams-bad    streams-good
                  cli-lib [picocli args...]
                """);
    }
}
