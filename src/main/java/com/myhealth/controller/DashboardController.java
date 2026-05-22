package com.myhealth.controller;

import com.myhealth.dao.HealthRecordDAO;
import com.myhealth.dao.UserDAO;
import com.myhealth.model.HealthRecord;
import com.myhealth.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Controller for the Dashboard screen.
 * Handles viewing, creating, editing, deleting, and exporting health records.
 */
public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label subLabel;
    @FXML private Label messageLabel;
    @FXML private VBox  recordsContainer;

    private User currentUser;
    private final UserDAO userDAO = new UserDAO();
    private final HealthRecordDAO recordDAO = new HealthRecordDAO();

    /**
     * Called by LoginController after a successful login.
     * Sets the current user and loads their data.
     *
     * @param user the logged-in User
     */
    public void initUser(User user) {
        this.currentUser = user;
        updateWelcomeMessage();
        loadRecords();
    }

    // Welcome 

    private void updateWelcomeMessage() {
        welcomeLabel.setText("Welcome, " + currentUser.getFirstName()
                             + " " + currentUser.getLastName() + "!");
        subLabel.setText("Here are your health records.");
    }

    // Records 

    /**
     * Loads all records for the current user and renders them as cards.
     */
    private void loadRecords() {

    }

    // New Record 
    @FXML
    private void handleNewRecord() {

    }

    // Edit Record 

    private void handleEditRecord(HealthRecord record) {
        
    }

    // Delete Record

    private void handleDeleteRecord(HealthRecord record) {

    }

    // Export Records 

    @FXML
    private void handleExport() {
        
    }

    // Edit Profile 

    @FXML
    private void handleEditProfile() {
 
    }

    // Change Password 

    @FXML
    private void handleChangePassword() {
 
    }

    // Logout 

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/myhealth/login.fxml")
            );
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 500, 500));
            stage.setTitle("MyHealth - Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}