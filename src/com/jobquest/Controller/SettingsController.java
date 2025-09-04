package com.jobquest.Controller;

import com.jobquest.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import java.io.IOException;

public class SettingsController {

    @FXML
    private Button logoutButton;

    @FXML
    private void handleLogout() {
        SessionManager.clearSession();
        SessionManager.clearCurrentUser();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jobquest/view/LoginView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("JobQuest");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
