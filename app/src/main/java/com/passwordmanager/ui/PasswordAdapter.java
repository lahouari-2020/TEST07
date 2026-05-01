package com.passwordmanager.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.passwordmanager.R;
import com.passwordmanager.data.Password;
import com.passwordmanager.util.CryptoUtil;

public class PasswordAdapter extends ListAdapter<Password, PasswordAdapter.PasswordViewHolder> {
    private final String masterPassword;
    private final OnPasswordClickListener listener;

    public interface OnPasswordClickListener {
        void onDeleteClick(Password password);
        void onEditClick(Password password);
    }

    public PasswordAdapter(String masterPassword, OnPasswordClickListener listener) {
        super(DIFF_CALLBACK);
        this.masterPassword = masterPassword;
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Password> DIFF_CALLBACK = new DiffUtil.ItemCallback<Password>() {
        @Override
        public boolean areItemsTheSame(@NonNull Password oldItem, @NonNull Password newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Password oldItem, @NonNull Password newItem) {
            return oldItem.getSiteName().equals(newItem.getSiteName()) &&
                    oldItem.getUsername().equals(newItem.getUsername());
        }
    };

    @NonNull
    @Override
    public PasswordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_password, parent, false);
        return new PasswordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PasswordViewHolder holder, int position) {
        Password password = getItem(position);
        holder.bind(password, masterPassword, listener);
    }

    static class PasswordViewHolder extends RecyclerView.ViewHolder {
        private final TextView siteNameTextView;
        private final TextView usernameTextView;
        private final TextView passwordTextView;
        private final ImageButton copyButton;
        private final ImageButton deleteButton;
        private final ImageButton editButton;

        public PasswordViewHolder(@NonNull View itemView) {
            super(itemView);
            siteNameTextView = itemView.findViewById(R.id.siteNameTextView);
            usernameTextView = itemView.findViewById(R.id.usernameTextView);
            passwordTextView = itemView.findViewById(R.id.passwordTextView);
            copyButton = itemView.findViewById(R.id.copyButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            editButton = itemView.findViewById(R.id.editButton);
        }

        public void bind(Password password, String masterPassword, OnPasswordClickListener listener) {
            siteNameTextView.setText(password.getSiteName());
            usernameTextView.setText(password.getUsername());

            // Décrypter le mot de passe pour l'affichage
            try {
                String decryptedPassword = CryptoUtil.decrypt(password.getEncryptedPassword(), masterPassword);
                passwordTextView.setText("••••••••");
            } catch (Exception e) {
                passwordTextView.setText("Erreur");
            }

            editButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(password);
                }
            });

            copyButton.setOnClickListener(v -> {
                try {
                    String decryptedPassword = CryptoUtil.decrypt(password.getEncryptedPassword(), masterPassword);
                    ClipboardManager clipboard = (ClipboardManager) itemView.getContext()
                            .getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clip = ClipData.newPlainText("password", decryptedPassword);
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(itemView.getContext(), R.string.password_copied, Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(itemView.getContext(), "Erreur de déchiffrement", Toast.LENGTH_SHORT).show();
                }
            });

            deleteButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(password);
                }
            });
        }
    }
}