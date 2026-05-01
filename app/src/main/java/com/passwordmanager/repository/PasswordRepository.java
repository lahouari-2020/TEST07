package com.passwordmanager.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.passwordmanager.data.Password;
import com.passwordmanager.data.PasswordDao;
import com.passwordmanager.data.PasswordDatabase;
import com.passwordmanager.util.CryptoUtil;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PasswordRepository {
    private final PasswordDao passwordDao;
    private final PasswordDatabase database;
    private final LiveData<List<Password>> allPasswords;
    private final ExecutorService executorService;

    public PasswordRepository(Application application) {
        database = PasswordDatabase.getDatabase(application);
        passwordDao = database.passwordDao();
        allPasswords = passwordDao.getAllPasswords();
        executorService = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<Password>> getAllPasswords() {
        return allPasswords;
    }

    public LiveData<List<Password>> searchPasswords(String query) {
        return passwordDao.searchPasswords("%" + query + "%");
    }

    public void insert(Password password) {
        executorService.execute(() -> passwordDao.insert(password));
    }

    public void update(Password password) {
        executorService.execute(() -> {
            password.setUpdatedAt(System.currentTimeMillis());
            passwordDao.update(password);
        });
    }

    public void delete(Password password) {
        executorService.execute(() -> passwordDao.delete(password));
    }

    public void getPasswordById(int id, PasswordCallback callback) {
        executorService.execute(() -> {
            Password password = passwordDao.getPasswordById(id);
            callback.onResult(password);
        });
    }

    public void changeMasterPassword(String oldMasterPassword, String newMasterPassword, OperationCallback callback) {
        executorService.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    List<Password> passwords = passwordDao.getAllPasswordsSync();
                    for (Password password : passwords) {
                        try {
                            String decrypted = CryptoUtil.decrypt(password.getEncryptedPassword(), oldMasterPassword);
                            String reEncrypted = CryptoUtil.encrypt(decrypted, newMasterPassword);
                            password.setEncryptedPassword(reEncrypted);
                            password.setUpdatedAt(System.currentTimeMillis());
                            passwordDao.update(password);
                        } catch (Exception e) {
                            throw new RuntimeException("Failed to re-encrypt passwords", e);
                        }
                    }
                });
                callback.onComplete(true);
            } catch (Exception e) {
                callback.onComplete(false);
            }
        });
    }

    public interface PasswordCallback {
        void onResult(Password password);
    }

    public interface OperationCallback {
        void onComplete(boolean success);
    }
}