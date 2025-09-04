package com.jobquest.Controller;

import com.jobquest.Database.DailyTaskDAO;
import com.jobquest.Database.UserDAO;
import com.jobquest.Database.UserDailyTaskDAO;
import com.jobquest.Database.UserWeeklyStatsDAO;
import com.jobquest.SessionManager;
import com.jobquest.User;
import com.jobquest.Util.AchievementManager;
import com.jobquest.Util.DailyQuoteManager;
import com.jobquest.Util.ImageUtils;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.time.Duration;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Supplier;


public class HomeController {

    @FXML
    private Label greetingLabel;
    @FXML
    private Label quoteLabel;
    @FXML
    private Label streakLabel;
    @FXML
    private ProgressBar xpProgressBar;
    @FXML
    private Label xpLabel;
    @FXML
    private Label levelLabel;
    @FXML
    private Label todayQuestLabel;
    @FXML
    private Label rewardTeaserLabel;
    @FXML
    private Label jobsAppliedLabel;
    @FXML
    private Label interviewsLabel;
    @FXML
    private Label companiesFoundLabel;
    @FXML
    private ImageView profilePic;
    @FXML
    private Label dailyResetIcon;
    @FXML
    private Label weeklyResetIcon;
    @FXML
    private VBox dailyTasksContainer;
    @FXML
    private VBox weeklyStatsContainer;

    private User currentUser;
    private Timeline dailyTimer;
    private Timeline weeklyTimer;


    @FXML
    public void initialize() {
        currentUser = SessionManager.getCurrentUser();
        checkAndResetDailyTasks();
        checkAndResetWeeklyStats();
        UserWeeklyStatsDAO.createWeeklyStatsIfNotExists(currentUser.getUsername());
        initializeResetTimers();

        loadTodayDailyTasks();

        String pfpPath = currentUser.getProfilePicture();
        if (pfpPath != null && !pfpPath.isEmpty()) {
            ImageUtils.setupCircularProfileImage(profilePic, pfpPath, 84);
        } else {
            // fallback default image
            ImageUtils.setupCircularProfileImage(profilePic, "file:Default_pfp.jpg", 84);
            currentUser.setProfilePicture("file:Default_pfp.jpg");
            UserDAO.saveUser(currentUser); // persist fallback for next time
        }

        greetingLabel.setText(getGreeting());
        quoteLabel.setText(DailyQuoteManager.getQuoteForToday());

        //Streak logic
        LocalDate today = LocalDate.now();
        LocalDate lastLogin = currentUser.getLastLogin();
        if (lastLogin == null || ChronoUnit.DAYS.between(lastLogin, today) > 1) {
            currentUser.resetStreak();
        } else if (ChronoUnit.DAYS.between(lastLogin, today) == 1) {
            currentUser.incrementStreak();
        }
        currentUser.setLastLogin(today);
        UserDAO.saveUser(currentUser);
        streakLabel.setText("🔥 " + currentUser.getStreak());

        levelLabel.setText("LVL " + currentUser.getLevel());
        updateXpProgress();

        addWeeklyStat("📄 Jobs applied", UserWeeklyStatsDAO.getStat(currentUser.getUsername(), "jobs_applied"), "jobsApplied");
        addWeeklyStat("🎙 Interviews", UserWeeklyStatsDAO.getStat(currentUser.getUsername(), "interviews"), "interviews");
        addWeeklyStat("🏢 Companies found", UserWeeklyStatsDAO.getStat(currentUser.getUsername(), "companies_found"), "companiesFound");
    }

    private String getGreeting() {
        currentUser = SessionManager.getCurrentUser();
        int hour = java.time.LocalTime.now().getHour();
        if (hour >= 5 && hour < 12) return "Good Morning, " + currentUser.getUsername() + "!";
        else if (hour >= 12 && hour < 18) return "Good Afternoon, " + currentUser.getUsername() + "!";
        else return "Good Evening, " + currentUser.getUsername() + "!";
    }


    @FXML
    public void addXp() {
        currentUser = SessionManager.getCurrentUser();
        int addedXp = 50;
        currentUser.addXp(addedXp);
        AchievementManager.evaluate(currentUser);
        UserDAO.saveUser(currentUser);
        checkLevelUp();
    }

    @FXML
    public void incrementStreak() {
        currentUser = SessionManager.getCurrentUser();
        currentUser.incrementStreak();
        UserDAO.saveUser(currentUser);
    }

