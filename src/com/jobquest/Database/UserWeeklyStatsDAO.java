package com.jobquest.Database;

import java.sql.*;
import java.util.*;
public class UserWeeklyStatsDAO {

    public static void createWeeklyStatsIfNotExists(String username) {
        if (!statsExistForUser(username)) {
            String sql = "INSERT INTO user_weekly_stats (username, jobs_applied, interviews, companies_found) " +
                    "VALUES (?, 0, 0, 0)";
            try (Connection conn = DatabaseManager.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static int getStat(String username, String statName) {
        String sql = "SELECT " + statName + " FROM user_weekly_stats WHERE username = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(statName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static void incrementStat(String username, String statName) {
        String sql = "UPDATE user_weekly_stats SET " + statName + " = " + statName + " + 1 WHERE username = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void resetStats(String username) {
        String sql = "UPDATE user_weekly_stats SET jobs_applied = 0, interviews = 0, companies_found = 0 WHERE username = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void createWeeklyStatsTable() {
        String sql = "CREATE TABLE IF NOT EXISTS user_weekly_stats (" +
                "username TEXT PRIMARY KEY," +
                "jobs_applied INTEGER," +
                "interviews INTEGER," +
                "companies_found INTEGER)";
        try (Connection conn = DatabaseManager.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean statsExistForUser(String username) {
        String sql = "SELECT username FROM user_weekly_stats WHERE username = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
