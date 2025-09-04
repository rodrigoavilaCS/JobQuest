package com.jobquest.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import java.io.IOException;

public class MainController {

    @FXML
    private StackPane contentPane;

    @FXML
    public void initialize() {                                                                                                   
        loadHomeView();
    }

    @FXML
    public void loadHomeView() {
        loadView("/com/jobquest/View/HomeView.fxml");
    }

    @FXML
    public void loadChallengesView() {
        loadView("/com/jobquest/View/ChallengesView.fxml");
    }

    @FXML
    public void loadProfileView() {
        loadView("/com/jobquest/View/ProfileView.fxml");
    }

    @FXML
    public void loadSettingsView() {
        loadView("/com/jobquest/View/SettingsView.fxml");
    }

    private void loadView(String fxmlPath) {
        try {
            if (getClass().getResource(fxmlPath) == null) {
                System.out.println("FXML not found: " + fxmlPath);
            }
            Pane newView = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentPane.getChildren().setAll(newView);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
