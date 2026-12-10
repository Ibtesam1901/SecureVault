package com.example.wallet.ui.auth;

import android.app.Application;
import android.util.Patterns;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.wallet.data.db.UserEntity;
import com.example.wallet.data.repository.UserRepository;
import com.example.wallet.security.SessionManager;

import java.util.regex.Pattern;

public class AuthViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final SessionManager sessionManager;

    private final MutableLiveData<UserEntity> userLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<String> successMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> registerSuccess = new MutableLiveData<>();

    // Password policy: At least 8 chars, 1 uppercase, 1 lowercase, 1 digit, 1 special character
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_\\-\\.\\?\\*]).{8,}$");

    public AuthViewModel(@NonNull Application application) {
        super(application);
        userRepository = UserRepository.getInstance(application);
        sessionManager = SessionManager.getInstance(application);
    }

    public LiveData<UserEntity> getUserLiveData() {
        return userLiveData;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<String> getSuccessMessage() {
        return successMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Boolean> getRegisterSuccess() {
        return registerSuccess;
    }

    public void login(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            errorMessage.setValue("Please enter your email.");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            errorMessage.setValue("Please enter a valid email address.");
            return;
        }
        if (password == null || password.isEmpty()) {
            errorMessage.setValue("Please enter your password.");
            return;
        }

        isLoading.setValue(true);
        userRepository.loginUser(email, password, new UserRepository.RepositoryCallback<UserEntity>() {
            @Override
            public void onSuccess(UserEntity user) {
                isLoading.setValue(false);
                userLiveData.setValue(user);
            }

            @Override
            public void onError(String error) {
                isLoading.setValue(false);
                errorMessage.setValue(error);
            }
        });
    }

    public void register(String fullName, String email, String phone, String password, String confirmPassword) {
        if (fullName == null || fullName.trim().isEmpty()) {
            errorMessage.setValue("Full Name is required.");
            return;
        }
        if (email == null || email.trim().isEmpty()) {
            errorMessage.setValue("Email address is required.");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            errorMessage.setValue("Please enter a valid email address.");
            return;
        }
        if (phone == null || phone.trim().isEmpty()) {
            errorMessage.setValue("Phone number is required.");
            return;
        }
        if (password == null || password.isEmpty()) {
            errorMessage.setValue("Password is required.");
            return;
        }
        if (password.length() < 8) {
            errorMessage.setValue("Password must be at least 8 characters long.");
            return;
        }
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            errorMessage.setValue("Password must include uppercase, lowercase, a digit, and a special character.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            errorMessage.setValue("Passwords do not match.");
            return;
        }

        isLoading.setValue(true);
        userRepository.registerUser(fullName, email, phone, password, new UserRepository.RepositoryCallback<UserEntity>() {
            @Override
            public void onSuccess(UserEntity user) {
                isLoading.setValue(false);
                successMessage.setValue("Registration successful! Please login with your credentials.");
                registerSuccess.setValue(true);
            }

            @Override
            public void onError(String error) {
                isLoading.setValue(false);
                errorMessage.setValue(error);
            }
        });
    }

    public void verifyMasterPassword(String password, final UserRepository.RepositoryCallback<Boolean> callback) {
        int userId = sessionManager.getUserId();
        if (userId == -1) {
            callback.onError("User not logged in.");
            return;
        }
        userRepository.verifyMasterPassword(userId, password, callback);
    }
}
