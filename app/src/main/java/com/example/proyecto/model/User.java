package com.example.proyecto.model;

public class User {
    private Long id;
    private String username;
    private String email;
    private String avatar;
    private String bio;
    private String role;
    private int followersCount;
    private int followingCount;
    private int coursesCompleted;
    private double averageGrade;
    private long joinDate;
    private boolean isFollowing;

    public User() {}

    public User(Long id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public int getFollowersCount() { return followersCount; }
    public void setFollowersCount(int followersCount) { this.followersCount = followersCount; }

    public int getFollowingCount() { return followingCount; }
    public void setFollowingCount(int followingCount) { this.followingCount = followingCount; }

    public int getCoursesCompleted() { return coursesCompleted; }
    public void setCoursesCompleted(int coursesCompleted) { this.coursesCompleted = coursesCompleted; }

    public double getAverageGrade() { return averageGrade; }
    public void setAverageGrade(double averageGrade) { this.averageGrade = averageGrade; }

    public long getJoinDate() { return joinDate; }
    public void setJoinDate(long joinDate) { this.joinDate = joinDate; }

    public boolean isFollowing() { return isFollowing; }
    public void setFollowing(boolean following) { isFollowing = following; }

    public String getProfileCompletionPercentage() {
        int completed = 0;
        if (username != null && !username.isEmpty()) completed += 20;
        if (avatar != null && !avatar.isEmpty()) completed += 20;
        if (bio != null && !bio.isEmpty()) completed += 20;
        if (coursesCompleted > 0) completed += 20;
        if (averageGrade > 0) completed += 20;
        return completed + "%";
    }

    public boolean isInstructor() {
        return role != null && role.equals("INSTRUCTOR");
    }

    public boolean isAdmin() {
        return role != null && role.equals("ADMIN");
    }
}
