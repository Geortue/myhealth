package com.myhealth.controller;

import com.myhealth.dao.UserDAO;
import com.myhealth.util.Validator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller for the Sign Up screen.
 * Handles new user registration with full validation.
 */
public class SignupController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;

    private final UserDAO userDAO = new UserDAO();

    /**
     * Handles the Create Account button click.
     * Runs all validation checks before attempting to register.
     */
    @FXML
    private void handleSignup() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        // Validation 
        if (firstName.isEmpty() || lastName.isEmpty()) {
            showError("Please enter your first and last name.");
            return;
        }

        if (!Validator.isValidUsername(username)) {
            showError("Please enter a valid username.");
            return;
        }

        // Password rules
        String passwordError = Validator.getPasswordError(password);
        if (passwordError != null) {
            showError(passwordError);
            return;
        }

        // Confirm password match
        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            confirmPasswordField.clear();
            return;
        }

        // Username uniqueness check
        if (userDAO.usernameExists(username)) {
            showError("Username \"" + username + "\" is already taken. Please choose another.");
            usernameField.clear();
            return;
        }

        // Attempt registration
        boolean success = userDAO.signup(username, password, firstName, lastName);

        if (success) {
            showSuccess("Account created! Redirecting to login...");
            // Short delay then go back to login
            new Thread(() -> {
                try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                javafx.application.Platform.runLater(this::navigateToLogin);
            }).start();
        } else {
            showError("Something went wrong. Please try again.");
        }
    }

    // Navigates back to the Login screen.
    @FXML
    private void handleGoToLogin() {
        navigateToLogin();
    }

    private void navigateToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/myhealth/login.fxml")
            );
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 1000, 1000));
            stage.setTitle("MyHealth - Login");
        } catch (Exception e) {
            showError("Could not return to login screen.");
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #e74c3c;");
        messageLabel.setText(message);
    }

    private void showSuccess(String message) {
        messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #27ae60;");
        messageLabel.setText(message);
    }
}