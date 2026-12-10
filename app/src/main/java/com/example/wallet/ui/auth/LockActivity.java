package com.example.wallet.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.example.wallet.R;
import com.example.wallet.data.repository.UserRepository;
import com.example.wallet.security.BiometricHelper;
import com.example.wallet.ui.base.BaseActivity;
import com.example.wallet.ui.main.MainActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LockActivity extends BaseActivity {

    private AuthViewModel authViewModel;
    private TextInputEditText etMasterPassword;
    private MaterialButton btnUnlock;
    private MaterialButton btnBiometricUnlock;
    private MaterialButton btnLogout;
    private TextView tvLockUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lock);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        etMasterPassword = findViewById(R.id.et_master_password);
        btnUnlock = findViewById(R.id.btn_unlock);
        btnBiometricUnlock = findViewById(R.id.btn_biometric_unlock);
        btnLogout = findViewById(R.id.btn_lock_logout);
        tvLockUser = findViewById(R.id.tv_lock_user);

        String userName = sessionManager.getUserName();
        if (!userName.isEmpty()) {
            tvLockUser.setText("Welcome back, " + userName);
        }

        boolean canUseBiometrics = sessionManager.isBiometricEnabled() && BiometricHelper.isBiometricAvailable(this);
        if (canUseBiometrics) {
            btnBiometricUnlock.setVisibility(View.VISIBLE);
            triggerBiometricUnlock();
        } else {
            btnBiometricUnlock.setVisibility(View.GONE);
        }

        btnUnlock.setOnClickListener(v -> attemptPasswordUnlock());

        btnBiometricUnlock.setOnClickListener(v -> triggerBiometricUnlock());

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(LockActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void attemptPasswordUnlock() {
        String password = etMasterPassword.getText() != null ? etMasterPassword.getText().toString() : "";
        if (password.isEmpty()) {
            Toast.makeText(this, "Please enter your Master Password.", Toast.LENGTH_SHORT).show();
            return;
        }

        authViewModel.verifyMasterPassword(password, new UserRepository.RepositoryCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                onUnlockSuccess();
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(LockActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void triggerBiometricUnlock() {
        BiometricHelper.showBiometricPrompt(
                this,
                "Unlock SecureVault",
                "Authenticate using your biometric credential",
                "Cancel",
                new BiometricHelper.BiometricCallback() {
                    @Override
                    public void onSuccess() {
                        onUnlockSuccess();
                    }

                    @Override
                    public void onError(String errorString) {
                        Toast.makeText(LockActivity.this, "Biometric error: " + errorString, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailed() {
                        Toast.makeText(LockActivity.this, "Biometric authentication failed.", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void onUnlockSuccess() {
        sessionManager.setAppLocked(false);
        sessionManager.updateLastActiveTime();
        Intent intent = new Intent(LockActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    protected boolean shouldCheckAutoLock() {
        return false;
    }
}
