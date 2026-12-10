package com.example.wallet.ui.vault;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

import com.example.wallet.R;
import com.example.wallet.data.db.VaultItemEntity;
import com.example.wallet.data.repository.UserRepository;
import com.example.wallet.data.repository.VaultRepository;
import com.example.wallet.security.BiometricHelper;
import com.example.wallet.ui.auth.AuthViewModel;
import com.example.wallet.ui.base.BaseActivity;
import com.example.wallet.ui.main.VaultViewModel;
import com.example.wallet.utils.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;

public class VaultItemDetailActivity extends BaseActivity {

    private VaultViewModel vaultViewModel;
    private AuthViewModel authViewModel;

    private Chip chipCategory;
    private TextView tvTitle;

    private View rowUsername;
    private TextView tvUsername;
    private MaterialButton btnCopyUsername;

    private View rowEmail;
    private TextView tvEmail;
    private MaterialButton btnCopyEmail;

    private View rowPassword;
    private TextView tvPassword;
    private MaterialButton btnTogglePassword;
    private MaterialButton btnCopyPassword;

    private View rowWebsite;
    private TextView tvWebsite;
    private MaterialButton btnCopyWebsite;

    private View rowGovId;
    private TextView tvGovIdLabel;
    private TextView tvGovIdNumber;
    private MaterialButton btnToggleGovId;
    private MaterialButton btnCopyGovId;

    private View rowCard;
    private TextView tvCardDigits;

    private View rowNotes;
    private TextView tvNotes;
    private MaterialButton btnToggleNotes;
    private MaterialButton btnCopyNotes;

    private MaterialButton btnEdit;
    private MaterialButton btnDelete;

    private int itemId = -1;
    private VaultItemEntity currentItem;

    private String decryptedPassword = "";
    private String decryptedGovId = "";
    private String decryptedNotes = "";

    private boolean isPasswordRevealed = false;
    private boolean isGovIdRevealed = false;
    private boolean isNotesRevealed = false;

