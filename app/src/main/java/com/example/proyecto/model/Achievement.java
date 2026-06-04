package com.example.proyecto.model;

public class Achievement {
    private Long id;
    private String title;
    private String description;
    private String badgeIcon;
    private String category; // COURSES, QUIZZES, COMMUNITY, LEARNING_STREAK
    private int requiredValue;
    private boolean isUnlocked;
    private long unlockedDate;
    private int rarity; // 1-5, donde 5 es más raro

    public Achievement() {}

    public Achievement(String title, String description, String category, int requiredValue) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.requiredValue = requiredValue;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBadgeIcon() { return badgeIcon; }
    public void setBadgeIcon(String badgeIcon) { this.badgeIcon = badgeIcon; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getRequiredValue() { return requiredValue; }
    public void setRequiredValue(int requiredValue) { this.requiredValue = requiredValue; }

    public boolean isUnlocked() { return isUnlocked; }
    public void setUnlocked(boolean unlocked) { isUnlocked = unlocked; }

    public long getUnlockedDate() { return unlockedDate; }
    public void setUnlockedDate(long unlockedDate) { this.unlockedDate = unlockedDate; }

    public int getRarity() { return rarity; }
    public void setRarity(int rarity) { this.rarity = rarity; }

    public String getRarityLabel() {
        switch (rarity) {
            case 5: return "Legendario";
            case 4: return "Épico";
            case 3: return "Raro";
            case 2: return "Poco Común";
            case 1: return "Común";
            default: return "Desconocido";
        }
    }

    public String getEmoji() {
        switch (category) {
            case "COURSES": return "🎓";
            case "QUIZZES": return "📚";
            case "COMMUNITY": return "👥";
            case "LEARNING_STREAK": return "🔥";
            default: return "⭐";
        }
    }

    public static Achievement createCourseCompletionAchievement(int courseCount) {
        Achievement achievement = new Achievement();
        achievement.setTitle("Completador de Cursos");
        achievement.setDescription("Completa " + courseCount + " cursos");
        achievement.setCategory("COURSES");
        achievement.setRequiredValue(courseCount);
        achievement.setRarity(3);
        return achievement;
    }

    public static Achievement createStreakAchievement(int days) {
        Achievement achievement = new Achievement();
        achievement.setTitle("Racha de " + days + " Días");
        achievement.setDescription("Aprende durante " + days + " días consecutivos");
        achievement.setCategory("LEARNING_STREAK");
        achievement.setRequiredValue(days);
        achievement.setRarity(4);
        return achievement;
    }
}
