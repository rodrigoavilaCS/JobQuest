package com.jobquest.Util;

import com.jobquest.Achievement;
import com.jobquest.Database.AchievementDAO;
import com.jobquest.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AchievementManager {
    public static List<Achievement> getDefaultAchievements() {
        List<Achievement> list = new ArrayList<>();

        //Streak Tiers
        list.add(createTieredAchievement("streak", 1, "🔥 Tiny Flame", "Reach a 5-day streak", 5));
        list.add(createTieredAchievement("streak", 2, "🔥 Campfire", "Reach a 10-day streak", 10));
        list.add(createTieredAchievement("streak", 3, "🔥 Wildfire", "Reach a 30-day streak", 30));
        list.add(createTieredAchievement("streak", 4, "🔥 Inferno", "Reach a 100-day streak", 100));
        list.add(createTieredAchievement("streak", 5, "🔥 Eternal Flame", "Reach a 365-day streak", 365));

        // ⚡ XP Tiers
        list.add(createTieredAchievement("xp", 1, "⚡ Initiate", "Earn 500 XP", 500));
        list.add(createTieredAchievement("xp", 2, "🚀 Go-Getter", "Earn 1,500 XP", 1500));
        list.add(createTieredAchievement("xp", 3, "🔁 XP Grinder", "Earn 5,000 XP", 5000));
        list.add(createTieredAchievement("xp", 4, "🌟 Level Legend", "Earn 10,000 XP", 10000));
        list.add(createTieredAchievement("xp", 5, "🧙 XP Sage", "Earn 20,000 XP", 20000));

        //Jobs Applied Tiers
        list.add(createTieredAchievement("apply", 1, "🔍 Job Explorer", "Apply to 10 jobs", 10));
        list.add(createTieredAchievement("apply", 2, "📝 Application Ace", "Apply to 25 jobs", 25));
        list.add(createTieredAchievement("apply", 3, "🏃 Hustler", "Apply to 50 jobs", 50));
        list.add(createTieredAchievement("apply", 4, "🎯 Job Hunter", "Apply to 100 jobs", 100));
        list.add(createTieredAchievement("apply", 5, "🏆 Career Crusader", "Apply to 200 jobs", 200));

        //Interview Tiers
        list.add(createTieredAchievement("interview", 1, "🎤 Mic Check", "Attend 2 interviews", 2));
        list.add(createTieredAchievement("interview", 2, "🗣️ Smooth Talker", "Attend 5 interviews", 5));
        list.add(createTieredAchievement("interview", 3, "🤝 Closer", "Attend 10 interviews", 10));
        list.add(createTieredAchievement("interview", 4, "🔥 Hot Seat Pro", "Attend 20 interviews", 20));
        list.add(createTieredAchievement("interview", 5, "🛡️ Interview Veteran", "Attend 40 interviews", 40));

        return list;
    }

    private static Achievement createTieredAchievement(String baseId, int tier, String title, String description, int goal) {
        String id = baseId + "_" + tier;
        Achievement a = new Achievement(id, title, description, goal);
        a.setBaseId(baseId);
        a.setTier(tier);
        return a;
    }

    public static void evaluate(User user) {
        List<Achievement> defaultAchievements = getDefaultAchievements();
        List<Achievement> userAchievements = AchievementDAO.loadAchievementsForUser(user.getUsername());

        Map<String, Achievement> currentTierMap = new HashMap<>();

        // Step 1: Determine the current tier the user is working on (or initialize tier 1)
        for (Achievement def : defaultAchievements) {
            String base = def.getBaseId();

            // Find all achievements user has for this base
            List<Achievement> userBaseTiers = userAchievements.stream()
                    .filter(a -> a.getBaseId().equals(base))
                    .toList();

            if (userBaseTiers.isEmpty() && def.getTier() == 1) {
                // Don't reinsert Tier 1 if it's already saved with actual progress
                if (!AchievementDAO.achievementAlreadySaved(user.getUsername(), def.getId())) {
                    def.setCurrentProgress(getUserProgressForBase(def.getBaseId(), user));
                    AchievementDAO.saveAchievement(user.getUsername(), def);
                    System.out.println("Saving: " + def.getId() + " for " + user.getUsername());
                }
                currentTierMap.put(base, def);
            } else {
                // Find highest unlocked or in-progress tier
                Achievement current = userBaseTiers.stream()
                        .max((a, b) -> Integer.compare(a.getTier(), b.getTier()))
                        .orElse(null);

                if (current != null) {
                    currentTierMap.put(base, current);
                }
            }
        }

        // Step 2: Evaluate each current achievement and promote if needed
        for (Achievement active : currentTierMap.values()) {
            switch (active.getBaseId()) {
                case "streak" -> active.setCurrentProgress(user.getStreak());
                case "xp" -> active.setCurrentProgress(user.getTotalXp());
                case "apply" -> active.setCurrentProgress(user.getJobsApplied());
                case "interview" -> active.setCurrentProgress(user.getInterviews());
            }

            if (active.getCurrentProgress() >= active.getGoal() && !active.isUnlocked()) {
                active.setUnlocked(true);
                AchievementDAO.saveAchievement(user.getUsername(), active);

                // Add next tier if it exists
                Achievement next = getNextTier(active.getBaseId(), active.getTier());
                if (next != null && !AchievementDAO.achievementAlreadySaved(user.getUsername(), next.getId())) {
                    //Delete previous tier(s) for this baseId
                    AchievementDAO.deleteAllTiersForBase(user.getUsername(), next.getBaseId());

                    next.setCurrentProgress(getUserProgressForBase(next.getBaseId(), user));
                    AchievementDAO.saveAchievement(user.getUsername(), next);
                }
            } else {
                AchievementDAO.saveAchievement(user.getUsername(), active);
            }
        }
    }

    private static int getUserProgressForBase(String baseId, User user) {
        return switch (baseId) {
            case "streak" -> user.getStreak();
            case "xp" -> user.getTotalXp();
            case "apply" -> user.getJobsApplied();
            case "interview" -> user.getInterviews();
            default -> 0;
        };
    }

    public static List<Achievement> getAchievementsForUser(String username) {
        List<Achievement> base = getDefaultAchievements(); // full structure
        List<Achievement> userProgress = AchievementDAO.loadAchievementsForUser(username);

        // Map user progress by ID for easy lookup
        Map<String, Achievement> progressMap = new HashMap<>();
        for (Achievement a : userProgress) {
            progressMap.put(a.getId(), a);
        }

        // Merge progress into base achievements
        for (Achievement a : base) {
            if (progressMap.containsKey(a.getId())) {
                Achievement userA = progressMap.get(a.getId());
                a.setCurrentProgress(userA.getCurrentProgress());
                a.setUnlocked(userA.isUnlocked());
            }
        }

        return base;
    }

    public static Achievement getNextTier(String baseId, int currentTier) {
        List<Achievement> defaults = getDefaultAchievements();

        for (Achievement a : defaults) {
            if (a.getBaseId().equals(baseId) && a.getTier() == currentTier + 1) {
                return a;
            }
        }
        return null;
    }

    public static List<Achievement> getCurrentTierAchievements(String username) {
        List<Achievement> all = AchievementDAO.loadAchievementsForUser(username);
        Map<String, Achievement> active = new HashMap<>();

        for (Achievement a : all) {
            String base = a.getBaseId();
            if (!active.containsKey(base) || a.getTier() > active.get(base).getTier()) {
                active.put(base, a);
            }
        }

        return new ArrayList<>(active.values());
    }
}