    private void checkLevelUp() {
        currentUser = SessionManager.getCurrentUser();
        if (currentUser.isLevelUpOccurred()) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Level Up!");
                alert.setHeaderText(null);
                alert.setContentText("🎉 You reached Level " + currentUser.getLevel() + "!");
                alert.showAndWait();
            });
            currentUser.clearLevelUpFlag();
        }
    }

    private void refreshUserStats() {
        currentUser = SessionManager.getCurrentUser();
        streakLabel.setText("🔥 " + currentUser.getStreak());
        updateXpProgress();

        jobsAppliedLabel.setText("📄 Jobs applied: " + currentUser.getJobsApplied());
        interviewsLabel.setText("🎙 Interviews: " + currentUser.getInterviews());
        companiesFoundLabel.setText("🏢 Companies found: " + currentUser.getCompaniesFound());
    }

    private void updateXpProgress() {
        currentUser = SessionManager.getCurrentUser();
        double progress = (double) currentUser.getXp() / (currentUser.getLevel() * 500);

        // Animate progress bar
        Timeline timeline = new Timeline(
                new KeyFrame(javafx.util.Duration.seconds(0.5),
                        new KeyValue(xpProgressBar.progressProperty(), progress))
        );
        timeline.play();

        xpLabel.setText(currentUser.getXp() + " / " + (currentUser.getLevel() * 500) + " XP");
        if (levelLabel != null) {
            levelLabel.setText("LVL " + currentUser.getLevel());
        }
    }

    public void addDailyTask(String taskName) {
        currentUser = SessionManager.getCurrentUser();
        HBox taskRow = new HBox(10);
        taskRow.setAlignment(Pos.CENTER_LEFT);

        Label taskLabel = new Label(taskName);
        taskLabel.setStyle("-fx-font-size: 16px;");

        Button completeButton = new Button("⬜");
        completeButton.setStyle("-fx-font-size: 18px; " +
                "-fx-min-width: 32px; " +
                "-fx-min-height: 32px; " +
                "-fx-background-color: transparent;");

        boolean isCompleted = UserDailyTaskDAO.isTaskCompleted(currentUser.getUsername(), taskName);
        if (isCompleted) {
            completeButton.setText("✔");
            completeButton.setStyle("-fx-font-size: 18px; " +
                    "-fx-min-width: 32px; " +
                    "-fx-min-height: 32px; " +
                    "-fx-background-color: transparent; " +
                    "-fx-text-fill: #2ecc71;");
            taskLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #bdc3c7;");
            completeButton.setDisable(true);
        }

        completeButton.setOnAction(e -> {
            UserDailyTaskDAO.markTaskCompleted(currentUser.getUsername(), taskName);
            addXp();
            updateXpProgress();
            AchievementManager.evaluate(currentUser);
            UserDAO.saveUser(currentUser);

            // Fade out text
            completeButton.setText("✔");
            completeButton.setStyle("-fx-font-size: 18px; " +
                    "-fx-min-width: 32px; " +
                    "-fx-min-height: 32px; " +
                    "-fx-background-color: transparent; " +
                    "-fx-text-fill: #2ecc71;");
            completeButton.setDisable(true);
            taskLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #bdc3c7;");
        });

        taskRow.getChildren().addAll(taskLabel, completeButton);
        dailyTasksContainer.getChildren().add(taskRow);
    }

    public void addWeeklyStat(String statName, int initialValue, String statType) {
        currentUser = SessionManager.getCurrentUser();
        HBox statRow = new HBox(10);
        statRow.setAlignment(Pos.CENTER_LEFT);

        Label statLabel = new Label(statName + ": ");
        statLabel.setStyle("-fx-font-size: 16px;");

        Label valueLabel = new Label(String.valueOf(initialValue));
        valueLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button incrementButton = new Button("+");
        incrementButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 10;");
        incrementButton.setOnAction(e -> {
            int current = Integer.parseInt(valueLabel.getText());
            valueLabel.setText(String.valueOf(current + 1));
            // Update user model stat
            switch (statType) {
                case "jobsApplied" -> {
                    currentUser.incrementJobsApplied();
                    UserWeeklyStatsDAO.incrementStat(currentUser.getUsername(), "jobs_applied");
                }
                case "interviews" -> {
                    currentUser.incrementInterviews();
                    UserWeeklyStatsDAO.incrementStat(currentUser.getUsername(), "interviews");
                }
                case "companiesFound" -> {
                    currentUser.incrementCompaniesFound();
                    UserWeeklyStatsDAO.incrementStat(currentUser.getUsername(), "companies_found");
                }
            }
            addXp();
            updateXpProgress();
            AchievementManager.evaluate(currentUser);
            UserDAO.saveUser(currentUser);
        });

        statRow.getChildren().addAll(statLabel, valueLabel, incrementButton);
        weeklyStatsContainer.getChildren().add(statRow);
    }

    public void checkAndResetDailyTasks() {
        currentUser = SessionManager.getCurrentUser();
        LocalDate today = LocalDate.now();
        LocalDate lastLogin = currentUser.getLastLogin();

        if (lastLogin == null || !lastLogin.equals(today)) {
            UserDailyTaskDAO.resetDailyTasks(currentUser.getUsername());
            currentUser.setLastLogin(today);
            UserDAO.saveUser(currentUser);
        }
    }

    public void checkAndResetWeeklyStats() {
        currentUser = SessionManager.getCurrentUser();
        LocalDate today = LocalDate.now();
        LocalDate lastReset = currentUser.getLastStatsReset();

        // Reset only on Tuesdays if more than 6 days have passed
        if (today.getDayOfWeek() == DayOfWeek.TUESDAY &&
                (lastReset == null || ChronoUnit.DAYS.between(lastReset, today) >= 7)) {

            //currentUser.resetWeeklyStats();
            UserWeeklyStatsDAO.resetStats(currentUser.getUsername());
            currentUser.setLastStatsReset(today);
            UserDAO.saveUser(currentUser);
        }
    }

    public void initializeResetTimers() {
        setupLiveCountdown(dailyResetIcon, this::calculateDailyResetText);
        setupLiveCountdown(weeklyResetIcon, this::calculateWeeklyResetText);
    }

    // Generic setup for any reset timer
    private void setupLiveCountdown(Label iconLabel, Supplier<String> countdownSupplier) {
        Tooltip tooltip = new Tooltip();
        tooltip.setShowDelay(javafx.util.Duration.ZERO);
        tooltip.setHideDelay(javafx.util.Duration.ZERO);
        tooltip.setShowDuration(javafx.util.Duration.seconds(15));
        Tooltip.install(iconLabel, tooltip);

        Timeline timer = new Timeline(new KeyFrame(javafx.util.Duration.seconds(1), e -> {
            tooltip.setText(countdownSupplier.get());
        }));
        timer.setCycleCount(Animation.INDEFINITE);

        iconLabel.setOnMouseEntered(event -> timer.play());
        iconLabel.setOnMouseExited(event -> timer.stop());
    }

    private String calculateDailyResetText() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime midnight = now.toLocalDate().plusDays(1).atStartOfDay();
        Duration duration = Duration.between(now, midnight);

        long totalSeconds = duration.getSeconds();
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        return "Reset in " + hours + ":" + minutes + ":" + seconds;
    }

    private String calculateWeeklyResetText() {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();

        int daysUntilTuesday = (DayOfWeek.TUESDAY.getValue() - today.getDayOfWeek().getValue() + 7) % 7;
        if (daysUntilTuesday == 0) {
            daysUntilTuesday = 7;
        }
        LocalDateTime nextTuesdayMidnight = today.plusDays(daysUntilTuesday).atStartOfDay();
        Duration duration = Duration.between(now, nextTuesdayMidnight);

        long totalSeconds = duration.getSeconds();
        long days = totalSeconds / (24 * 3600);
        long hours = (totalSeconds % (24 * 3600)) / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        return "Reset in " + days + ":" + hours + ":" + minutes + ":" + seconds;
    }

    private void loadTodayDailyTasks() {
        currentUser = SessionManager.getCurrentUser();
        List<String> todayTasks = UserDailyTaskDAO.getTodayTasks(currentUser.getUsername());

        if (todayTasks.isEmpty()) {
            // First time loading today, assign tasks
            List<String> allTasks = DailyTaskDAO.getAllTasks();
            Collections.shuffle(allTasks);
            List<String> selectedTasks = allTasks.stream().limit(3).toList();
            UserDailyTaskDAO.assignTodayTasks(currentUser.getUsername(), selectedTasks);
            todayTasks = selectedTasks;
        }

        for (String task : todayTasks) {
            addDailyTask(task);
        }
    }
}
