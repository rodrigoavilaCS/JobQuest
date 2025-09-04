package com.jobquest.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:jobquest.db";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void createTables() {
        UserDAO.createUserTable();
        UserWeeklyStatsDAO.createWeeklyStatsTable();
        DailyTaskDAO.createDailyTasksTable();
        UserDailyTaskDAO.createUserDailyTasksTable();
        UserGoalDAO.createUserGoalsTable();
        AchievementDAO.createUserAchievementsTable();
    }
}
