package com.example.wallet.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertUser(UserEntity user);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    LiveData<UserEntity> getUserById(int id);

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    UserEntity getUserByIdSync(int id);

    @Update
    void updateUser(UserEntity user);

    @Query("UPDATE users SET password_hash = :passwordHash, salt = :salt WHERE id = :userId")
    void updatePassword(int userId, String passwordHash, String salt);

    @Query("UPDATE users SET biometric_enabled = :enabled WHERE id = :userId")
    void updateBiometricStatus(int userId, boolean enabled);

    @Delete
    void deleteUser(UserEntity user);

    @Query("DELETE FROM users WHERE id = :userId")
    void deleteUserById(int userId);
}
