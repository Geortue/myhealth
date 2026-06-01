package com.myhealth.controller;

import com.myhealth.dao.UserDAO;
import com.myhealth.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller for the Login screen.
 * Handles user authentication and navigation to signup.
 */
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final UserDAO userDAO = new UserDAO();

    /**
     * Handles the Login button click.
     * Validates credentials and navigates to dashboard on success.
     */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Basic empty field check
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        // Attempt login via DAO
        User user = userDAO.login(username, password);

        if (user == null) {
            showError("Incorrect username or password. Please try again.");
            passwordField.clear();
            return;
        }

        // Success — go to dashboard
        navigateToDashboard(user);
    }

    // Navigates to the Sign Up screen.
    @FXML
    private void handleGoToSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/myhealth/signup.fxml")
            );
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 1000, 1000));
            stage.setTitle("MyHealth - Sign Up");
        } catch (Exception e) {
            showError("Could not load signup screen.");
            e.printStackTrace();
        }
    }

    // Navigates to the Dashboard screen, passing the logged-in user.
    private void navigateToDashboard(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/myhealth/dashboard.fxml")
            );
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 1000, 1000));
            stage.setTitle("MyHealth - Dashboard");

            // Pass the logged-in user to the dashboard controller
            DashboardController controller = loader.getController();
            controller.initUser(user);

        } catch (Exception e) {
            showError("Could not load dashboard.");
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }
}