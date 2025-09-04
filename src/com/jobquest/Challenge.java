package com.jobquest;

public class Challenge {
    private String name;
    private String description;
    private int xpReward;
    private boolean isCompleted;
    private int timeLimitInHours;

    // Constructor
    public Challenge(String name, String description, int xpReward, int timeLimitInHours) {
        this.name = name;
        this.description = description;
        this.xpReward = xpReward;
        this.isCompleted = false;
        this.timeLimitInHours = timeLimitInHours;
    }

    public String getName() {
        return name;
    }

    public int getXpReward() {
        return xpReward;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    /*public void completeChallenge(User user) {
        if (!isCompleted) {
            user.completeChallenge(name);
            user.earnXp(xpReward);
            isCompleted = true;
        }
    }*/

    // Apply penalty if the challenge is missed
    /*public void applyPenalty(User user) {
        if (!isCompleted && timeLimitInHours <= 0) {
            // Apply some penalty, e.g., loss of XP
            user.setXp(user.getXp() - 10);  // Example of penalty
        }
    }*/

    public int getTimeLimitInHours() {
        return timeLimitInHours;
    }

    public void decreaseTimeLimit() {
        if (timeLimitInHours > 0) {
            timeLimitInHours--;
        }
    }
}


