package com.example.wallet.ui.vault;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.example.wallet.R;
import com.example.wallet.data.db.VaultItemEntity;
import com.example.wallet.ui.base.BaseActivity;
import com.example.wallet.ui.main.VaultViewModel;
import com.example.wallet.utils.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AddEditVaultItemActivity extends BaseActivity {

    private VaultViewModel vaultViewModel;
    private AutoCompleteTextView actvCategory;
    private AutoCompleteTextView actvGovIdType;
    private TextInputEditText etTitle;
    private TextInputEditText etUsername;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private TextInputEditText etWebsite;
    private TextInputEditText etGovIdNumber;
    private TextInputEditText etExpiryDate;
    private TextInputEditText etCardDigits;
    private TextInputEditText etNotes;

    private LinearLayout llLogins;
    private LinearLayout llGovId;
    private LinearLayout llCards;
    private TextView tvHeader;

    private int existingItemId = -1;
    private VaultItemEntity currentItem;

    private final String[] categories = {
            Constants.CATEGORY_LOGINS,
            Constants.CATEGORY_EMAIL,
            Constants.CATEGORY_GOV_ID,
            Constants.CATEGORY_BANK_CARDS,
            Constants.CATEGORY_SECURE_NOTES
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_vault_item);

        vaultViewModel = new ViewModelProvider(this).get(VaultViewModel.class);

        tvHeader = findViewById(R.id.tv_add_edit_header);
        actvCategory = findViewById(R.id.actv_category);
        actvGovIdType = findViewById(R.id.actv_govid_type);

        etTitle = findViewById(R.id.et_vault_title);
        etUsername = findViewById(R.id.et_vault_username);
        etEmail = findViewById(R.id.et_vault_email);
        etPassword = findViewById(R.id.et_vault_password);
        etWebsite = findViewById(R.id.et_vault_website);
        etGovIdNumber = findViewById(R.id.et_vault_govid_number);
        etExpiryDate = findViewById(R.id.et_vault_expiry);
        etCardDigits = findViewById(R.id.et_vault_card_digits);
        etNotes = findViewById(R.id.et_vault_notes);

        llLogins = findViewById(R.id.ll_fields_logins);
        llGovId = findViewById(R.id.ll_fields_govid);
        llCards = findViewById(R.id.ll_fields_cards);
        MaterialButton btnSave = findViewById(R.id.btn_save_item);

        setupDropdowns();

        if (getIntent().hasExtra(Constants.EXTRA_ITEM_ID)) {
            existingItemId = getIntent().getIntExtra(Constants.EXTRA_ITEM_ID, -1);
        }

        if (existingItemId != -1) {
            tvHeader.setText("Edit Vault Item");
            loadExistingItem(existingItemId);
        } else {
            tvHeader.setText("Add Vault Item");
            String preselectedCategory = getIntent().getStringExtra(Constants.EXTRA_CATEGORY);
            if (preselectedCategory != null && !preselectedCategory.isEmpty()) {
                actvCategory.setText(preselectedCategory, false);
                updateFieldsForCategory(preselectedCategory);
            } else {
                actvCategory.setText(Constants.CATEGORY_LOGINS, false);
                updateFieldsForCategory(Constants.CATEGORY_LOGINS);
            }
        }

        btnSave.setOnClickListener(v -> saveItem());

        vaultViewModel.getOperationStatus().observe(this, status -> {
            if (status != null && (status.equals("ITEM_SAVED") || status.equals("ITEM_UPDATED"))) {
                Toast.makeText(this, "Vault item saved successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else if (status != null && status.startsWith("ERROR:")) {
                Toast.makeText(this, status, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupDropdowns() {
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        actvCategory.setAdapter(categoryAdapter);
        actvCategory.setOnItemClickListener((parent, view, position, id) -> updateFieldsForCategory(categories[position]));

        ArrayAdapter<String> govIdAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, Constants.GOV_ID_TYPES);
        actvGovIdType.setAdapter(govIdAdapter);
    }

    private void updateFieldsForCategory(String category) {
        llLogins.setVisibility(View.GONE);
        llGovId.setVisibility(View.GONE);
        llCards.setVisibility(View.GONE);

        if (Constants.CATEGORY_LOGINS.equalsIgnoreCase(category)) {
            llLogins.setVisibility(View.VISIBLE);
        } else if (Constants.CATEGORY_EMAIL.equalsIgnoreCase(category)) {
            llLogins.setVisibility(View.VISIBLE);
            findViewById(R.id.til_username).setVisibility(View.GONE);
            findViewById(R.id.til_website).setVisibility(View.GONE);
        } else if (Constants.CATEGORY_GOV_ID.equalsIgnoreCase(category)) {
            llGovId.setVisibility(View.VISIBLE);
        } else if (Constants.CATEGORY_BANK_CARDS.equalsIgnoreCase(category)) {
            llCards.setVisibility(View.VISIBLE);
        }
    }

    private void loadExistingItem(int itemId) {
        vaultViewModel.getVaultItemById(itemId).observe(this, item -> {
            if (item != null) {
                currentItem = item;
                actvCategory.setText(item.getCategory(), false);
                updateFieldsForCategory(item.getCategory());

                etTitle.setText(item.getTitle());
                etUsername.setText(item.getUsername());
                etEmail.setText(item.getEmail());
                etWebsite.setText(item.getWebsiteUrl());

                actvGovIdType.setText(item.getGovIdType(), false);
                etExpiryDate.setText(item.getExpiryDate());
                etCardDigits.setText(item.getCardOrAccountNumber());

                // Decrypt sensitive fields for editing
                etPassword.setText(vaultViewModel.decryptField(item.getEncryptedPassword()));
                etGovIdNumber.setText(vaultViewModel.decryptField(item.getEncryptedGovIdNumber()));
                etNotes.setText(vaultViewModel.decryptField(item.getEncryptedNotes()));
            }
        });
    }

    private void saveItem() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String category = actvCategory.getText() != null ? actvCategory.getText().toString() : Constants.CATEGORY_LOGINS;

        if (title.isEmpty()) {
            Toast.makeText(this, "Title is required.", Toast.LENGTH_SHORT).show();
            return;
        }

        VaultItemEntity item = (currentItem != null) ? currentItem : new VaultItemEntity();
        item.setCategory(category);
        item.setTitle(title);
        item.setUsername(etUsername.getText() != null ? etUsername.getText().toString().trim() : "");
        item.setEmail(etEmail.getText() != null ? etEmail.getText().toString().trim() : "");
        item.setWebsiteUrl(etWebsite.getText() != null ? etWebsite.getText().toString().trim() : "");
        item.setGovIdType(actvGovIdType.getText() != null ? actvGovIdType.getText().toString() : "");
        item.setExpiryDate(etExpiryDate.getText() != null ? etExpiryDate.getText().toString().trim() : "");
        item.setCardOrAccountNumber(etCardDigits.getText() != null ? etCardDigits.getText().toString().trim() : "");

        String rawPassword = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String rawGovId = etGovIdNumber.getText() != null ? etGovIdNumber.getText().toString() : "";
        String rawNotes = etNotes.getText() != null ? etNotes.getText().toString() : "";

        if (existingItemId != -1) {
            vaultViewModel.updateVaultItem(item, rawPassword, rawNotes, rawGovId);
        } else {
            vaultViewModel.insertVaultItem(item, rawPassword, rawNotes, rawGovId);
        }
    }
}
