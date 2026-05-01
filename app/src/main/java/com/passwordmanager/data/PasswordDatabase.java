package com.passwordmanager.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Password.class}, version = 1, exportSchema = false)
public abstract class PasswordDatabase extends RoomDatabase {
    public abstract PasswordDao passwordDao();

    private static volatile PasswordDatabase INSTANCE;

    public static PasswordDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (PasswordDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            PasswordDatabase.class,
                            "password_database"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}