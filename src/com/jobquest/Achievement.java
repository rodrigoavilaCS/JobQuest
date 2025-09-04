package com.jobquest;

public class Achievement {
    private String id;
    private String title;
    private String description;
    private boolean unlocked;
    private int currentProgress;
    private int goal;
    private String baseId;
    private int tier;

    public Achievement(String id, String title, String description, int goal) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.goal = goal;
        this.currentProgress = 0;
        this.unlocked = false;
    }

    // Getters
    public String getId() { return id; }

    public String getBaseId() { return baseId != null ? baseId : id.split("_")[0]; }

    public int getTier() { return tier; }

    public String getTitle() { return title; }

    public String getDescription() { return description; }

    public int getGoal() { return goal; }

    public int getCurrentProgress() { return currentProgress; }

    public boolean isUnlocked() { return unlocked; }


    // Setters
    public void setId(String id) { this.id = id; }

    public void setTier(int tier) { this.tier = tier; }

    public void setBaseId(String baseId) { this.baseId = baseId; }

    public void setTitle(String title) { this.title = title; }

    public void setDescription(String description) { this.description = description; }

    public void setGoal(int goal) { this.goal = goal; }

    public void setCurrentProgress(int currentProgress) { this.currentProgress = currentProgress; }

    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }
}