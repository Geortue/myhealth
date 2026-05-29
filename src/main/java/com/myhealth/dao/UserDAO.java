package com.myhealth.dao;

import com.myhealth.model.User;
import com.myhealth.util.PasswordUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for user-related database operations.
 * Implements the DAO design pattern.
 */
public class UserDAO {

    private final Connection connection;

    public UserDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Attempts to log in a user by verifying username and hashed password.
     *
     * @param username the entered username
     * @param password the entered plaintext password
     * @return a User object if credentials are valid, null otherwise
     */
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password");

                // Verify the entered password against the stored hash
                if (PasswordUtils.verify(password, storedHash)) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("first_name"),
                        rs.getString("last_name")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
        }

        return null; // Invalid credentials
    }

    /**
     * Registers a new user in the database.
     * Password is hashed before storage.
     *
     * @param username  unique username
     * @param password  plaintext password (will be hashed)
     * @param firstName user's first name
     * @param lastName  user's last name
     * @return true if signup was successful
     */
    public boolean signup(String username, String password, String firstName, String lastName) {
        String sql = """
                INSERT INTO users (username, password, first_name, last_name)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, PasswordUtils.hash(password)); 
            stmt.setString(3, firstName);
            stmt.setString(4, lastName);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Signup error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks whether a username already exists in the database.
     *
     * @param username the username to check
     * @return true if already taken
     */
    public boolean usernameExists(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return rs.next(); // true if any row found
        } catch (SQLException e) {
            System.err.println("Username check error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates a user's first and last name in the database.
     *
     * @param userId the user's ID
     * @param firstName new first name
     * @param lastName new last name
     * @return true if update was successful
     */
    public boolean updateProfile(int userId, String firstName, String lastName) {
        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setInt(3, userId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Profile update error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates a user's password in the database.
     * New password is hashed before storage.
     *
     * @param userId the user's ID
     * @param newPassword plaintext new password
     * @return true if update was successful
     */
    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, PasswordUtils.hash(newPassword));
            stmt.setInt(2, userId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Password update error: " + e.getMessage());
            return false;
        }
    }
}