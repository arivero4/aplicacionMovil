package com.example.proyecto.model;

public class MediaContent {
    private Long id;
    private Long lessonId;
    private String type; // VIDEO, PDF, IMAGE, DOCUMENT
    private String url;
    private String title;
    private String description;
    private long duration; // en segundos para videos
    private long fileSize;
    private boolean isDownloadable;

    public MediaContent() {}

    public MediaContent(Long lessonId, String type, String url, String title) {
        this.lessonId = lessonId;
        this.type = type;
        this.url = url;
        this.title = title;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLessonId() { return lessonId; }
    public void setLessonId(Long lessonId) { this.lessonId = lessonId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public long getDuration() { return duration; }
    public void setDuration(long duration) { this.duration = duration; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public boolean isDownloadable() { return isDownloadable; }
    public void setDownloadable(boolean downloadable) { isDownloadable = downloadable; }

    public boolean isVideo() {
        return type != null && type.equals("VIDEO");
    }

    public boolean isPdf() {
        return type != null && type.equals("PDF");
    }

    public String getFormattedDuration() {
        if (duration == 0) return "";
        long minutes = duration / 60;
        long seconds = duration % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public String getFormattedFileSize() {
        if (fileSize == 0) return "0 B";
        int unit = 1024;
        if (fileSize < unit) return fileSize + " B";
        int exp = (int) (Math.log(fileSize) / Math.log(unit));
        String[] units = {"B", "KB", "MB", "GB"};
        return String.format("%.1f %s", fileSize / Math.pow(unit, exp), units[exp]);
    }
}
