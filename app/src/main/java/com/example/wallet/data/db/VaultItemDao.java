package com.example.wallet.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface VaultItemDao {

    @Query("SELECT * FROM vault_items WHERE user_id = :userId ORDER BY updated_at DESC")
    LiveData<List<VaultItemEntity>> getVaultItemsForUser(int userId);

    @Query("SELECT * FROM vault_items WHERE user_id = :userId AND category = :category ORDER BY updated_at DESC")
    LiveData<List<VaultItemEntity>> getVaultItemsByCategory(int userId, String category);

    @Query("SELECT * FROM vault_items WHERE user_id = :userId AND (title LIKE '%' || :query || '%' OR username LIKE '%' || :query || '%' OR email LIKE '%' || :query || '%') ORDER BY updated_at DESC")
    LiveData<List<VaultItemEntity>> searchVaultItems(int userId, String query);

    @Query("SELECT * FROM vault_items WHERE user_id = :userId AND category = :category AND (title LIKE '%' || :query || '%' OR username LIKE '%' || :query || '%' OR email LIKE '%' || :query || '%') ORDER BY updated_at DESC")
    LiveData<List<VaultItemEntity>> searchVaultItemsByCategory(int userId, String category, String query);

    @Query("SELECT * FROM vault_items WHERE id = :itemId AND user_id = :userId LIMIT 1")
    LiveData<VaultItemEntity> getVaultItemById(int itemId, int userId);

    @Query("SELECT * FROM vault_items WHERE id = :itemId AND user_id = :userId LIMIT 1")
    VaultItemEntity getVaultItemByIdSync(int itemId, int userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertVaultItem(VaultItemEntity item);

    @Update
    void updateVaultItem(VaultItemEntity item);

    @Delete
    void deleteVaultItem(VaultItemEntity item);

    @Query("DELETE FROM vault_items WHERE id = :itemId AND user_id = :userId")
    void deleteVaultItemById(int itemId, int userId);

    @Query("DELETE FROM vault_items WHERE user_id = :userId")
    void deleteAllItemsForUser(int userId);
}
