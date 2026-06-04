package com.example.proyecto.model;

import java.util.ArrayList;
import java.util.List;

public class Comment {
    private Long id;
    private Long lessonId;
    private Long userId;
    private String userName;
    private String content;
    private long createdAt;
    private long updatedAt;
    private int likes;
    private boolean likedByCurrentUser;
    private List<Comment> replies;

    public Comment() {
        this.replies = new ArrayList<>();
    }

    public Comment(Long lessonId, Long userId, String userName, String content) {
        this.lessonId = lessonId;
        this.userId = userId;
        this.userName = userName;
        this.content = content;
        this.replies = new ArrayList<>();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLessonId() { return lessonId; }
    public void setLessonId(Long lessonId) { this.lessonId = lessonId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }

    public boolean isLikedByCurrentUser() { return likedByCurrentUser; }
    public void setLikedByCurrentUser(boolean liked) { this.likedByCurrentUser = liked; }

    public List<Comment> getReplies() { return replies; }
    public void setReplies(List<Comment> replies) { this.replies = replies; }

    public void addReply(Comment reply) {
        if (replies == null) {
            replies = new ArrayList<>();
        }
        replies.add(reply);
    }

    public int getReplyCount() {
        return replies != null ? replies.size() : 0;
    }

    public String getTimeAgo() {
        long now = System.currentTimeMillis();
        long diff = now - createdAt;

        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (seconds < 60) return "Hace poco";
        if (minutes < 60) return minutes + "m";
        if (hours < 24) return hours + "h";
        return days + "d";
    }
}
