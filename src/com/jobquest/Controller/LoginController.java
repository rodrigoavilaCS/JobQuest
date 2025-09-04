package com.jobquest.Controller;

import com.jobquest.Database.UserDAO;
import com.jobquest.Database.UserWeeklyStatsDAO;
import com.jobquest.User;
import com.jobquest.SessionManager;
import com.jobquest.Util.AchievementManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label signupRedirectLabel;

    @FXML
    public void initialize() {
        loginButton.setOnAction(e -> handleLogin());
        signupRedirectLabel.setOnMouseClicked(this::handleRedirectToSignup);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Please fill out all fields.");
            return;
        }

        User user = UserDAO.login(username, password);
        AchievementManager.evaluate(user);

        if (user != null) {
            SessionManager.setCurrentUser(user);
            SessionManager.saveSession(user.getUsername());
            UserWeeklyStatsDAO.createWeeklyStatsIfNotExists(user.getUsername());
            redirectToHome();
        }
        else {
            showAlert(Alert.AlertType.ERROR, "Invalid username or password.");
            return;
        }
    }

    private void handleRedirectToSignup(MouseEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/jobquest/view/SignupView.fxml"));
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void redirectToHome() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/jobquest/view/MainView.fxml"));
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
