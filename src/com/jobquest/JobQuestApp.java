package com.jobquest;

import com.jobquest.Database.DatabaseManager;
import com.jobquest.Database.UserDAO;
import com.jobquest.Util.AchievementManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class JobQuestApp extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        String savedUsername = SessionManager.loadSession();

        if (savedUsername != null && UserDAO.userExists(savedUsername)) {
            User user = UserDAO.loadUser(savedUsername);
            SessionManager.setCurrentUser(user);

            //Manual streak logic for auto-login session
            LocalDate today = LocalDate.now();
            LocalDate lastLogin = user.getLastLogin();
            if (lastLogin == null) {
                user.setStreak(1);
            }
            else {
                long days = ChronoUnit.DAYS.between(lastLogin, today);
                if (days == 1) {
                    user.setStreak(user.getStreak() + 1);
                    if (user.getStreak() > user.getLongestStreak()) {
                        user.setLongestStreak(user.getStreak());
                    }
                }
                else if (days > 1) {
                    user.setStreak(1);
                }
            }
            user.setLastLogin(today);
            UserDAO.saveUser(user);
            AchievementManager.evaluate(user);

            DatabaseManager.createTables();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jobquest/view/MainView.fxml"));
            Scene scene = new Scene(loader.load(), 700, 930);
            primaryStage.setScene(scene);
            primaryStage.setTitle("JobQuest");
            primaryStage.show();
        }
        else {
            DatabaseManager.createTables();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/jobquest/view/LoginView.fxml"));
            Scene scene = new Scene(loader.load(), 700, 930);
            primaryStage.setScene(scene);
            primaryStage.setTitle("JobQuest");
            primaryStage.show();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
