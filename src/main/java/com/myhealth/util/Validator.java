package com.myhealth.util;

/**
 * Utility class for input validation logic.
 * Used by controllers and JUnit tests.
 */
public class Validator {

    /**
     * Validates a password:
     * - At least 8 characters
     * - Contains at least one uppercase letter
     * - Contains at least one digit
     * - Contains at least one special character
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) return false;

        boolean hasUpper   = false;
        boolean hasDigit   = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }

        return hasUpper && hasDigit && hasSpecial;
    }

    /**
     * Returns a human-readable reason why a password is invalid.
     * Returns null if the password is valid.
     */
    public static String getPasswordError(String password) {
        if (password == null || password.length() < 8)
            return "Password must be at least 8 characters long.";
        if (!password.chars().anyMatch(Character::isUpperCase))
            return "Password must contain at least one uppercase letter.";
        if (!password.chars().anyMatch(Character::isDigit))
            return "Password must contain at least one number.";
        if (password.chars().allMatch(Character::isLetterOrDigit))
            return "Password must contain at least one special character (e.g. !@#$).";
        return null;
    }

    /**
     * Validates a username — must not be blank.
     */
    public static boolean isValidUsername(String username) {
        return username != null && !username.trim().isEmpty();
    }

    // Counts words in a note string.
    public static int countWords(String note) {
        if (note == null || note.trim().isEmpty()) return 0;
        return note.trim().split("\\s+").length;
    }

    // Validates a health record note is within 50 words.
    public static boolean isValidNote(String note) {
        return countWords(note) <= 50;
    }
}