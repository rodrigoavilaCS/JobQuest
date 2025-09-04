package com.jobquest.Database;

import com.jobquest.Achievement;
import com.jobquest.Util.AchievementManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AchievementDAO {

    public static void createUserAchievementsTable() {
        String sql = "CREATE TABLE IF NOT EXISTS user_achievements (" +
                "username TEXT, " +
                "achievement_id TEXT, " +
                "progress INTEGER, " +
                "unlocked INTEGER, " +
                "PRIMARY KEY (username, achievement_id))";

        try (Connection conn = DatabaseManager.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static List<Achievement> loadAchievementsForUser(String username) {
        List<Achievement> list = new ArrayList<>();
        String sql = "SELECT * FROM user_achievements WHERE username = ?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String id = rs.getString("achievement_id");

                // 🔍 Get full metadata from default list
                Achievement fullMeta = AchievementManager.getDefaultAchievements().stream()
                        .filter(a -> a.getId().equals(id))
                        .findFirst()
                        .orElse(null);

                if (fullMeta != null) {
                    fullMeta.setCurrentProgress(rs.getInt("progress"));
                    fullMeta.setUnlocked(rs.getInt("unlocked") == 1);
                    list.add(fullMeta);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public static void saveAchievement(String username, Achievement achievement) {
        String sql = "INSERT OR REPLACE INTO user_achievements (username, achievement_id, progress, unlocked) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, achievement.getId());
            pstmt.setInt(3, achievement.getCurrentProgress());
            pstmt.setInt(4, achievement.isUnlocked() ? 1 : 0);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean achievementAlreadySaved(String username, String achievementId) {
        String sql = "SELECT 1 FROM user_achievements WHERE username = ? AND achievement_id = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, achievementId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void deleteAllTiersForBase(String username, String baseId) {
        String sql = "DELETE FROM user_achievements WHERE username = ? AND achievement_id LIKE ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, baseId + "_%");
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
