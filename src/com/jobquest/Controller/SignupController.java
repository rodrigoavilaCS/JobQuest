package com.jobquest.Controller;

import com.jobquest.Database.UserDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;

public class SignupController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button signupButton;

    @FXML
    private Label loginRedirectLabel;

    @FXML
    public void initialize() {
        signupButton.setOnAction(e -> handleSignup());
        loginRedirectLabel.setOnMouseClicked(this::handleRedirectToLogin);
    }

    private void handleSignup() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Please fill out all fields.");
            return;
        }

        if (UserDAO.userExists(username)) {
            showAlert(Alert.AlertType.ERROR, "Username already exists. Please choose another.");
            return;
        }

        UserDAO.createUser(username, password);
        showAlert(Alert.AlertType.INFORMATION, "Account created successfully! Please log in.");

        redirectToLogin();
    }

    private void handleRedirectToLogin(MouseEvent event) {
        redirectToLogin();
    }

    private void redirectToLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/jobquest/view/LoginView.fxml"));
            Stage stage = (Stage) signupButton.getScene().getWindow();
            stage.setScene(new Scene(root));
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

