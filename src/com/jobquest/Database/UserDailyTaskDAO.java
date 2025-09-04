package com.jobquest.Database;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserDailyTaskDAO {

    public static void createUserDailyTasksTable() {
        String sql = "CREATE TABLE IF NOT EXISTS user_daily_tasks (" +
                "username TEXT, " +
                "task_name TEXT, " +
                "completed INTEGER, " +
                "date TEXT, " +
                "PRIMARY KEY (username, task_name, date))";
        try (Connection conn = DatabaseManager.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<String> getTodayTasks(String username) {
        List<String> tasks = new ArrayList<>();
        String today = LocalDate.now().toString();

        String sql = "SELECT task_name FROM user_daily_tasks WHERE username = ? AND date = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, today);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                tasks.add(rs.getString("task_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public static void assignTodayTasks(String username, List<String> tasks) {
        String today = LocalDate.now().toString();
        String sql = "INSERT OR REPLACE INTO user_daily_tasks (username, task_name, completed, date) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (String task : tasks) {
                pstmt.setString(1, username);
                pstmt.setString(2, task);
                pstmt.setInt(3, 0); // default not completed
                pstmt.setString(4, today);
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean isTaskCompleted(String username, String taskName) {
        String today = LocalDate.now().toString();
        String sql = "SELECT completed FROM user_daily_tasks WHERE username = ? AND task_name = ? AND date = ?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, taskName);
            pstmt.setString(3, today);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("completed") == 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void markTaskCompleted(String username, String taskName) {
        String today = LocalDate.now().toString();
        String sql = "UPDATE user_daily_tasks SET completed = 1 WHERE username = ? AND task_name = ? AND date = ?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, taskName);
            pstmt.setString(3, today);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void resetDailyTasks(String username) {
        String today = LocalDate.now().toString();
        String sql = "DELETE FROM user_daily_tasks WHERE username = ? AND date = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, today);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
