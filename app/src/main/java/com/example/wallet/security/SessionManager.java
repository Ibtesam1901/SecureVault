package com.example.wallet.security;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class SessionManager {

    private static final String PREF_NAME = "secure_vault_encrypted_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_BIOMETRIC_ENABLED = "biometric_enabled";
    private static final String KEY_AUTO_LOCK_TIMEOUT_MINS = "auto_lock_timeout_mins";
    private static final String KEY_FAILED_ATTEMPTS = "failed_attempts";
    private static final String KEY_LOCKOUT_TIMESTAMP = "lockout_timestamp";
    private static final String KEY_LAST_ACTIVE_TIME = "last_active_time";
    private static final String KEY_IS_LOCKED = "is_locked";

    private static SessionManager instance;
    private SharedPreferences prefs;

    private SessionManager(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context.getApplicationContext())
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            prefs = EncryptedSharedPreferences.create(
                    context.getApplicationContext(),
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to standard SharedPreferences if EncryptedSharedPreferences fails
            prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    public void saveUserSession(int userId, String email, String fullName, boolean biometricEnabled) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_NAME, fullName);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putBoolean(KEY_BIOMETRIC_ENABLED, biometricEnabled);
        editor.putBoolean(KEY_IS_LOCKED, false);
        editor.putLong(KEY_LAST_ACTIVE_TIME, System.currentTimeMillis());
        editor.apply();
        resetFailedAttempts();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) && getUserId() != -1;
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    public void setUserName(String name) {
        prefs.edit().putString(KEY_USER_NAME, name).apply();
    }

    public boolean isBiometricEnabled() {
        return prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false);
    }

    public void setBiometricEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply();
    }

    public int getAutoLockTimeoutMins() {
        return prefs.getInt(KEY_AUTO_LOCK_TIMEOUT_MINS, 5); // Default 5 mins
    }

    public void setAutoLockTimeoutMins(int mins) {
        prefs.edit().putInt(KEY_AUTO_LOCK_TIMEOUT_MINS, mins).apply();
    }

    public boolean isAppLocked() {
        return prefs.getBoolean(KEY_IS_LOCKED, false);
    }

    public void setAppLocked(boolean locked) {
        prefs.edit().putBoolean(KEY_IS_LOCKED, locked).apply();
    }

    public void updateLastActiveTime() {
        prefs.edit().putLong(KEY_LAST_ACTIVE_TIME, System.currentTimeMillis()).apply();
    }

    public long getLastActiveTime() {
        return prefs.getLong(KEY_LAST_ACTIVE_TIME, System.currentTimeMillis());
    }

    public boolean isTimedOut() {
        if (!isLoggedIn()) return false;
        long lastActive = getLastActiveTime();
        long timeoutMillis = getAutoLockTimeoutMins() * 60 * 1000L;
        return (System.currentTimeMillis() - lastActive) > timeoutMillis;
    }

    // Failed login lockout methods
    public int incrementFailedAttempts() {
        int attempts = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1;
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_FAILED_ATTEMPTS, attempts);
        if (attempts >= 5) {
            editor.putLong(KEY_LOCKOUT_TIMESTAMP, System.currentTimeMillis());
        }
        editor.apply();
        return attempts;
    }

    public int getFailedAttempts() {
        return prefs.getInt(KEY_FAILED_ATTEMPTS, 0);
    }

    public void resetFailedAttempts() {
        prefs.edit().putInt(KEY_FAILED_ATTEMPTS, 0).putLong(KEY_LOCKOUT_TIMESTAMP, 0).apply();
    }

    public boolean isLockedOut() {
        int attempts = getFailedAttempts();
        if (attempts < 5) {
            return false;
        }
        long lockoutTime = prefs.getLong(KEY_LOCKOUT_TIMESTAMP, 0);
        long elapsed = System.currentTimeMillis() - lockoutTime;
        if (elapsed > 30000) { // 30 seconds lockout
            resetFailedAttempts();
            return false;
        }
        return true;
    }

    public long getRemainingLockoutSeconds() {
        long lockoutTime = prefs.getLong(KEY_LOCKOUT_TIMESTAMP, 0);
        long elapsed = System.currentTimeMillis() - lockoutTime;
        long remaining = 30000 - elapsed;
        return remaining > 0 ? (remaining / 1000) + 1 : 0;
    }

    public void logout() {
        prefs.edit()
                .remove(KEY_USER_ID)
                .remove(KEY_USER_EMAIL)
                .remove(KEY_USER_NAME)
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .putBoolean(KEY_IS_LOCKED, false)
                .apply();
    }
}
