package com.jobquest.Database;

import com.jobquest.User;
import com.jobquest.Util.AchievementManager;
import com.jobquest.Util.HashUtil;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class UserDAO {

    public static void createUserTable() {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                "username TEXT PRIMARY KEY," +
                "password TEXT," +
                "xp INTEGER," +
                "level INTEGER," +
                "streak INTEGER," +
                "jobs_applied INTEGER," +
                "interviews INTEGER," +
                "companies_found INTEGER," +
                "last_login TEXT," +
                "last_stats_reset TEXT)";
        try (Connection conn = DatabaseManager.connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void saveUser(User user) {
        String sql = "INSERT OR REPLACE INTO users " +
                "(username, password, xp, level, streak, jobs_applied, interviews, companies_found, last_login, last_stats_reset, join_date, total_xp, longest_streak, challenges_completed_total, profile_picture) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setInt(3, user.getXp());
            pstmt.setInt(4, user.getLevel());
            pstmt.setInt(5, user.getStreak());
            pstmt.setInt(6, user.getJobsApplied());
            pstmt.setInt(7, user.getInterviews());
            pstmt.setInt(8, user.getCompaniesFound());
            pstmt.setString(9, user.getLastLogin() != null ? user.getLastLogin().toString() : null);
            pstmt.setString(10, user.getLastStatsReset() != null ? user.getLastStatsReset().toString() : null);
            pstmt.setString(11, user.getJoinDate() != null ? user.getJoinDate().toString() : LocalDate.now().toString());
            pstmt.setInt(12, user.getTotalXp());
            pstmt.setInt(13, user.getLongestStreak());
            pstmt.setInt(14, user.getChallengesCompletedTotal());
            pstmt.setString(15, user.getProfilePicture());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void createUser(String username, String password) {
        String hashedPassword = HashUtil.hashPassword(password);
        String sql = "INSERT INTO users (username, password, xp, level, streak, jobs_applied, interviews, companies_found, last_login, last_stats_reset, join_date, total_xp, longest_streak, challenges_completed_total, profile_picture) " +
                "VALUES (?, ?, 0, 1, 1, 0, 0, 0, NULL, NULL, ?, 0, 1, 0, ?)";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setString(3, LocalDate.now().toString());
            pstmt.setString(4, "file:Default_pfp.jpg");
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static User loadUser(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = new User(username);
                user.setPassword(rs.getString("password"));
                user.setXp(rs.getInt("xp"));
                user.setLevel(rs.getInt("level"));
                user.setStreak(rs.getInt("streak"));
                user.setJobsApplied(rs.getInt("jobs_applied"));
                user.setInterviews(rs.getInt("interviews"));
                user.setCompaniesFound(rs.getInt("companies_found"));

                LocalDate lastLogin = rs.getString("last_login") != null
                        ? LocalDate.parse(rs.getString("last_login"))
                        : null;
                user.setLastLogin(lastLogin);

                LocalDate lastStatsReset = rs.getString("last_stats_reset") != null
                        ? LocalDate.parse(rs.getString("last_stats_reset"))
                        : null;
                user.setLastStatsReset(lastStatsReset);

                user.setJoinDate(rs.getString("join_date") != null ? LocalDate.parse(rs.getString("join_date")) : LocalDate.now());
                user.setTotalXp(rs.getInt("total_xp"));
                user.setLongestStreak(rs.getInt("longest_streak"));
                user.setChallengesCompletedTotal(rs.getInt("challenges_completed_total"));
                user.setProfilePicture(rs.getString("profile_picture"));

                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new User(username); // default if not found
    }

    public static User login(String username, String password) {
        String hashedPassword = HashUtil.hashPassword(password);
        User user = null;

        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                user = new User(username);
                user.setPassword(hashedPassword);

                user.setXp(rs.getInt("xp"));
                user.setLevel(rs.getInt("level"));
                user.setStreak(rs.getInt("streak"));
                user.setJobsApplied(rs.getInt("jobs_applied"));
                user.setInterviews(rs.getInt("interviews"));
                user.setCompaniesFound(rs.getInt("companies_found"));
                user.setJoinDate(rs.getString("join_date") != null ? LocalDate.parse(rs.getString("join_date")) : LocalDate.now());
                user.setTotalXp(rs.getInt("total_xp"));
                user.setLongestStreak(rs.getInt("longest_streak"));
                user.setChallengesCompletedTotal(rs.getInt("challenges_completed_total"));
                user.setProfilePicture(rs.getString("profile_picture"));


                // Parse last login and stats reset dates
                LocalDate today = LocalDate.now();
                LocalDate lastLogin = rs.getString("last_login") != null ? LocalDate.parse(rs.getString("last_login")) : null;
                user.setLastLogin(today);

                if (lastLogin == null) {
                    user.setStreak(1); // first login
                } else {
                    long days = ChronoUnit.DAYS.between(lastLogin, today);
                    if (days == 1) {
                        user.setStreak(user.getStreak() + 1);
                        if (user.getStreak() > user.getLongestStreak()) {
                            user.setLongestStreak(user.getStreak());
                        }
                    } else if (days > 1) {
                        user.setStreak(1); // missed a day
                    }
                    // same day: streak unchanged
                }


                LocalDate lastStatsReset = rs.getString("last_stats_reset") != null
                        ? LocalDate.parse(rs.getString("last_stats_reset"))
                        : null;
                user.setLastStatsReset(lastStatsReset);

                //return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        //Now that DB resources are closed, it's safe to write
        if (user != null)
            saveUser(user);

        return user;
    }

    public static boolean userExists(String username) {
        String sql = "SELECT username FROM users WHERE username = ?";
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
