package com.example.proyecto.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.proyecto.data.local.entities.SyncStatus;

@Dao
public interface SyncStatusDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSyncStatus(SyncStatus syncStatus);

    @Update
    void updateSyncStatus(SyncStatus syncStatus);

    @Query("SELECT * FROM sync_status WHERE entityType = :entityType")
    SyncStatus getSyncStatus(String entityType);

    @Query("UPDATE sync_status SET lastSyncTime = :timestamp WHERE entityType = :entityType")
    void updateLastSyncTime(String entityType, long timestamp);

    @Query("UPDATE sync_status SET isSyncing = :isSyncing WHERE entityType = :entityType")
    void updateSyncingStatus(String entityType, boolean isSyncing);

    @Query("DELETE FROM sync_status WHERE entityType = :entityType")
    void deleteSyncStatus(String entityType);
}
