package com.example.proyecto.data.local.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sync_status")
public class SyncStatus {
    @PrimaryKey
    @NonNull
    public String entityType; // "COURSES", "MODULES", "LESSONS"
    public long lastSyncTime;
    public boolean isSyncing;
    public String lastError;

    public SyncStatus() {}

    public SyncStatus(String entityType) {
        this.entityType = entityType;
        this.lastSyncTime = 0;
        this.isSyncing = false;
    }

    public boolean needsSync(long syncIntervalMs) {
        return System.currentTimeMillis() - lastSyncTime > syncIntervalMs;
    }

    public void updateSync(boolean success, String error) {
        this.lastSyncTime = System.currentTimeMillis();
        this.isSyncing = false;
        this.lastError = error;
    }
}
