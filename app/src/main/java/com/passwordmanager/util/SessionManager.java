package com.passwordmanager.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "PasswordManagerSession";
    private static final String KEY_MASTER_PASSWORD_HASH = "master_password_hash";
    private static final String KEY_IS_SETUP_COMPLETE = "is_setup_complete";
    
    private final SharedPreferences prefs;
    private static SessionManager instance;

    private SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    public void setMasterPassword(String password) {
        String hash = CryptoUtil.hashPassword(password);
        prefs.edit()
                .putString(KEY_MASTER_PASSWORD_HASH, hash)
                .putBoolean(KEY_IS_SETUP_COMPLETE, true)
                .apply();
    }

    public boolean verifyMasterPassword(String password) {
        String storedHash = prefs.getString(KEY_MASTER_PASSWORD_HASH, "");
        String inputHash = CryptoUtil.hashPassword(password);
        return storedHash.equals(inputHash);
    }

    public boolean isSetupComplete() {
        return prefs.getBoolean(KEY_IS_SETUP_COMPLETE, false);
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}