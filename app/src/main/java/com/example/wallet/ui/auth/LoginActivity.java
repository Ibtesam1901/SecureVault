package com.example.wallet.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.example.wallet.R;
import com.example.wallet.security.BiometricHelper;
import com.example.wallet.ui.base.BaseActivity;
import com.example.wallet.ui.main.MainActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends BaseActivity {

    private AuthViewModel authViewModel;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private MaterialButton btnLogin;
    private MaterialButton btnBiometricLogin;
    private TextView tvGoToRegister;
    private ProgressBar pbLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        etEmail = findViewById(R.id.et_login_email);
        etPassword = findViewById(R.id.et_login_password);
        btnLogin = findViewById(R.id.btn_login);
        btnBiometricLogin = findViewById(R.id.btn_login_biometric);
        tvGoToRegister = findViewById(R.id.tv_go_to_register);
        pbLogin = findViewById(R.id.pb_login);

        // Pre-fill email if user logged in previously
        String savedEmail = sessionManager.getUserEmail();
        if (!savedEmail.isEmpty()) {
            etEmail.setText(savedEmail);
        }

        // Show registration message if intent extra exists
        if (getIntent().hasExtra("MESSAGE")) {
            String msg = getIntent().getStringExtra("MESSAGE");
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            }
        }

        boolean canBiometric = sessionManager.isBiometricEnabled()
                && sessionManager.getUserId() != -1
                && BiometricHelper.isBiometricAvailable(this);

        if (canBiometric) {
            btnBiometricLogin.setVisibility(View.VISIBLE);
        } else {
            btnBiometricLogin.setVisibility(View.GONE);
        }

        setupObservers();

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
            authViewModel.login(email, password);
        });

        btnBiometricLogin.setOnClickListener(v -> {
            BiometricHelper.showBiometricPrompt(
                    LoginActivity.this,
                    "Biometric Login",
                    "Authenticate to access your vault",
                    "Cancel",
                    new BiometricHelper.BiometricCallback() {
                        @Override
                        public void onSuccess() {
                            sessionManager.setAppLocked(false);
                            sessionManager.updateLastActiveTime();
                            navigateToMain();
                        }

                        @Override
                        public void onError(String errorString) {
                            Toast.makeText(LoginActivity.this, "Biometric error: " + errorString, Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onFailed() {
                            Toast.makeText(LoginActivity.this, "Biometric authentication failed.", Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        });

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void setupObservers() {
        authViewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading != null && isLoading) {
                pbLogin.setVisibility(View.VISIBLE);
                btnLogin.setEnabled(false);
            } else {
                pbLogin.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
            }
        });

        authViewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });

        authViewModel.getUserLiveData().observe(this, user -> {
            if (user != null) {
                sessionManager.setAppLocked(false);
                navigateToMain();
            }
        });
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected boolean shouldCheckAutoLock() {
        return false;
    }
}
