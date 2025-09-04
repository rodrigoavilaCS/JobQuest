package com.jobquest.Controller;

import com.jobquest.Achievement;
import com.jobquest.Database.AchievementDAO;
import com.jobquest.Database.UserDAO;
import com.jobquest.Database.UserGoalDAO;
import com.jobquest.SessionManager;
import com.jobquest.User;
import com.jobquest.Util.AchievementManager;
import com.jobquest.Util.ImageUtils;
import com.jobquest.Controller.AchievementController;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.control.TextField;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.scene.Cursor;
import javafx.stage.Stage;

import java.awt.*;
import java.io.File;
import java.util.Map;
import java.util.Objects;

public class ProfileController {


    @FXML public Label joinDateLabel;
    @FXML private Label usernameLabel;
    @FXML private Label totalJobsLabel;
    @FXML private Label totalInterviewsLabel;
    @FXML private Label totalCompaniesLabel;
    @FXML private Label totalXpLabel;
    @FXML private Label longestStreakLabel;
    @FXML private Label challengesCompletedLabel;
    @FXML private ImageView profilePic;
    @FXML private ImageView editIcon;
    @FXML private ImageView trophyIcon;
    @FXML private VBox goalList;

    @FXML
    public void initialize() {
        User user = SessionManager.getCurrentUser();
        if (user == null) return;

        usernameLabel.setText(user.getUsername());

        totalJobsLabel.setText(String.valueOf(user.getJobsApplied()));
        totalInterviewsLabel.setText(String.valueOf(user.getInterviews()));
        totalCompaniesLabel.setText(String.valueOf(user.getCompaniesFound()));
        totalXpLabel.setText(String.valueOf(user.getXp()));
        longestStreakLabel.setText(String.valueOf(user.getStreak()));
        challengesCompletedLabel.setText(String.valueOf(user.getChallengesCompletedTotal()));

        joinDateLabel.setText("Joined " + user.getJoinDate().getMonth() + " " + user.getJoinDate().getYear());
        totalXpLabel.setText(String.valueOf(user.getTotalXp()));
        longestStreakLabel.setText(String.valueOf(user.getLongestStreak()));
        challengesCompletedLabel.setText(String.valueOf(user.getChallengesCompletedTotal()));
        String pfpPath = user.getProfilePicture();
        if (pfpPath != null && !pfpPath.isEmpty()) {
            ImageUtils.setupCircularProfileImage(profilePic, pfpPath, 160);
            editIcon.setImage(new Image("file:pencil_icon.png"));
            editIcon.setOnMouseEntered(e -> editIcon.setOpacity(0.7));
            editIcon.setOnMouseExited(e -> editIcon.setOpacity(1.0));
        } else {
            // fallback default image
            ImageUtils.setupCircularProfileImage(profilePic, "file:Default_pfp.jpg", 160);
            editIcon.setImage(new Image("file:pencil_icon.png"));
            editIcon.setOnMouseEntered(e -> editIcon.setOpacity(0.7));
            editIcon.setOnMouseExited(e -> editIcon.setOpacity(1.0));
            user.setProfilePicture("file:Default_pfp.jpg");
            UserDAO.saveUser(user); // persist fallback for next time
        }

        //Achievements
        try {
            ImageUtils.setupCircularProfileImage(trophyIcon, "file:trophy_icon.png", 160);
        } catch (Exception e) {
            System.out.println("Trophy image not found.");
        }

        trophyIcon.setOnMouseEntered(e -> trophyIcon.setOpacity(0.7));
        trophyIcon.setOnMouseExited(e -> trophyIcon.setOpacity(1.0));

        //Goals
        refreshGoals();
    }

    @FXML
    private void handleViewAchievements() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jobquest/View/AchievementView.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) trophyIcon.getScene().getWindow();
            stage.setScene(new Scene(root, 335, 500));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleChangePhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Profile Picture");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File selectedFile = fileChooser.showOpenDialog(profilePic.getScene().getWindow());

        if (selectedFile != null) {
            String path = selectedFile.toURI().toString();
            profilePic.setImage(new Image(path));
            User user = SessionManager.getCurrentUser();
            user.setProfilePicture(path);
            UserDAO.saveUser(user);
        }
    }


    private void refreshGoals() {
        User currentUser = SessionManager.getCurrentUser();
        goalList.getChildren().clear();

        Map<Integer, String> goals = UserGoalDAO.getGoalsForUser(currentUser.getUsername());

        for (int i = 1; i <= 3; i++) {
            String goalText = goals.getOrDefault(i, "");

            HBox row = new HBox(10);
            row.setPrefWidth(400);
            row.setAlignment(Pos.CENTER_LEFT);

            Label bullet = new Label("•");
            bullet.setStyle("-fx-font-size: 16px; -fx-text-fill: #2C3E50;");

            if (!goalText.isEmpty()) {
                Label goalLabel = new Label(goalText);
                goalLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50;");
                goalLabel.setCursor(Cursor.HAND);
                goalLabel.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(goalLabel, Priority.ALWAYS);

                int finalPosition = i;  // needed for lambda
                goalLabel.setOnMouseClicked(e -> showEditableGoal(row, bullet, finalPosition, goalText));

                row.getChildren().addAll(bullet, goalLabel);
            } else {
                TextField placeholder = createGoalInputField("", row, bullet, i);
                placeholder.setPromptText("Visualize your goal...");
                placeholder.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-text-fill: #999;");
                placeholder.setPrefColumnCount(40);
                row.getChildren().addAll(bullet, placeholder);
            }

            goalList.getChildren().add(row);
        }
    }

    private void showEditableGoal(HBox row, Label bullet, int position, String oldGoalText) {
        TextField editor = createGoalInputField(oldGoalText, row, bullet, position);
        row.getChildren().setAll(bullet, editor);
        editor.requestFocus();
    }

    private TextField createGoalInputField(String goalText, HBox row, Label bullet, int position) {
        TextField field = new TextField(goalText);
        field.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50;");
        field.setPrefColumnCount(40);
        HBox.setHgrow(field, Priority.ALWAYS);

        field.setOnAction(e -> {
            String updatedGoal = field.getText().trim();
            if (!updatedGoal.isEmpty()) {
                UserGoalDAO.addOrUpdateGoal(SessionManager.getCurrentUser().getUsername(), position, updatedGoal);
            } else {
                UserGoalDAO.deleteGoal(SessionManager.getCurrentUser().getUsername(), position);
            }
            refreshGoals();
        });

        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) refreshGoals(); // revert on blur
        });

        return field;
    }
}