    private final Handler autoClearHandler = new Handler(Looper.getMainLooper());
    private Runnable clearClipboardRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vault_item_detail);

        vaultViewModel = new ViewModelProvider(this).get(VaultViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        chipCategory = findViewById(R.id.chip_detail_category);
        tvTitle = findViewById(R.id.tv_detail_title);

        rowUsername = findViewById(R.id.ll_row_username);
        tvUsername = findViewById(R.id.tv_detail_username);
        btnCopyUsername = findViewById(R.id.btn_copy_username);

        rowEmail = findViewById(R.id.ll_row_email);
        tvEmail = findViewById(R.id.tv_detail_email);
        btnCopyEmail = findViewById(R.id.btn_copy_email);

        rowPassword = findViewById(R.id.ll_row_password);
        tvPassword = findViewById(R.id.tv_detail_password);
        btnTogglePassword = findViewById(R.id.btn_toggle_password);
        btnCopyPassword = findViewById(R.id.btn_copy_password_detail);

        rowWebsite = findViewById(R.id.ll_row_website);
        tvWebsite = findViewById(R.id.tv_detail_website);
        btnCopyWebsite = findViewById(R.id.btn_copy_website);

        rowGovId = findViewById(R.id.ll_row_govid);
        tvGovIdLabel = findViewById(R.id.tv_detail_govid_label);
        tvGovIdNumber = findViewById(R.id.tv_detail_govid_number);
        btnToggleGovId = findViewById(R.id.btn_toggle_govid);
        btnCopyGovId = findViewById(R.id.btn_copy_govid);

        rowCard = findViewById(R.id.ll_row_card);
        tvCardDigits = findViewById(R.id.tv_detail_card_digits);

        rowNotes = findViewById(R.id.ll_row_notes);
        tvNotes = findViewById(R.id.tv_detail_notes);
        btnToggleNotes = findViewById(R.id.btn_toggle_notes);
        btnCopyNotes = findViewById(R.id.btn_copy_notes);

        btnEdit = findViewById(R.id.btn_detail_edit);
        btnDelete = findViewById(R.id.btn_detail_delete);

        if (getIntent().hasExtra(Constants.EXTRA_ITEM_ID)) {
            itemId = getIntent().getIntExtra(Constants.EXTRA_ITEM_ID, -1);
        }

        if (itemId != -1) {
            loadItemDetails(itemId);
        } else {
            finish();
        }

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(VaultItemDetailActivity.this, AddEditVaultItemActivity.class);
            intent.putExtra(Constants.EXTRA_ITEM_ID, itemId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> confirmDeleteItem());
    }

    private void loadItemDetails(int id) {
        vaultViewModel.getVaultItemById(id).observe(this, item -> {
            if (item == null) return;
            currentItem = item;

            chipCategory.setText(item.getCategory());
            tvTitle.setText(item.getTitle());

            // Decrypt fields
            decryptedPassword = vaultViewModel.decryptField(item.getEncryptedPassword());
            decryptedGovId = vaultViewModel.decryptField(item.getEncryptedGovIdNumber());
            decryptedNotes = vaultViewModel.decryptField(item.getEncryptedNotes());

            // Visibility based on populated data
            setupRow(rowUsername, tvUsername, btnCopyUsername, item.getUsername());
            setupRow(rowEmail, tvEmail, btnCopyEmail, item.getEmail());
            setupRow(rowWebsite, tvWebsite, btnCopyWebsite, item.getWebsiteUrl());

            if (!item.getCardOrAccountNumber().isEmpty()) {
                rowCard.setVisibility(View.VISIBLE);
                tvCardDigits.setText("•••• " + item.getCardOrAccountNumber());
            } else {
                rowCard.setVisibility(View.GONE);
            }

            // Sensitive Field: Password
            if (!decryptedPassword.isEmpty()) {
                rowPassword.setVisibility(View.VISIBLE);
                tvPassword.setText("••••••••••••");
                btnTogglePassword.setOnClickListener(v -> requireAuthToReveal(() -> {
                    isPasswordRevealed = !isPasswordRevealed;
                    tvPassword.setText(isPasswordRevealed ? decryptedPassword : "••••••••••••");
                }));
                btnCopyPassword.setOnClickListener(v -> copyToClipboardWithAutoClear("Password", decryptedPassword));
            } else {
                rowPassword.setVisibility(View.GONE);
            }

            // Sensitive Field: Gov ID
            if (!decryptedGovId.isEmpty()) {
                rowGovId.setVisibility(View.VISIBLE);
                String label = item.getGovIdType().isEmpty() ? "Gov ID Number" : item.getGovIdType() + " Number";
                tvGovIdLabel.setText(label + " (Tap to reveal)");
                tvGovIdNumber.setText("•••• •••• ••••");
                btnToggleGovId.setOnClickListener(v -> requireAuthToReveal(() -> {
                    isGovIdRevealed = !isGovIdRevealed;
                    tvGovIdNumber.setText(isGovIdRevealed ? decryptedGovId : "•••• •••• ••••");
                }));
                btnCopyGovId.setOnClickListener(v -> copyToClipboardWithAutoClear("Government ID", decryptedGovId));
            } else {
                rowGovId.setVisibility(View.GONE);
            }

            // Sensitive Field: Notes
            if (!decryptedNotes.isEmpty()) {
                rowNotes.setVisibility(View.VISIBLE);
                tvNotes.setText("••••••••••••");
                btnToggleNotes.setOnClickListener(v -> requireAuthToReveal(() -> {
                    isNotesRevealed = !isNotesRevealed;
                    tvNotes.setText(isNotesRevealed ? decryptedNotes : "••••••••••••");
                }));
                btnCopyNotes.setOnClickListener(v -> copyToClipboardWithAutoClear("Secure Notes", decryptedNotes));
            } else {
                rowNotes.setVisibility(View.GONE);
            }
        });
    }

    private void setupRow(View rowView, TextView textView, MaterialButton copyBtn, String text) {
        if (text != null && !text.trim().isEmpty()) {
            rowView.setVisibility(View.VISIBLE);
            textView.setText(text);
            copyBtn.setOnClickListener(v -> copyToClipboard(text, "Text copied"));
        } else {
            rowView.setVisibility(View.GONE);
        }
    }

    private void requireAuthToReveal(final Runnable onSuccess) {
        boolean canBiometric = sessionManager.isBiometricEnabled() && BiometricHelper.isBiometricAvailable(this);
        if (canBiometric) {
            BiometricHelper.showBiometricPrompt(
                    this,
                    "Re-authentication Required",
                    "Authenticate to reveal sensitive vault content",
                    "Use Master Password",
                    new BiometricHelper.BiometricCallback() {
                        @Override
                        public void onSuccess() {
                            onSuccess.run();
                        }

                        @Override
                        public void onError(String errorString) {
                            showPasswordAuthDialog(onSuccess);
                        }

                        @Override
                        public void onFailed() {
                            Toast.makeText(VaultItemDetailActivity.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        } else {
            showPasswordAuthDialog(onSuccess);
        }
    }

    private void showPasswordAuthDialog(final Runnable onSuccess) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null);
        dialogView.findViewById(R.id.et_dialog_new_pass).setVisibility(View.GONE);
        dialogView.findViewById(R.id.et_dialog_confirm_new_pass).setVisibility(View.GONE);

        TextInputEditText etCurrentPass = dialogView.findViewById(R.id.et_dialog_current_pass);

        new AlertDialog.Builder(this)
                .setTitle("Enter Master Password")
                .setView(dialogView)
                .setPositiveButton("Reveal", (dialog, which) -> {
                    String password = etCurrentPass.getText() != null ? etCurrentPass.getText().toString() : "";
                    authViewModel.verifyMasterPassword(password, new UserRepository.RepositoryCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            onSuccess.run();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Toast.makeText(VaultItemDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void copyToClipboard(String content, String message) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText("Vault Data", content);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }

    private void copyToClipboardWithAutoClear(String label, String content) {
        if (content.isEmpty()) return;
        final ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText(label, content);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, label + " copied! Clipboard will auto-clear in 30 seconds.", Toast.LENGTH_LONG).show();

            // Cancel any pending clear task
            if (clearClipboardRunnable != null) {
                autoClearHandler.removeCallbacks(clearClipboardRunnable);
            }

            clearClipboardRunnable = () -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    clipboard.clearPrimaryClip();
                } else {
                    clipboard.setPrimaryClip(ClipData.newPlainText("", ""));
                }
                Toast.makeText(getApplicationContext(), "Clipboard auto-cleared for security.", Toast.LENGTH_SHORT).show();
            };

            autoClearHandler.postDelayed(clearClipboardRunnable, 30000);
        }
    }

    private void confirmDeleteItem() {
        if (currentItem == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Delete Item")
                .setMessage("Are you sure you want to delete '" + currentItem.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    vaultViewModel.deleteVaultItem(currentItem, new VaultRepository.RepositoryCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            Toast.makeText(VaultItemDetailActivity.this, "Item deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Toast.makeText(VaultItemDetailActivity.this, "Failed to delete item", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (clearClipboardRunnable != null) {
            autoClearHandler.removeCallbacks(clearClipboardRunnable);
        }
    }
}
