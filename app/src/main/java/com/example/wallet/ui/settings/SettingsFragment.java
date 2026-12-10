package com.example.wallet.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.wallet.R;
import com.example.wallet.data.db.UserEntity;
import com.example.wallet.data.repository.UserRepository;
import com.example.wallet.security.BiometricHelper;
import com.example.wallet.security.SessionManager;
import com.example.wallet.ui.auth.LoginActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

public class SettingsFragment extends Fragment {

    private SessionManager sessionManager;
    private UserRepository userRepository;

    private TextView tvName;
    private TextView tvEmail;
    private TextView tvPhone;
    private MaterialSwitch switchBiometric;
    private Spinner spinnerAutoLock;

    private final String[] timeoutOptions = {"1 minute", "5 minutes", "15 minutes"};
    private final int[] timeoutValues = {1, 5, 15};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = SessionManager.getInstance(requireContext());
        userRepository = UserRepository.getInstance(requireContext());

        tvName = view.findViewById(R.id.tv_settings_name);
        tvEmail = view.findViewById(R.id.tv_settings_email);
        tvPhone = view.findViewById(R.id.tv_settings_phone);
        MaterialButton btnEditProfile = view.findViewById(R.id.btn_edit_profile);
        switchBiometric = view.findViewById(R.id.switch_biometric);
        spinnerAutoLock = view.findViewById(R.id.spinner_autolock);
        View llChangePassword = view.findViewById(R.id.ll_change_password);
        MaterialButton btnLogout = view.findViewById(R.id.btn_logout);
        MaterialButton btnDeleteAccount = view.findViewById(R.id.btn_delete_account);

        loadUserData();
        setupBiometricSwitch();
        setupAutoLockSpinner();

        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        llChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        btnDeleteAccount.setOnClickListener(v -> showDeleteAccountDialog());
    }

    private void loadUserData() {
        int userId = sessionManager.getUserId();
        userRepository.getUserById(userId).observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                tvName.setText(user.getFullName());
                tvEmail.setText(user.getEmail());
                tvPhone.setText(user.getPhone().isEmpty() ? "No phone number added" : user.getPhone());
                switchBiometric.setChecked(user.isBiometricEnabled());
            }
        });
    }

    private void setupBiometricSwitch() {
        switchBiometric.setOnClickListener(v -> {
            boolean enable = switchBiometric.isChecked();
            if (enable && !BiometricHelper.isBiometricAvailable(requireContext())) {
                switchBiometric.setChecked(false);
                Toast.makeText(getContext(), "Biometrics not supported or enrolled on this device.", Toast.LENGTH_SHORT).show();
                return;
            }

            int userId = sessionManager.getUserId();
            userRepository.updateBiometricStatus(userId, enable, new UserRepository.RepositoryCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean result) {
                    Toast.makeText(getContext(), enable ? "Biometric login enabled" : "Biometric login disabled", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String errorMessage) {
                    switchBiometric.setChecked(!enable);
                    Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void setupAutoLockSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, timeoutOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAutoLock.setAdapter(adapter);

        int currentMins = sessionManager.getAutoLockTimeoutMins();
        int selectedIndex = 1; // Default 5 mins
        for (int i = 0; i < timeoutValues.length; i++) {
            if (timeoutValues[i] == currentMins) {
                selectedIndex = i;
                break;
            }
        }
        spinnerAutoLock.setSelection(selectedIndex);

        spinnerAutoLock.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sessionManager.setAutoLockTimeoutMins(timeoutValues[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void showEditProfileDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_profile, null);
        TextInputEditText etName = dialogView.findViewById(R.id.et_dialog_name);
        TextInputEditText etPhone = dialogView.findViewById(R.id.et_dialog_phone);

        etName.setText(tvName.getText());
        etPhone.setText(tvPhone.getText().toString().equals("No phone number added") ? "" : tvPhone.getText());

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Profile")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText() != null ? etName.getText().toString().trim() : "";
                    String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";

                    if (name.isEmpty()) {
                        Toast.makeText(getContext(), "Name cannot be empty.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int userId = sessionManager.getUserId();
                    userRepository.updateProfile(userId, name, phone, new UserRepository.RepositoryCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            Toast.makeText(getContext(), "Profile updated!", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showChangePasswordDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_change_password, null);
        TextInputEditText etCurrent = dialogView.findViewById(R.id.et_dialog_current_pass);
        TextInputEditText etNew = dialogView.findViewById(R.id.et_dialog_new_pass);
        TextInputEditText etConfirm = dialogView.findViewById(R.id.et_dialog_confirm_new_pass);

        new AlertDialog.Builder(requireContext())
                .setTitle("Change Master Password")
                .setView(dialogView)
                .setPositiveButton("Update", (dialog, which) -> {
                    String currentPass = etCurrent.getText() != null ? etCurrent.getText().toString() : "";
                    String newPass = etNew.getText() != null ? etNew.getText().toString() : "";
                    String confirmPass = etConfirm.getText() != null ? etConfirm.getText().toString() : "";

                    if (currentPass.isEmpty() || newPass.isEmpty()) {
                        Toast.makeText(getContext(), "Please fill all password fields.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (newPass.length() < 8) {
                        Toast.makeText(getContext(), "New password must be at least 8 characters.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!newPass.equals(confirmPass)) {
                        Toast.makeText(getContext(), "New passwords do not match.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int userId = sessionManager.getUserId();
                    userRepository.updatePassword(userId, currentPass, newPass, new UserRepository.RepositoryCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            Toast.makeText(getContext(), "Master password changed successfully!", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDeleteAccountDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? ALL encrypted vault items and saved credentials will be permanently erased!")
                .setPositiveButton("Delete Forever", (dialog, which) -> {
                    int userId = sessionManager.getUserId();
                    userRepository.deleteAccount(userId, new UserRepository.RepositoryCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            Toast.makeText(getContext(), "Account erased.", Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(requireContext(), LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
