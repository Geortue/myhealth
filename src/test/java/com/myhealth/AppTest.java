package com.myhealth;

import com.myhealth.dao.DatabaseManager;
import com.myhealth.dao.UserDAO;
import com.myhealth.model.User;
import com.myhealth.util.PasswordUtils;
import com.myhealth.util.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 test cases for MyHealth application.
 * Tests cover validation logic, password hashing,
 * user registration, and login backend logic.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AppTest {

    private static UserDAO userDAO;

    /**
     * Initialises the database and UserDAO once before all tests run.
     */
    @BeforeAll
    static void setup() {
        DatabaseManager.getInstance(); // creates tables if not exist
        userDAO = new UserDAO();

        // Register a test user to use in login tests
        // If already exists from a previous run, signup returns false
        userDAO.signup("testuser_junit", "Test@1234", "Test", "User");
    }

    /**
     * Closes the database connection after all tests complete.
     */
    @AfterAll
    static void teardown() {
        DatabaseManager.getInstance().closeConnection();
    }

    // ─────────────────────────────────────────────────────────────────
    // Test 1: Password validation — valid password
    // ─────────────────────────────────────────────────────────────────

    /**
     * A password with uppercase, digit, and special character should be valid.
     */
    @Test
    @org.junit.jupiter.api.Order(1)
    void testValidPassword() {
        assertTrue(
            Validator.isValidPassword("Hello@123"),
            "Password with uppercase, digit, and special char should be valid."
        );
    }

    // ─────────────────────────────────────────────────────────────────
    // Test 2: Password validation — invalid passwords
    // ─────────────────────────────────────────────────────────────────

    /**
     * Passwords missing required character types should be invalid.
     */
    @Test
    @org.junit.jupiter.api.Order(2)
    void testInvalidPasswords() {
        // Too short
        assertFalse(
            Validator.isValidPassword("Ab@1"),
            "Password under 8 characters should be invalid."
        );

        // No uppercase
        assertFalse(
            Validator.isValidPassword("hello@123"),
            "Password without uppercase should be invalid."
        );

        // No digit
        assertFalse(
            Validator.isValidPassword("Hello@abc"),
            "Password without a digit should be invalid."
        );

        // No special character
        assertFalse(
            Validator.isValidPassword("Hello1234"),
            "Password without a special character should be invalid."
        );

        // Null input
        assertFalse(
            Validator.isValidPassword(null),
            "Null password should be invalid."
        );
    }

    // ─────────────────────────────────────────────────────────────────
    // Test 3: Note word count validation
    // ─────────────────────────────────────────────────────────────────

    /**
     * Notes within 50 words should be valid; over 50 words should be invalid.
     */
    @Test
    @org.junit.jupiter.api.Order(3)
    void testNoteValidation() {
        // Under 250 chars and under 50 space-parts — valid
        assertTrue(Validator.isValidNote("This is a short note."),
            "Short note should be valid.");

        // Exactly 249 characters — valid
        String chars249 = "a".repeat(249);
        assertTrue(Validator.isValidNote(chars249),
            "249 character note should be valid.");

        // Exactly 250 characters — invalid
        String chars250 = "a".repeat(250);
        assertFalse(Validator.isValidNote(chars250),
            "250 character note should be invalid.");

        // 49 space-separated parts — valid
        String fortyNineParts = "word ".repeat(48).trim() + " word"; // 49 parts
        assertTrue(Validator.isValidNote(fortyNineParts),
            "49 space-separated parts should be valid.");

        // 50 space-separated parts — invalid
        String fiftyParts = "word ".repeat(49).trim() + " word"; // 50 parts
        assertFalse(Validator.isValidNote(fiftyParts),
            "50 space-separated parts should be invalid.");

        // Empty note — valid (optional field)
        assertTrue(Validator.isValidNote(""),
            "Empty note should be valid.");

        // Null note — valid
        assertTrue(Validator.isValidNote(null),
            "Null note should be valid.");
    }
    // ─────────────────────────────────────────────────────────────────
    // Test 4: Health field validation
    // ─────────────────────────────────────────────────────────────────
    /**
     * Validates weight, temperature, and blood pressure formats.
     */
    @Test
    @org.junit.jupiter.api.Order(4)
    void testHealthFieldValidation() {
        // Weight
        assertTrue(Validator.isValidWeight("65"),"Integer weight should be valid.");
        assertTrue(Validator.isValidWeight("65.5"),"Decimal weight should be valid.");
        assertTrue(Validator.isValidWeight(""),"Empty weight should be valid.");
        assertFalse(Validator.isValidWeight("65kg"),"Weight with unit should be invalid.");
        assertFalse(Validator.isValidWeight("sixty"),"Text weight should be invalid.");

        // Temperature
        assertTrue(Validator.isValidTemperature("36"),"Integer temp should be valid.");
        assertTrue(Validator.isValidTemperature("36.8"),"Decimal temp should be valid.");
        assertTrue(Validator.isValidTemperature(""),"Empty temp should be valid.");
        assertFalse(Validator.isValidTemperature("36.8°C"),"Temp with unit should be invalid.");
        assertFalse(Validator.isValidTemperature("normal"),"Text temp should be invalid.");

        // Blood pressure
        assertTrue(Validator.isValidBloodPressure("120/80"),"Standard BP should be valid.");
        assertTrue(Validator.isValidBloodPressure("135/90"),"Another BP should be valid.");
        assertTrue(Validator.isValidBloodPressure(""),"Empty BP should be valid.");
        assertFalse(Validator.isValidBloodPressure("120 over 80"),"Text BP should be invalid.");
        assertFalse(Validator.isValidBloodPressure("120/80 mmHg"),"BP with unit should be invalid.");
        assertFalse(Validator.isValidBloodPressure("high"),"Text-only BP should be invalid.");
    }
    // ─────────────────────────────────────────────────────────────────
    // Test 5: Password hashing
    // ─────────────────────────────────────────────────────────────────

    /**
     * Hashed password should not equal plaintext,
     * and verify() should correctly match the hash.
     */
    @Test
    @org.junit.jupiter.api.Order(5)
    void testPasswordHashing() {
        String plaintext = "MyPassword@99";
        String hashed = PasswordUtils.hash(plaintext);

        // Hash should not be the same as plaintext
        assertNotEquals(
            plaintext, hashed,
            "Hashed password should not equal the plaintext."
        );

        // Hash should be a 64-character SHA-256 hex string
        assertEquals(
            64, hashed.length(),
            "SHA-256 hash should be 64 hex characters long."
        );

        // verify() should return true for correct password
        assertTrue(
            PasswordUtils.verify(plaintext, hashed),
            "verify() should return true for the correct password."
        );

        // verify() should return false for wrong password
        assertFalse(
            PasswordUtils.verify("WrongPassword@1", hashed),
            "verify() should return false for the wrong password."
        );
    }

    // ─────────────────────────────────────────────────────────────────
    // Test 6: Username uniqueness check
    // ─────────────────────────────────────────────────────────────────

    /**
     * usernameExists() should return true for a registered user
     * and false for one that doesn't exist.
     */
    @Test
    @org.junit.jupiter.api.Order(6)
    void testUsernameUniqueness() {
        // "testuser_junit" was registered in @BeforeAll
        assertTrue(
            userDAO.usernameExists("testuser_junit"),
            "usernameExists() should return true for an existing user."
        );

        // This username should not exist
        assertFalse(
            userDAO.usernameExists("this_user_does_not_exist_xyz"),
            "usernameExists() should return false for a non-existent user."
        );
    }

    // ─────────────────────────────────────────────────────────────────
    // Test 7: Login validation
    // ─────────────────────────────────────────────────────────────────

    /**
     * login() should return a User for valid credentials
     * and null for invalid credentials.
     */
    @Test
    @org.junit.jupiter.api.Order(7)
    void testLoginValidation() {
        // Valid credentials — should return a User object
        User user = userDAO.login("testuser_junit", "Test@1234");
        assertNotNull(
            user,
            "login() should return a User for valid credentials."
        );
        assertEquals(
            "testuser_junit", user.getUsername(),
            "Returned user should have the correct username."
        );
        assertEquals(
            "Test", user.getFirstName(),
            "Returned user should have the correct first name."
        );

        // Wrong password — should return null
        User wrongPass = userDAO.login("testuser_junit", "WrongPass@1");
        assertNull(
            wrongPass,
            "login() should return null for an incorrect password."
        );

        // Non-existent username — should return null
        User noUser = userDAO.login("nobody_xyz", "Test@1234");
        assertNull(
            noUser,
            "login() should return null for a non-existent username."
        );
    }
}