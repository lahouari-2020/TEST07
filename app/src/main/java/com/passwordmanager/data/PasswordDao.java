package com.passwordmanager.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PasswordDao {
    @Insert
    void insert(Password password);

    @Update
    void update(Password password);

    @Delete
    void delete(Password password);

    @Query("SELECT * FROM passwords ORDER BY siteName ASC")
    LiveData<List<Password>> getAllPasswords();

    @Query("SELECT * FROM passwords ORDER BY siteName ASC")
    List<Password> getAllPasswordsSync();

    @Query("SELECT * FROM passwords WHERE siteName LIKE :query OR username LIKE :query ORDER BY siteName ASC")
    LiveData<List<Password>> searchPasswords(String query);

    @Query("SELECT * FROM passwords WHERE id = :id")
    Password getPasswordById(int id);
}