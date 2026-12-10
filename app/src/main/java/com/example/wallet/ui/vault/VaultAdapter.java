package com.example.wallet.ui.vault;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wallet.R;
import com.example.wallet.data.db.VaultItemEntity;
import com.example.wallet.utils.Constants;
import com.google.android.material.chip.Chip;

public class VaultAdapter extends ListAdapter<VaultItemEntity, VaultAdapter.VaultViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(VaultItemEntity item);
    }

    private final OnItemClickListener listener;

    public VaultAdapter(OnItemClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<VaultItemEntity> DIFF_CALLBACK = new DiffUtil.ItemCallback<VaultItemEntity>() {
        @Override
        public boolean areItemsTheSame(@NonNull VaultItemEntity oldItem, @NonNull VaultItemEntity newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull VaultItemEntity oldItem, @NonNull VaultItemEntity newItem) {
            return oldItem.getUpdatedAt() == newItem.getUpdatedAt() &&
                    oldItem.getTitle().equals(newItem.getTitle()) &&
                    oldItem.getCategory().equals(newItem.getCategory());
        }
    };

    @NonNull
    @Override
    public VaultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vault_card, parent, false);
        return new VaultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VaultViewHolder holder, int position) {
        VaultItemEntity item = getItem(position);
        holder.bind(item, listener);
    }

    public static class VaultViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivIcon;
        private final TextView tvTitle;
        private final TextView tvSubtitle;
        private final Chip chipCategory;

        public VaultViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_item_icon);
            tvTitle = itemView.findViewById(R.id.tv_item_title);
            tvSubtitle = itemView.findViewById(R.id.tv_item_subtitle);
            chipCategory = itemView.findViewById(R.id.chip_item_category);
        }

        public void bind(final VaultItemEntity item, final OnItemClickListener listener) {
            tvTitle.setText(item.getTitle());
            chipCategory.setText(item.getCategory());

            // Build subtitle depending on category
            String subtitle = "";
            if (Constants.CATEGORY_LOGINS.equalsIgnoreCase(item.getCategory())) {
                subtitle = !item.getUsername().isEmpty() ? item.getUsername() : item.getEmail();
            } else if (Constants.CATEGORY_EMAIL.equalsIgnoreCase(item.getCategory())) {
                subtitle = item.getEmail();
            } else if (Constants.CATEGORY_GOV_ID.equalsIgnoreCase(item.getCategory())) {
                subtitle = !item.getGovIdType().isEmpty() ? item.getGovIdType() : "Government ID";
            } else if (Constants.CATEGORY_BANK_CARDS.equalsIgnoreCase(item.getCategory())) {
                subtitle = !item.getCardOrAccountNumber().isEmpty() ? "Ending in " + item.getCardOrAccountNumber() : "Card/Account";
            } else if (Constants.CATEGORY_SECURE_NOTES.equalsIgnoreCase(item.getCategory())) {
                subtitle = "Encrypted Note";
            }

            if (subtitle.isEmpty()) {
                tvSubtitle.setVisibility(View.GONE);
            } else {
                tvSubtitle.setVisibility(View.VISIBLE);
                tvSubtitle.setText(subtitle);
            }

            // Set system icons based on category
            if (Constants.CATEGORY_LOGINS.equalsIgnoreCase(item.getCategory())) {
                ivIcon.setImageResource(android.R.drawable.ic_menu_edit);
            } else if (Constants.CATEGORY_EMAIL.equalsIgnoreCase(item.getCategory())) {
                ivIcon.setImageResource(android.R.drawable.ic_dialog_email);
            } else if (Constants.CATEGORY_GOV_ID.equalsIgnoreCase(item.getCategory())) {
                ivIcon.setImageResource(android.R.drawable.ic_menu_myplaces);
            } else if (Constants.CATEGORY_BANK_CARDS.equalsIgnoreCase(item.getCategory())) {
                ivIcon.setImageResource(android.R.drawable.ic_menu_compass);
            } else {
                ivIcon.setImageResource(android.R.drawable.ic_menu_info_details);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });
        }
    }
}
