package com.jobquest.Database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.jobquest.Database.DatabaseManager.connect;

public class UserGoalDAO {
    public static void createUserGoalsTable() {
        String sql = "CREATE TABLE IF NOT EXISTS user_goals (" +
                "username TEXT," +
                "position INTEGER," +
                "goal TEXT," +
                "PRIMARY KEY (username, position))";

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Map<Integer, String> getGoalsForUser(String username) {
        Map<Integer, String> goals = new HashMap<>();

        String sql = "SELECT position, goal FROM user_goals WHERE username = ?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                goals.put(rs.getInt("position"), rs.getString("goal"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return goals;
    }

    public static void addOrUpdateGoal(String username, int position, String goalText) {
        String sql = "INSERT OR REPLACE INTO user_goals (username, position, goal) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setInt(2, position);
            stmt.setString(3, goalText);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteGoal(String username, int position) {
        String sql = "DELETE FROM user_goals WHERE username = ? AND position = ?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setInt(2, position);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
