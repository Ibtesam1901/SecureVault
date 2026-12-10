package com.example.wallet.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.wallet.data.db.AppDatabase;
import com.example.wallet.data.db.UserDao;
import com.example.wallet.data.db.UserEntity;
import com.example.wallet.data.db.VaultItemDao;
import com.example.wallet.security.PasswordHasher;
import com.example.wallet.security.SessionManager;
import com.example.wallet.utils.AppExecutors;

public class UserRepository {

    private static UserRepository instance;
    private final UserDao userDao;
    private final VaultItemDao vaultItemDao;
    private final AppExecutors executors;
    private final SessionManager sessionManager;

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    private UserRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.userDao = db.userDao();
        this.vaultItemDao = db.vaultItemDao();
        this.executors = AppExecutors.getInstance();
        this.sessionManager = SessionManager.getInstance(context);
    }

    public static synchronized UserRepository getInstance(Context context) {
        if (instance == null) {
            instance = new UserRepository(context);
        }
        return instance;
    }

    public void registerUser(final String fullName, final String email, final String phone, final String password, final RepositoryCallback<UserEntity> callback) {
        executors.diskIO().execute(() -> {
            UserEntity existingUser = userDao.getUserByEmail(email);
            if (existingUser != null) {
                executors.mainThread().execute(() -> callback.onError("An account with this email already exists."));
                return;
            }

            String salt = PasswordHasher.generateSalt();
            String hash = PasswordHasher.hashPassword(password, salt);
            if (hash == null) {
                executors.mainThread().execute(() -> callback.onError("Failed to secure password. Please try again."));
                return;
            }

            UserEntity newUser = new UserEntity(
                    fullName,
                    email.toLowerCase().trim(),
                    phone.trim(),
                    hash,
                    salt,
                    System.currentTimeMillis(),
                    false
            );

            long id = userDao.insertUser(newUser);
            if (id > 0) {
                newUser.setId((int) id);
                executors.mainThread().execute(() -> callback.onSuccess(newUser));
            } else {
                executors.mainThread().execute(() -> callback.onError("Failed to register user."));
            }
        });
    }

    public void loginUser(final String email, final String password, final RepositoryCallback<UserEntity> callback) {
        if (sessionManager.isLockedOut()) {
            long remaining = sessionManager.getRemainingLockoutSeconds();
            callback.onError("Account locked due to 5 failed attempts. Try again in " + remaining + " seconds.");
            return;
        }

        executors.diskIO().execute(() -> {
            UserEntity user = userDao.getUserByEmail(email.toLowerCase().trim());
            if (user == null) {
                int attempts = sessionManager.incrementFailedAttempts();
                executors.mainThread().execute(() -> {
                    if (attempts >= 5) {
                        callback.onError("Account locked due to 5 failed attempts. Please wait 30 seconds.");
                    } else {
                        callback.onError("Invalid email or password. Attempt " + attempts + "/5");
                    }
                });
                return;
            }

            boolean isValid = PasswordHasher.verifyPassword(password, user.getPasswordHash(), user.getSalt());
            if (isValid) {
                sessionManager.saveUserSession(user.getId(), user.getEmail(), user.getFullName(), user.isBiometricEnabled());
                executors.mainThread().execute(() -> callback.onSuccess(user));
            } else {
                int attempts = sessionManager.incrementFailedAttempts();
                executors.mainThread().execute(() -> {
                    if (attempts >= 5) {
                        callback.onError("Account locked due to 5 failed attempts. Please wait 30 seconds.");
                    } else {
                        callback.onError("Invalid email or password. Attempt " + attempts + "/5");
                    }
                });
            }
        });
    }

    public LiveData<UserEntity> getUserById(int userId) {
        return userDao.getUserById(userId);
    }

    public void verifyMasterPassword(final int userId, final String password, final RepositoryCallback<Boolean> callback) {
        executors.diskIO().execute(() -> {
            UserEntity user = userDao.getUserByIdSync(userId);
            if (user == null) {
                executors.mainThread().execute(() -> callback.onError("User not found."));
                return;
            }
            boolean isValid = PasswordHasher.verifyPassword(password, user.getPasswordHash(), user.getSalt());
            executors.mainThread().execute(() -> {
                if (isValid) {
                    callback.onSuccess(true);
                } else {
                    callback.onError("Incorrect Master Password.");
                }
            });
        });
    }

    public void updatePassword(final int userId, final String oldPassword, final String newPassword, final RepositoryCallback<Boolean> callback) {
        executors.diskIO().execute(() -> {
            UserEntity user = userDao.getUserByIdSync(userId);
            if (user == null) {
                executors.mainThread().execute(() -> callback.onError("User not found."));
                return;
            }
            boolean isValid = PasswordHasher.verifyPassword(oldPassword, user.getPasswordHash(), user.getSalt());
            if (!isValid) {
                executors.mainThread().execute(() -> callback.onError("Current password is incorrect."));
                return;
            }

            String newSalt = PasswordHasher.generateSalt();
            String newHash = PasswordHasher.hashPassword(newPassword, newSalt);
            userDao.updatePassword(userId, newHash, newSalt);

            executors.mainThread().execute(() -> callback.onSuccess(true));
        });
    }

    public void updateProfile(final int userId, final String fullName, final String phone, final RepositoryCallback<Boolean> callback) {
        executors.diskIO().execute(() -> {
            UserEntity user = userDao.getUserByIdSync(userId);
            if (user != null) {
                user.setFullName(fullName);
                user.setPhone(phone);
                userDao.updateUser(user);
                sessionManager.setUserName(fullName);
                executors.mainThread().execute(() -> callback.onSuccess(true));
            } else {
                executors.mainThread().execute(() -> callback.onError("User not found."));
            }
        });
    }

    public void updateBiometricStatus(final int userId, final boolean enabled, final RepositoryCallback<Boolean> callback) {
        executors.diskIO().execute(() -> {
            userDao.updateBiometricStatus(userId, enabled);
            sessionManager.setBiometricEnabled(enabled);
            executors.mainThread().execute(() -> callback.onSuccess(enabled));
        });
    }

    public void deleteAccount(final int userId, final RepositoryCallback<Boolean> callback) {
        executors.diskIO().execute(() -> {
            vaultItemDao.deleteAllItemsForUser(userId);
            userDao.deleteUserById(userId);
            sessionManager.logout();
            executors.mainThread().execute(() -> callback.onSuccess(true));
        });
    }
}
