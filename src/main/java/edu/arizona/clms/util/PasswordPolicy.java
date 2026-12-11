/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.util;

import java.security.SecureRandom;

public final class PasswordPolicy {

    public static final String RULE = "At least 8 characters, with a number and a symbol.";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String LETTERS = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKMNPQRSTUVWXYZ";

    private PasswordPolicy() {
    }

    /** Returns a message describing what is wrong, or null when the password is acceptable. */
    public static String problem(String password) {
        if (password == null || password.length() < 8
                || !password.matches(".*\\d.*") || !password.matches(".*[^A-Za-z0-9].*")) {
            return "Use at least 8 characters, including a number and a symbol.";
        }
        return null;
    }

    /** Temporary password for a new account; the user replaces it at first sign-in (SRS 6.2.3). */
    public static String temporary() {
        StringBuilder sb = new StringBuilder("Tmp-");
        for (int i = 0; i < 5; i++) sb.append(LETTERS.charAt(RANDOM.nextInt(LETTERS.length())));
        sb.append(RANDOM.nextInt(90) + 10);
        return sb.toString();
    }
}
