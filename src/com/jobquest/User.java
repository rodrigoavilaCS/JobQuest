package com.jobquest;

import java.time.LocalDate;

//TODO ASAP: Figure out how to scroll maybe... or scale correctly
//TODO 1: Implement challenges page (Early milestones should bring the most joy)
    //TODO 1.1: Fix logic challenges completed in DB
//TODO 2: Implement GameBoard
    //TODO 2.1: Figure out what to tie progress to
//TODO 3: Flesh out general settings


public class User {
    private String username;
    private String password; //TODO: remove from User object (NEVER store passwords in memory)
    private String profilePicture;
    private int xp;
    private int totalXp;
    private int level;
    private int streak;
    private int longestStreak;
    private int jobsApplied;
    private int interviews;
    private int companiesFound;
    private int challengesCompletedTotal;
    private LocalDate lastLogin;
    private LocalDate lastStatsReset;
    private LocalDate joinDate;
    private boolean levelUpOccurred = false;


    // Constructor for fresh new user
    public User(String username) {
        this.username = username;
        this.level = 1;
        this.streak = 1;
        this.longestStreak = 0;
        this.xp = 0;
        this.totalXp = 0;
        this.challengesCompletedTotal = 0;
        this.jobsApplied = 0;
        this.interviews = 0;
        this.companiesFound = 0;
    }

    // Getters
    public String getUsername() { return this.username; }
    public String getPassword() { return this.password; }
    public int getXp() { return this.xp; }
    public int getTotalXp() { return totalXp; }
    public int getLevel() { return this.level; }
    public int getStreak() { return this.streak; }
    public int getLongestStreak() { return longestStreak; }
    public int getJobsApplied() { return this.jobsApplied; }
    public int getInterviews() { return this.interviews; }
    public int getCompaniesFound() { return this.companiesFound; }
    public int getChallengesCompletedTotal() { return this.challengesCompletedTotal; }
    public LocalDate getLastLogin() { return this.lastLogin; }
    public LocalDate getLastStatsReset() { return this.lastStatsReset; }
    public LocalDate getJoinDate() { return this.joinDate; }
    public String getProfilePicture() { return this.profilePicture; }

    // Setters
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setLevelUpOccurred(boolean levelUpOccurred) { this.levelUpOccurred = levelUpOccurred; }
    public void setXp(int xp) { this.xp = xp; }
    public void setTotalXp(int totalXp) { this.totalXp = totalXp; }
    public void setLevel(int level) { this.level = level; }
    public void setStreak(int streak) { this.streak = streak; }
    public void setLongestStreak(int longestStreak) { this.longestStreak = longestStreak; }
    public void setJobsApplied(int jobsApplied) { this.jobsApplied = jobsApplied; }
    public void setInterviews(int interviews) { this.interviews = interviews; }
    public void setCompaniesFound(int companiesFound) { this.companiesFound = companiesFound; }
    public void setChallengesCompletedTotal(int count) { this.challengesCompletedTotal = count; }
    public void setLastLogin(LocalDate lastLogin) { this.lastLogin = lastLogin; }
    public void setLastStatsReset(LocalDate date) { this.lastStatsReset = date; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }

    // Progress Methods
    public void addXp(int amount) {
        this.xp += amount;
        this.totalXp += amount;
        while (this.xp >= this.level * 500) {
            this.xp -= this.level * 500;
            levelUp();
        }
    }


    public void incrementJobsApplied() {
        this.jobsApplied++;
    }

    public void incrementInterviews() {
        this.interviews++;
    }

    public void incrementCompaniesFound() { this.companiesFound++; }

    public void incrementStreak() {
        this.streak++;
    }

    public void resetStreak() {
        this.streak = 1;
    }

    public void resetWeeklyStats() {
        jobsApplied = 0;
        interviews = 0;
        companiesFound = 0;
    }

    public void resetChallengeCount() {
        this.challengesCompletedTotal = 0;
    }

    // Level Up Logic
    private void levelUp() {
        this.level++;
        levelUpOccurred = true;
    }

    public boolean isLevelUpOccurred() {
        return levelUpOccurred;
    }

    public void clearLevelUpFlag() {
        levelUpOccurred = false;
    }
}
