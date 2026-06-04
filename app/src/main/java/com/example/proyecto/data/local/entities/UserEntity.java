package com.example.proyecto.data.local.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "users", indices = {@Index(value = "email", unique = true)})
public class UserEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String username;
    public String email;
    public String passwordHash; // contraseña hasheada con SHA-256
    public String role;
    public long loginTime;
    public boolean isActive;

    public UserEntity() {}

    @Ignore
    public UserEntity(@NonNull String username, String email, String passwordHash, String role) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.loginTime = 0;
        this.isActive = false;
    }
}
