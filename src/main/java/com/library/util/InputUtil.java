package com.library.util;

import java.util.Scanner;

public final class InputUtil {
    private static final Scanner SCANNER = new Scanner(System.in);

    private InputUtil() {
    }

    public static String readLine(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        if (!SCANNER.hasNextLine()) {
            System.out.println();
            return null;
        }
        return SCANNER.nextLine().trim();
    }

    public static int readChoice(String prompt) {
        String raw = readLine(prompt);
        if (raw == null) {
            return 0;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException exception) {
            return -1;
        }
    }
}
