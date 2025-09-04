package com.jobquest.Database;

import java.sql.*;
import java.util.*;

public class DailyTaskDAO {

    public static List<String> getAllTasks() {
        List<String> tasks = new ArrayList<>();
        String sql = "SELECT task_name FROM daily_tasks";

        try (Connection conn = DatabaseManager.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tasks.add(rs.getString("task_name"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public static void createDailyTasksTable() {
        String sql = "CREATE TABLE IF NOT EXISTS daily_tasks (task_name TEXT PRIMARY KEY)";
        try (Connection conn = DatabaseManager.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
