package com.example.wallet.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.example.wallet.data.db.AppDatabase;
import com.example.wallet.data.db.VaultItemDao;
import com.example.wallet.data.db.VaultItemEntity;
import com.example.wallet.security.CryptoManager;
import com.example.wallet.utils.AppExecutors;
import com.example.wallet.utils.Constants;

import java.util.List;

public class VaultRepository {

    private static VaultRepository instance;
    private final VaultItemDao vaultItemDao;
    private final AppExecutors executors;
    private final CryptoManager cryptoManager;

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    private VaultRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.vaultItemDao = db.vaultItemDao();
        this.executors = AppExecutors.getInstance();
        this.cryptoManager = CryptoManager.getInstance();
    }

    public static synchronized VaultRepository getInstance(Context context) {
        if (instance == null) {
            instance = new VaultRepository(context);
        }
        return instance;
    }

    public LiveData<List<VaultItemEntity>> getVaultItemsForUser(int userId, String category, String searchQuery) {
        boolean hasCategory = category != null && !category.isEmpty() && !category.equalsIgnoreCase(Constants.CATEGORY_ALL);
        boolean hasQuery = searchQuery != null && !searchQuery.trim().isEmpty();

        if (hasCategory && hasQuery) {
            return vaultItemDao.searchVaultItemsByCategory(userId, category, searchQuery.trim());
        } else if (hasCategory) {
            return vaultItemDao.getVaultItemsByCategory(userId, category);
        } else if (hasQuery) {
            return vaultItemDao.searchVaultItems(userId, searchQuery.trim());
        } else {
            return vaultItemDao.getVaultItemsForUser(userId);
        }
    }

    public LiveData<VaultItemEntity> getVaultItemById(int itemId, int userId) {
        return vaultItemDao.getVaultItemById(itemId, userId);
    }

    public void insertVaultItem(final VaultItemEntity item, final String rawPassword, final String rawNotes, final String rawGovId, final RepositoryCallback<Long> callback) {
        executors.diskIO().execute(() -> {
            try {
                if (rawPassword != null && !rawPassword.isEmpty()) {
                    item.setEncryptedPassword(cryptoManager.encrypt(rawPassword));
                }
                if (rawNotes != null && !rawNotes.isEmpty()) {
                    item.setEncryptedNotes(cryptoManager.encrypt(rawNotes));
                }
                if (rawGovId != null && !rawGovId.isEmpty()) {
                    item.setEncryptedGovIdNumber(cryptoManager.encrypt(rawGovId));
                }

                item.setCreatedAt(System.currentTimeMillis());
                item.setUpdatedAt(System.currentTimeMillis());

                long id = vaultItemDao.insertVaultItem(item);
                executors.mainThread().execute(() -> callback.onSuccess(id));
            } catch (Exception e) {
                e.printStackTrace();
                executors.mainThread().execute(() -> callback.onError("Failed to save vault item."));
            }
        });
    }

    public void updateVaultItem(final VaultItemEntity item, final String rawPassword, final String rawNotes, final String rawGovId, final RepositoryCallback<Boolean> callback) {
        executors.diskIO().execute(() -> {
            try {
                if (rawPassword != null) {
                    item.setEncryptedPassword(rawPassword.isEmpty() ? "" : cryptoManager.encrypt(rawPassword));
                }
                if (rawNotes != null) {
                    item.setEncryptedNotes(rawNotes.isEmpty() ? "" : cryptoManager.encrypt(rawNotes));
                }
                if (rawGovId != null) {
                    item.setEncryptedGovIdNumber(rawGovId.isEmpty() ? "" : cryptoManager.encrypt(rawGovId));
                }

                item.setUpdatedAt(System.currentTimeMillis());

                vaultItemDao.updateVaultItem(item);
                executors.mainThread().execute(() -> callback.onSuccess(true));
            } catch (Exception e) {
                e.printStackTrace();
                executors.mainThread().execute(() -> callback.onError("Failed to update vault item."));
            }
        });
    }

    public void deleteVaultItem(final VaultItemEntity item, final RepositoryCallback<Boolean> callback) {
        executors.diskIO().execute(() -> {
            vaultItemDao.deleteVaultItem(item);
            executors.mainThread().execute(() -> callback.onSuccess(true));
        });
    }

    public void restoreVaultItem(final VaultItemEntity item, final RepositoryCallback<Boolean> callback) {
        executors.diskIO().execute(() -> {
            vaultItemDao.insertVaultItem(item);
            executors.mainThread().execute(() -> callback.onSuccess(true));
        });
    }

    public String decryptField(String encryptedText) {
        if (encryptedText == null || encryptedText.isEmpty()) {
            return "";
        }
        return cryptoManager.decrypt(encryptedText);
    }
}
