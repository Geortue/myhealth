package com.myhealth.util;

/**
 * Utility class for input validation logic.
 * Updated to match revised assignment requirements.
 */
public class Validator {

    /**
     * Validates a password against the assignment requirements:
     * - At least 8 characters
     * - Contains at least one uppercase letter
     * - Contains at least one digit
     * - Contains at least one special character
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasUpper = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (!Character.isLetterOrDigit(c)) {
                hasSpecial = true;
            }
        }

        return hasUpper && hasDigit && hasSpecial;
    }

    /**
     * Returns a human-readable reason why a password is invalid.
     * Returns null if the password is valid.
     */
    public static String getPasswordError(String password) {
        if (password == null || password.length() < 8) {
            return "Password must be at least 8 characters long.";
        }
        if (!password.chars().anyMatch(Character::isUpperCase)) {
            return "Password must contain at least one uppercase letter.";
        }
        if (!password.chars().anyMatch(Character::isDigit)) {
            return "Password must contain at least one number.";
        }
        if (password.chars().allMatch(Character::isLetterOrDigit)) {
            return "Password must contain at least one special character (e.g. !@#$).";
        }
        return null;
    }

    /**
     * Validates a username — must not be blank.
     */
    public static boolean isValidUsername(String username) {
        return username != null && !username.trim().isEmpty();
    }

    // ── Note validation ─────────────────────────────────────

    /**
     * Validates a note against the NEW requirements:
     * (1) Total characters must be less than 250
     * (2) Splitting by single space " " must result in fewer than 50 substrings
     *
     * @param note the note text to validate
     * @return true if valid
     */
    public static boolean isValidNote(String note) {
        if (note == null || note.isEmpty()) {
            return true; // note is optional
        }

        // Check for number of characters (<250)
        if (note.length() >= 250) {
            return false;
        }

        // Check for number of substrings when split by single space (<50)
        String[] parts = note.split(" ", -1); // -1 keeps trailing empty strings
        if (parts.length >= 50) {
            return false;
        }

        return true;
    }

    /**
     * Returns a human-readable error for an invalid note.
     * Returns null if the note is valid.
     */
    public static String getNoteError(String note) {
        if (note == null || note.isEmpty()) {
            return null;
        }

        if (note.length() >= 250) {
            return "Note must be less than 250 characters. " 
                   + "Current: " + note.length() + " characters.";
        }

        String[] parts = note.split(" ", -1);
        if (parts.length >= 50) {
            return "Note must result in fewer than 50 words when split by spaces. " 
                   + "Current: " + parts.length + " parts.";
        }

        return null;
    }

    /**
     * Counts substrings when split by a single space.
     */
    public static int countWords(String note) {
        if (note == null || note.isEmpty()) return 0;
        return note.split(" ", -1).length;
    }

    // ── Health record field validation ─────────────────────────

    /**
     * Validates weight — must be a plain numeric value.
     * Valid: "65", "65.5"   Invalid: "65kg", "sixty five"
     *
     * @param weight the weight string entered by the user
     * @return true if valid or empty
     */
    public static boolean isValidWeight(String weight) {
        if (weight == null || weight.trim().isEmpty()) return true; // optional
        try {
            Double.parseDouble(weight.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validates temperature — must be a plain numeric value.
     * Valid: "36", "36.8"   Invalid: "36.8°C", "normal"
     *
     * @param temperature the temperature string entered by the user
     * @return true if valid or empty
     */
    public static boolean isValidTemperature(String temperature) {
        if (temperature == null || temperature.trim().isEmpty()) return true; // optional
        try {
            Double.parseDouble(temperature.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validates blood pressure — must match format "number/number".
     * Valid: "120/80", "135/90"   Invalid: "120 over 80", "high"
     *
     * @param bp the blood pressure string entered by the user
     * @return true if valid or empty
     */
    public static boolean isValidBloodPressure(String bp) {
        if (bp == null || bp.trim().isEmpty()) return true;
        String trimmed = bp.trim();

        // Must match pattern: digits / digits
        return trimmed.matches("\\d+(\\.\\d+)?/\\d+(\\.\\d+)?");
    }
}