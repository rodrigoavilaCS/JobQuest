package com.jobquest.Controller;

import com.jobquest.Achievement;
import com.jobquest.SessionManager;
import com.jobquest.User;
import com.jobquest.Util.AchievementManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class AchievementController {

    @FXML private VBox achievementsContainer;
    private User currentUser;

    public void initialize() {
        currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            loadAchievements();
        }
    }

    private void loadAchievements() {
        List<Achievement> achievements = AchievementManager.getCurrentTierAchievements(currentUser.getUsername());
        achievementsContainer.getChildren().clear();

        for (Achievement a : achievements) {
            VBox card = new VBox(5);
            card.setStyle("-fx-background-color: #f4f4f4; -fx-padding: 10; -fx-background-radius: 8;");

            Label title = new Label(a.getTitle());
            title.setStyle("-fx-font-weight: bold;");

            Label desc = new Label(a.getDescription() + " (" + a.getCurrentProgress() + "/" + a.getGoal() + ")");
            desc.setStyle("-fx-text-fill: #555;");

            ProgressBar progress = new ProgressBar((double) a.getCurrentProgress() / a.getGoal());
            progress.setPrefWidth(250);
            progress.setPrefHeight(10);

            card.getChildren().addAll(title, desc, progress);
            achievementsContainer.getChildren().add(card);
        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader mainLoader = new FXMLLoader(getClass().getResource("/com/jobquest/View/MainView.fxml"));
            Parent mainRoot = mainLoader.load();

            MainController controller = mainLoader.getController();
            controller.loadProfileView();  // <- the proper method to load profile into contentPane

            Stage stage = (Stage) achievementsContainer.getScene().getWindow();
            stage.setScene(new Scene(mainRoot));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
