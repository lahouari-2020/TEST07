package com.passwordmanager.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.passwordmanager.data.Password;
import com.passwordmanager.repository.PasswordRepository;

import java.util.List;

public class PasswordViewModel extends AndroidViewModel {
    private final PasswordRepository repository;
    private final LiveData<List<Password>> allPasswords;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    public PasswordViewModel(@NonNull Application application) {
        super(application);
        repository = new PasswordRepository(application);
        allPasswords = repository.getAllPasswords();
    }

    public LiveData<List<Password>> getAllPasswords() {
        return allPasswords;
    }

    public LiveData<List<Password>> getSearchResults() {
        return Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.isEmpty()) {
                return repository.getAllPasswords();
            } else {
                return repository.searchPasswords(query);
            }
        });
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void insert(Password password) {
        repository.insert(password);
    }

    public void update(Password password) {
        repository.update(password);
    }

    public void delete(Password password) {
        repository.delete(password);
    }

    public void changeMasterPassword(String oldMasterPassword, String newMasterPassword, PasswordRepository.OperationCallback callback) {
        repository.changeMasterPassword(oldMasterPassword, newMasterPassword, callback);
    }
}