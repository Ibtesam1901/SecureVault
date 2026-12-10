package com.example.wallet.ui.vault;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wallet.R;
import com.example.wallet.data.db.VaultItemEntity;
import com.example.wallet.data.repository.VaultRepository;
import com.example.wallet.ui.main.VaultViewModel;
import com.example.wallet.utils.Constants;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

public class HomeFragment extends Fragment {

    private VaultViewModel vaultViewModel;
    private VaultAdapter adapter;
    private View emptyState;
    private RecyclerView rvVaultItems;
    private TextInputEditText etSearch;
    private ChipGroup cgCategories;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        vaultViewModel = new ViewModelProvider(requireActivity()).get(VaultViewModel.class);

        rvVaultItems = view.findViewById(R.id.rv_vault_items);
        emptyState = view.findViewById(R.id.ll_empty_state);
        etSearch = view.findViewById(R.id.et_search_vault);
        cgCategories = view.findViewById(R.id.cg_categories);
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add_item);

        rvVaultItems.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new VaultAdapter(item -> {
            Intent intent = new Intent(getContext(), VaultItemDetailActivity.class);
            intent.putExtra(Constants.EXTRA_ITEM_ID, item.getId());
            startActivity(intent);
        });
        rvVaultItems.setAdapter(adapter);

        setupCategoryChips();
        setupSearchListener();
        setupSwipeToDelete(view);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddEditVaultItemActivity.class);
            String currentCategory = vaultViewModel.getSelectedCategory().getValue();
            if (currentCategory != null && !currentCategory.equalsIgnoreCase(Constants.CATEGORY_ALL)) {
                intent.putExtra(Constants.EXTRA_CATEGORY, currentCategory);
            }
            startActivity(intent);
        });

        observeVaultItems();
    }

    private void observeVaultItems() {
        vaultViewModel.getVaultItems().observe(getViewLifecycleOwner(), items -> {
            if (items == null || items.isEmpty()) {
                emptyState.setVisibility(View.VISIBLE);
                rvVaultItems.setVisibility(View.GONE);
                adapter.submitList(null);
            } else {
                emptyState.setVisibility(View.GONE);
                rvVaultItems.setVisibility(View.VISIBLE);
                adapter.submitList(items);
            }
        });
    }

    private void setupCategoryChips() {
        cgCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            String category = Constants.CATEGORY_ALL;
            if (id == R.id.chip_cat_logins) {
                category = Constants.CATEGORY_LOGINS;
            } else if (id == R.id.chip_cat_email) {
                category = Constants.CATEGORY_EMAIL;
            } else if (id == R.id.chip_cat_govid) {
                category = Constants.CATEGORY_GOV_ID;
            } else if (id == R.id.chip_cat_cards) {
                category = Constants.CATEGORY_BANK_CARDS;
            } else if (id == R.id.chip_cat_notes) {
                category = Constants.CATEGORY_SECURE_NOTES;
            }

            vaultViewModel.setSelectedCategory(category);
            observeVaultItems();
        });
    }

    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                vaultViewModel.setSearchQuery(s.toString());
                observeVaultItems();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupSwipeToDelete(View rootView) {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    final VaultItemEntity itemToDelete = adapter.getCurrentList().get(position);
                    vaultViewModel.deleteVaultItem(itemToDelete, new VaultRepository.RepositoryCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            Snackbar.make(rootView, itemToDelete.getTitle() + " deleted", Snackbar.LENGTH_LONG)
                                    .setAction("UNDO", v -> vaultViewModel.restoreVaultItem(itemToDelete))
                                    .show();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            adapter.notifyItemChanged(position);
                        }
                    });
                }
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(rvVaultItems);
    }
}
