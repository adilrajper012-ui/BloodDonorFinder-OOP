package blooddonor.util;

import java.util.Scanner;

/**
 * ConsoleUtil — Reusable console I/O helpers.
 * Keeps all Scanner and formatting logic in one place (DRY principle).
 */
public final class ConsoleUtil {

    public static final Scanner SCANNER = new Scanner(System.in);

    private static final String LINE_THICK =
        "═══════════════════════════════════════════════════════════════";
    private static final String LINE_THIN  =
        "───────────────────────────────────────────────────────────────";

    private ConsoleUtil() {}

    public static void header(String title) {
        System.out.println();
        System.out.println("  " + LINE_THICK);
        System.out.printf ("    🩸  %-55s%n", title);
        System.out.println("  " + LINE_THICK);
    }

    public static void subHeader(String title) {
        System.out.println();
        System.out.println("  " + LINE_THIN);
        System.out.printf ("    %s%n", title);
        System.out.println("  " + LINE_THIN);
    }

    public static void success(String msg) {
        System.out.println("  ✔  " + msg);
    }

    public static void error(String msg) {
        System.out.println("  ✘  ERROR: " + msg);
    }

    public static void warn(String msg) {
        System.out.println("  ⚠  " + msg);
    }

    public static void info(String msg) {
        System.out.println("  ℹ  " + msg);
    }

    public static void divider() {
        System.out.println("  " + LINE_THIN);
    }

    /** Read a non-blank string from the user. Reprompts if blank. */
    public static String readRequired(String prompt) {
        while (true) {
            System.out.print("  » " + prompt + ": ");
            String val = SCANNER.nextLine().trim();
            if (!val.isBlank()) return val;
            warn("This field is required. Please enter a value.");
        }
    }

    /** Read a string (may be blank/optional). */
    public static String readOptional(String prompt) {
        System.out.print("  » " + prompt + " (optional): ");
        return SCANNER.nextLine().trim();
    }

    /** Read an integer with reprompt on bad input. */
    public static int readInt(String prompt) {
        while (true) {
            System.out.print("  » " + prompt + ": ");
            String line = SCANNER.nextLine().trim();
            try { return Integer.parseInt(line); }
            catch (NumberFormatException e) { warn("Please enter a valid number."); }
        }
    }

    /** Read an integer within [min, max]. */
    public static int readIntRange(String prompt, int min, int max) {
        while (true) {
            int val = readInt(prompt + " [" + min + "-" + max + "]");
            if (val >= min && val <= max) return val;
            warn("Please enter a number between " + min + " and " + max + ".");
        }
    }

    /** Pause and wait for Enter. */
    public static void pause() {
        System.out.print("\n  Press ENTER to continue...");
        SCANNER.nextLine();
    }

    /** Yes/No confirmation. Returns true for Y. */
    public static boolean confirm(String prompt) {
        System.out.print("  » " + prompt + " [Y/N]: ");
        String input = SCANNER.nextLine().trim();
        return input.equalsIgnoreCase("y") || input.equalsIgnoreCase("yes");
    }

    /** Print a blank line. */
    public static void blank() { System.out.println(); }
}
