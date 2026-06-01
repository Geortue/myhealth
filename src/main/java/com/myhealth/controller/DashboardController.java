package com.myhealth.controller;

import com.myhealth.dao.HealthRecordDAO;
import com.myhealth.dao.UserDAO;
import com.myhealth.model.HealthRecord;
import com.myhealth.model.User;
import com.myhealth.util.Validator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the Dashboard screen.
 * Handles viewing, creating, editing, deleting, and exporting health records.
 */
public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label subLabel;
    @FXML private Label messageLabel;
    @FXML private VBox recordsContainer;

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

    // Welcome Message

    private void updateWelcomeMessage() {
        welcomeLabel.setText("Welcome back, " + currentUser.getFirstName()
                             + " " + currentUser.getLastName());
        subLabel.setText("Last login · " + java.time.LocalDate.now());
    }

    // Records

    /**
     * Loads all records for the current user and renders them as cards.
     */
    private void loadRecords() {
        recordsContainer.getChildren().clear();
        List<HealthRecord> records = recordDAO.getRecordsByUser(currentUser.getId());

        if (records.isEmpty()) {
            Label empty = new Label("No health records yet. Click \"+ New Record\" to add one.");
            empty.setStyle("-fx-text-fill: #46484e; -fx-font-size: 12px; -fx-padding: 20;");
            recordsContainer.getChildren().add(empty);
            return;
        }

        for (HealthRecord record : records) {
            recordsContainer.getChildren().add(buildRecordCard(record));
        }
    }

    /**
     * Builds a styled card VBox for a single health record.
     */
    private VBox buildRecordCard(HealthRecord record) {
        VBox card = new VBox(6);
        card.setStyle("""
                -fx-background-color: #141518;
                -fx-background-radius: 8;
                -fx-border-color: #2a2b30;
                -fx-border-width: 0.5;
                -fx-border-radius: 8;
                -fx-padding: 14;
                """);

        Label dateLabel = new Label(record.getTimeStamp());
        dateLabel.setStyle("""
                -fx-font-size: 11px;
                -fx-font-weight: bold;
                -fx-text-fill: #565860;
                """);

        VBox fields = new VBox(3);
        if (record.getWeight() != null)
            fields.getChildren().add(fieldLabel("Weight", record.getWeight() + " kg"));
        if (record.getTemperature() != null)
            fields.getChildren().add(fieldLabel("Temperature", record.getTemperature() + " °C"));
        if (record.getBloodPressure() != null && !record.getBloodPressure().isEmpty())
            fields.getChildren().add(fieldLabel("Blood Pressure", record.getBloodPressure()));
        if (record.getNote() != null && !record.getNote().isEmpty())
            fields.getChildren().add(fieldLabel("Note", record.getNote()));

        Button editBtn = new Button("Edit");
        editBtn.setStyle("""
                -fx-background-color: transparent;
                -fx-text-fill: #6a9cc8;
                -fx-border-color: #2a3a4a;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-background-radius: 5;
                -fx-font-size: 11px;
                -fx-cursor: hand;
                -fx-padding: 4 12 4 12;
                """);
        editBtn.setOnAction(e -> handleEditRecord(record));

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("""
                -fx-background-color: transparent;
                -fx-text-fill: #c06060;
                -fx-border-color: #3a1f1f;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-background-radius: 5;
                -fx-font-size: 11px;
                -fx-cursor: hand;
                -fx-padding: 4 12 4 12;
                """);
        deleteBtn.setOnAction(e -> handleDeleteRecord(record));

        HBox actions = new HBox(8, editBtn, deleteBtn);

        card.getChildren().addAll(dateLabel, fields, actions);
        return card;
    }

    private Label fieldLabel(String name, String value) {
        Label lbl = new Label(name + ": " + value);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #c8cad0;");
        return lbl;
    }

    // New Record

    @FXML
    private void handleNewRecord() {
        showRecordDialog(null);
    }

    // Edit Record

    private void handleEditRecord(HealthRecord record) {
        showRecordDialog(record);
    }

    /**
     * Shows a dialog for creating or editing a health record.
     *
     * @param existing null for new record, or the record to edit
     */
    private void showRecordDialog(HealthRecord existing) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(existing == null ? "New Health Record" : "Edit Health Record");
        dialog.setResizable(false);

        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 24; -fx-background-color: #0e0f11;");

        Label title = new Label(existing == null ? "New health record" : "Edit health record");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e8eaf0;");

        // Input fields
        TextField weightField = new TextField();
        weightField.setPromptText("e.g. 70.5");
        weightField.setStyle("""
                -fx-background-color: #0e0f11;
                -fx-background-radius: 5;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-text-fill: #c8cad0;
                -fx-prompt-text-fill: #3a3b42;
                -fx-padding: 9 12 9 12;
                -fx-font-size: 12px;
                """);

        TextField tempField = new TextField();
        tempField.setPromptText("e.g. 36.6");
        tempField.setStyle("""
                -fx-background-color: #0e0f11;
                -fx-background-radius: 5;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-text-fill: #c8cad0;
                -fx-prompt-text-fill: #3a3b42;
                -fx-padding: 9 12 9 12;
                -fx-font-size: 12px;
                """);

        TextField bpField = new TextField();
        bpField.setPromptText("e.g. 120/80");
        bpField.setStyle("""
                -fx-background-color: #0e0f11;
                -fx-background-radius: 5;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-text-fill: #c8cad0;
                -fx-prompt-text-fill: #3a3b42;
                -fx-padding: 9 12 9 12;
                -fx-font-size: 12px;
                """);

        TextArea noteArea = new TextArea();
        noteArea.setPromptText("Short note (max 50 words)");
        noteArea.setPrefRowCount(3);
        noteArea.setWrapText(true);
        noteArea.setStyle("""
                -fx-background-color: #0e0f11;
                -fx-background-radius: 5;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-text-fill: #c8cad0;
                -fx-prompt-text-fill: #3a3b42;
                -fx-padding: 9 12 9 12;
                -fx-font-size: 12px;
                """);

        // Pre-fill if editing
        if (existing != null) {
            if (existing.getWeight() != null) weightField.setText(String.valueOf(existing.getWeight()));
            if (existing.getTemperature() != null) tempField.setText(String.valueOf(existing.getTemperature()));
            if (existing.getBloodPressure() != null) bpField.setText(existing.getBloodPressure());
            if (existing.getNote() != null) noteArea.setText(existing.getNote());
        }

        Label errorLbl = new Label("");
        errorLbl.setStyle("-fx-text-fill: #c06060; -fx-font-size: 11px;");
        errorLbl.setWrapText(true);

        Button saveBtn = new Button(existing == null ? "Save Record" : "Update Record");
        saveBtn.setStyle("""
                -fx-background-color: #0e1820;
                -fx-text-fill: #6a9cc8;
                -fx-border-color: #2a3a4a;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-background-radius: 5;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-padding: 8 20 8 20;
                -fx-cursor: hand;
                """);

        saveBtn.setOnAction(e -> {
            // Parse inputs
            Double weight = parseDouble(weightField.getText().trim());
            Double temp   = parseDouble(tempField.getText().trim());
            String bp     = bpField.getText().trim();
            String note   = noteArea.getText().trim();

            // At least one field must be filled
            if (weight == null && temp == null && bp.isEmpty() && note.isEmpty()) {
                errorLbl.setText("Please fill in at least one field.");
                return;
            }

            // Validate weight format
            if (!Validator.isValidWeight(weightField.getText().trim())) {
                errorLbl.setText("Weight must be a numeric value (e.g. 65 or 65.5). Do not include units.");
                return;
            }

            // Validate temperature format
            if (!Validator.isValidTemperature(tempField.getText().trim())) {
                errorLbl.setText("Temperature must be a numeric value (e.g. 36 or 36.8). Do not include units.");
                return;
            }

            // Validate blood pressure format
            if (!Validator.isValidBloodPressure(bp)) {
                errorLbl.setText("Blood pressure must be in format 120/80. Do not include units.");
                return;
            }

            // Validate note
            String noteError = Validator.getNoteError(note);
            if (noteError != null) {
                errorLbl.setText(noteError);
                return;
            }

            boolean success;

            if (existing == null) {
                // Create new record
                HealthRecord newRecord = new HealthRecord(
                    0, currentUser.getId(), weight, temp, bp, note, null
                );
                success = recordDAO.addRecord(newRecord);
            } else {
                // Update existing record
                existing.setWeight(weight);
                existing.setTemperature(temp);
                existing.setBloodPressure(bp);
                existing.setNote(note);
                success = recordDAO.updateRecord(existing);
            }

            if (success) {
                dialog.close();
                loadRecords();
                showMessage(existing == null
                    ? "Record saved successfully."
                    : "Record updated successfully.", false);
            } else {
                errorLbl.setText("Failed to save record. Please try again.");
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("""
                -fx-background-color: transparent;
                -fx-text-fill: #9a9ca4;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-background-radius: 5;
                -fx-font-size: 12px;
                -fx-padding: 8 20 8 20;
                -fx-cursor: hand;
                """);
        cancelBtn.setOnAction(e -> dialog.close());

        HBox buttons = new HBox(10, saveBtn, cancelBtn);

        layout.getChildren().addAll(
            title,
            buildFieldRow("Weight", "kg", weightField),
            buildFieldRow("Temperature", "°C", tempField),
            buildFieldRow("Blood Pressure", "mmHg (e.g. 120/80)", bpField),
            new Label("Note (max 50 words):"),
            noteArea,
            errorLbl,
            buttons
        );

        dialog.setScene(new Scene(layout, 400, 500));
        dialog.showAndWait();
    }

    // Delete Record

    private void handleDeleteRecord(HealthRecord record) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Record");
        confirm.setHeaderText("Delete this health record?");
        confirm.setContentText("Date: " + record.getTimeStamp()
                + "\nThis action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = recordDAO.deleteRecord(record.getId(), currentUser.getId());
            if (success) {
                loadRecords();
                showMessage("Record deleted.", false);
            } else {
                showMessage("Failed to delete record.", true);
            }
        }
    }

    // Export Records

    @FXML
    private void handleExport() {
        List<HealthRecord> records = recordDAO.getRecordsByUser(currentUser.getId());

        if (records.isEmpty()) {
            showMessage("No records to export.", true);
            return;
        }

        // Let user choose file name and location
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Health Records");
        fileChooser.setInitialFileName(currentUser.getUsername() + "_health_records.txt");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );

        Stage stage = (Stage) welcomeLabel.getScene().getWindow();
        var file = fileChooser.showSaveDialog(stage);

        if (file == null) return; // user cancelled

        try (FileWriter writer = new FileWriter(file)) {
            writer.write("MyHealth - Health Records Export\n");
            writer.write("User: " + currentUser.getFirstName()
                         + " " + currentUser.getLastName() + "\n");
            writer.write("=".repeat(40) + "\n\n");

            for (HealthRecord r : records) {
                writer.write("Date: " + r.getTimeStamp() + "\n");
                if (r.getWeight() != null) writer.write("Weight:         " + r.getWeight() + " kg\n");
                if (r.getTemperature() != null) writer.write("Temperature:    " + r.getTemperature() + " °C\n");
                if (r.getBloodPressure() != null && !r.getBloodPressure().isEmpty()) writer.write("Blood Pressure: " + r.getBloodPressure() + "\n");
                if (r.getNote() != null && !r.getNote().isEmpty()) writer.write("Note:           " + r.getNote() + "\n");
                writer.write("\n");
            }

            showMessage("Records exported to: " + file.getName(), false);

        } catch (IOException e) {
            showMessage("Export failed: " + e.getMessage(), true);
        }
    }

    // Edit Profile

    @FXML
    private void handleEditProfile() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Edit Profile");
        dialog.setResizable(false);

        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 24; -fx-background-color: #0e0f11;");

        Label title = new Label("Edit profile");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e8eaf0;");

        TextField firstNameField = new TextField(currentUser.getFirstName());
        firstNameField.setStyle("""
                -fx-background-color: #0e0f11;
                -fx-background-radius: 5;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-text-fill: #c8cad0;
                -fx-prompt-text-fill: #3a3b42;
                -fx-padding: 9 12 9 12;
                -fx-font-size: 12px;
                """);

        TextField lastNameField = new TextField(currentUser.getLastName());
        lastNameField.setStyle("""
                -fx-background-color: #0e0f11;
                -fx-background-radius: 5;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-text-fill: #c8cad0;
                -fx-prompt-text-fill: #3a3b42;
                -fx-padding: 9 12 9 12;
                -fx-font-size: 12px;
                """);

        Label errorLbl = new Label("");
        errorLbl.setStyle("-fx-text-fill: #c06060; -fx-font-size: 11px;");

        Button saveBtn = new Button("Save Changes");
        saveBtn.setStyle("""
                -fx-background-color: #0e1820;
                -fx-text-fill: #6a9cc8;
                -fx-border-color: #2a3a4a;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-background-radius: 5;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-padding: 8 20 8 20;
                -fx-cursor: hand;
                """);

        saveBtn.setOnAction(e -> {
            String firstName = firstNameField.getText().trim();
            String lastName  = lastNameField.getText().trim();

            if (firstName.isEmpty() || lastName.isEmpty()) {
                errorLbl.setText("First and last name cannot be empty.");
                return;
            }

            boolean success = userDAO.updateProfile(
                currentUser.getId(), firstName, lastName
            );

            if (success) {
                currentUser.setFirstName(firstName);
                currentUser.setLastName(lastName);
                updateWelcomeMessage();
                dialog.close();
                showMessage("Profile updated successfully.", false);
            } else {
                errorLbl.setText("Failed to update profile.");
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("""
                -fx-background-color: transparent;
                -fx-text-fill: #9a9ca4;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-background-radius: 5;
                -fx-font-size: 12px;
                -fx-padding: 8 20 8 20;
                -fx-cursor: hand;
                """);
        cancelBtn.setOnAction(e -> dialog.close());

        HBox buttons = new HBox(10, saveBtn, cancelBtn);

        layout.getChildren().addAll(
            title,
            new Label("First Name:"), firstNameField,
            new Label("Last Name:"),  lastNameField,
            errorLbl,
            buttons
        );

        dialog.setScene(new Scene(layout, 400, 500));
        dialog.showAndWait();
    }

    // Change Password

    @FXML
    private void handleChangePassword() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Change Password");
        dialog.setResizable(false);

        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 24; -fx-background-color: #0e0f11;");

        Label title = new Label("Change password");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e8eaf0;");

        PasswordField currentPassField = new PasswordField();
        currentPassField.setPromptText("Enter current password");
        currentPassField.setStyle("""
                -fx-background-color: #0e0f11;
                -fx-background-radius: 5;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-text-fill: #c8cad0;
                -fx-prompt-text-fill: #3a3b42;
                -fx-padding: 9 12 9 12;
                -fx-font-size: 12px;
                """);

        PasswordField newPassField = new PasswordField();
        newPassField.setPromptText("Enter new password");
        newPassField.setStyle("""
                -fx-background-color: #0e0f11;
                -fx-background-radius: 5;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-text-fill: #c8cad0;
                -fx-prompt-text-fill: #3a3b42;
                -fx-padding: 9 12 9 12;
                -fx-font-size: 12px;
                """);

        PasswordField confirmPassField = new PasswordField();
        confirmPassField.setPromptText("Confirm new password");
        confirmPassField.setStyle("""
                -fx-background-color: #0e0f11;
                -fx-background-radius: 5;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-text-fill: #c8cad0;
                -fx-prompt-text-fill: #3a3b42;
                -fx-padding: 9 12 9 12;
                -fx-font-size: 12px;
                """);

        Label errorLbl = new Label("");
        errorLbl.setStyle("-fx-font-size: 11px;");
        errorLbl.setWrapText(true);

        Button saveBtn = new Button("Update Password");
        saveBtn.setStyle("""
                -fx-background-color: #0e1820;
                -fx-text-fill: #6a9cc8;
                -fx-border-color: #2a3a4a;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-background-radius: 5;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-padding: 8 20 8 20;
                -fx-cursor: hand;
                """);

        saveBtn.setOnAction(e -> {
            String current = currentPassField.getText();
            String newPass = newPassField.getText();
            String confirm = confirmPassField.getText();

            // Verify current password
            User check = userDAO.login(currentUser.getUsername(), current);
            if (check == null) {
                errorLbl.setStyle("-fx-text-fill: #c06060; -fx-font-size: 11px;");
                errorLbl.setText("Current password is incorrect.");
                return;
            }

            // Validate new password
            String passError = com.myhealth.util.Validator.getPasswordError(newPass);
            if (passError != null) {
                errorLbl.setStyle("-fx-text-fill: #c06060; -fx-font-size: 11px;");
                errorLbl.setText(passError);
                return;
            }

            if (!newPass.equals(confirm)) {
                errorLbl.setStyle("-fx-text-fill: #c06060; -fx-font-size: 11px;");
                errorLbl.setText("New passwords do not match.");
                return;
            }

            boolean success = userDAO.updatePassword(currentUser.getId(), newPass);
            if (success) {
                errorLbl.setStyle("-fx-text-fill: #5a9a70; -fx-font-size: 11px;");
                errorLbl.setText("Password updated successfully!");
                new Thread(() -> {
                    try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                    javafx.application.Platform.runLater(dialog::close);
                }).start();
            } else {
                errorLbl.setStyle("-fx-text-fill: #c06060; -fx-font-size: 11px;");
                errorLbl.setText("Failed to update password.");
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("""
                -fx-background-color: transparent;
                -fx-text-fill: #9a9ca4;
                -fx-border-color: #2e2f35;
                -fx-border-width: 0.5;
                -fx-border-radius: 5;
                -fx-background-radius: 5;
                -fx-font-size: 12px;
                -fx-padding: 8 20 8 20;
                -fx-cursor: hand;
                """);
        cancelBtn.setOnAction(e -> dialog.close());

        HBox buttons = new HBox(10, saveBtn, cancelBtn);

        layout.getChildren().addAll(
            title,
            new Label("Current Password:"), currentPassField,
            new Label("New Password:"),     newPassField,
            new Label("Confirm Password:"), confirmPassField,
            errorLbl,
            buttons
        );

        dialog.setScene(new Scene(layout, 400, 500));
        dialog.showAndWait();
    }

    // Logout

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/myhealth/login.fxml")
            );
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 1000, 1000));
            stage.setTitle("MyHealth - Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Helpers

    private Double parseDouble(String text) {
        if (text == null || text.isEmpty()) return null;
        try { return Double.parseDouble(text); }
        catch (NumberFormatException e) { return null; }
    }

    private void showMessage(String message, boolean isError) {
        messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: "
            + (isError ? "#c06060" : "#5a9a70") + ";");
        messageLabel.setText(message);
    }

    /**
     * Builds a row with a label, input field, and unit hint side by side.
     */
    private HBox buildFieldRow(String labelText, String unit, TextField field) {
        Label lbl = new Label(labelText + ":");
        lbl.setMinWidth(120);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #c8cad0;");
        Label unitLbl = new Label(unit);
        unitLbl.setStyle("-fx-text-fill: #3a3b42; -fx-font-size: 11px;");
        HBox row = new HBox(8, lbl, field, unitLbl);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        HBox.setHgrow(field, javafx.scene.layout.Priority.ALWAYS);
        return row;
    }
}