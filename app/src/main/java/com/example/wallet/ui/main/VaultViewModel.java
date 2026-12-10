package com.example.wallet.ui.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.wallet.data.db.VaultItemEntity;
import com.example.wallet.data.repository.VaultRepository;
import com.example.wallet.security.SessionManager;

import java.util.List;

public class VaultViewModel extends AndroidViewModel {

    private final VaultRepository vaultRepository;
    private final SessionManager sessionManager;

    private final MutableLiveData<String> selectedCategory = new MutableLiveData<>("All");
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    private final MutableLiveData<String> operationStatus = new MutableLiveData<>();

    public VaultViewModel(@NonNull Application application) {
        super(application);
        vaultRepository = VaultRepository.getInstance(application);
        sessionManager = SessionManager.getInstance(application);
    }

    public LiveData<String> getSelectedCategory() {
        return selectedCategory;
    }

    public void setSelectedCategory(String category) {
        selectedCategory.setValue(category);
    }

    public LiveData<String> getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<String> getOperationStatus() {
        return operationStatus;
    }

    public LiveData<List<VaultItemEntity>> getVaultItems() {
        int userId = sessionManager.getUserId();
        String cat = selectedCategory.getValue();
        String query = searchQuery.getValue();
        return vaultRepository.getVaultItemsForUser(userId, cat, query);
    }

    public LiveData<VaultItemEntity> getVaultItemById(int itemId) {
        int userId = sessionManager.getUserId();
        return vaultRepository.getVaultItemById(itemId, userId);
    }

    public void insertVaultItem(VaultItemEntity item, String rawPassword, String rawNotes, String rawGovId) {
        item.setUserId(sessionManager.getUserId());
        vaultRepository.insertVaultItem(item, rawPassword, rawNotes, rawGovId, new VaultRepository.RepositoryCallback<Long>() {
            @Override
            public void onSuccess(Long id) {
                operationStatus.setValue("ITEM_SAVED");
            }

            @Override
            public void onError(String errorMessage) {
                operationStatus.setValue("ERROR: " + errorMessage);
            }
        });
    }

    public void updateVaultItem(VaultItemEntity item, String rawPassword, String rawNotes, String rawGovId) {
        item.setUserId(sessionManager.getUserId());
        vaultRepository.updateVaultItem(item, rawPassword, rawNotes, rawGovId, new VaultRepository.RepositoryCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                operationStatus.setValue("ITEM_UPDATED");
            }

            @Override
            public void onError(String errorMessage) {
                operationStatus.setValue("ERROR: " + errorMessage);
            }
        });
    }

    public void deleteVaultItem(VaultItemEntity item, final VaultRepository.RepositoryCallback<Boolean> callback) {
        vaultRepository.deleteVaultItem(item, callback);
    }

    public void restoreVaultItem(VaultItemEntity item) {
        vaultRepository.restoreVaultItem(item, new VaultRepository.RepositoryCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                operationStatus.setValue("ITEM_RESTORED");
            }

            @Override
            public void onError(String errorMessage) {
                operationStatus.setValue("ERROR: " + errorMessage);
            }
        });
    }

    public String decryptField(String encryptedText) {
        return vaultRepository.decryptField(encryptedText);
    }
}
