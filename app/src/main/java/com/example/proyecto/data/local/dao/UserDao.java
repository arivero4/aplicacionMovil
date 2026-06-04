package com.example.proyecto.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.proyecto.data.local.entities.UserEntity;

@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertUser(UserEntity user);

    @Query("SELECT * FROM users WHERE isActive = 1 LIMIT 1")
    UserEntity getActiveUser();

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    UserEntity getUserByUsername(String username);

    @Query("SELECT * FROM users WHERE email = :email AND passwordHash = :passwordHash LIMIT 1")
    UserEntity validateCredentials(String email, String passwordHash);

    @Query("UPDATE users SET isActive = 0")
    void deactivateAllUsers();

    @Query("UPDATE users SET isActive = 1, loginTime = :loginTime WHERE id = :userId")
    void setActiveUser(long userId, long loginTime);

    @Query("SELECT COUNT(*) FROM users WHERE email = :email")
    int countByEmail(String email);

    @Query("DELETE FROM users")
    void deleteAllUsers();

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    UserEntity getUserById(long userId);

    @Query("SELECT * FROM users ORDER BY username ASC")
    java.util.List<UserEntity> getAllUsers();
}
