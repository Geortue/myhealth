package com.myhealth;

import com.myhealth.dao.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Initialise database on startup
        DatabaseManager.getInstance();

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/com/myhealth/login.fxml")
        );
        stage.setScene(new Scene(loader.load(), 500, 500));
        stage.setTitle("MyHealth - Login");
        stage.setResizable(false);

        // Close DB connection cleanly when window is closed
        stage.setOnCloseRequest(e -> DatabaseManager.getInstance().closeConnection());

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}