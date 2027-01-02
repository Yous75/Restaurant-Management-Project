package util;

import java.util.Scanner;

/** One shared keyboard reader for the whole console application. */
public final class Input {
    private static final Scanner SC = new Scanner(System.in);

    private Input() {}

    public static String line() {
        return SC.nextLine().trim();
    }

    public static int readInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(line());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
