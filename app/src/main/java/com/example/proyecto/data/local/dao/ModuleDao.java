package com.example.proyecto.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.proyecto.data.local.entities.ModuleEntity;

import java.util.List;

@Dao
public interface ModuleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertModule(ModuleEntity module);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertModules(List<ModuleEntity> modules);

    @Query("SELECT * FROM modules WHERE courseId = :courseId ORDER BY orderNumber ASC")
    List<ModuleEntity> getModulesByCourse(long courseId);

    @Query("DELETE FROM modules WHERE courseId = :courseId")
    void deleteModulesByCourse(long courseId);

    @Query("SELECT COUNT(*) FROM modules")
    int getModuleCount();
}
