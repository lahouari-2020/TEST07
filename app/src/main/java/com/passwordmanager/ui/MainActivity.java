package com.passwordmanager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.passwordmanager.R;
import com.passwordmanager.data.Password;
import com.passwordmanager.util.CryptoUtil;
import com.passwordmanager.util.SessionManager;

public class MainActivity extends AppCompatActivity implements PasswordAdapter.OnPasswordClickListener {
    private PasswordViewModel viewModel;
    private PasswordAdapter adapter;
    private RecyclerView recyclerView;
    private EditText searchEditText;
    private TextView emptyTextView;
    private SessionManager sessionManager;
    private String masterPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        sessionManager = SessionManager.getInstance(this);
        
        // Vérifier si l'application est configurée
        if (!sessionManager.isSetupComplete()) {
            startActivity(new Intent(this, SetupActivity.class));
            finish();
            return;
        }
        
        // Aller à l'écran de verrouillage
        Intent intent = new Intent(this, LockActivity.class);
        startActivityForResult(intent, 1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if (resultCode == RESULT_OK && data != null) {
                masterPassword = data.getStringExtra("master_password");
                if (masterPassword != null) {
                    setContentView(R.layout.activity_main);
                    initViews();
                    setupViewModel();
                } else {
                    finish();
                }
            } else {
                finish();
            }
        }
    }

    private void initViews() {
        recyclerView = findViewById(R.id.passwordsRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        emptyTextView = findViewById(R.id.emptyTextView);
        FloatingActionButton addFab = findViewById(R.id.addPasswordFab);
        Button changeMasterPasswordButton = findViewById(R.id.changeMasterPasswordButton);

        adapter = new PasswordAdapter(masterPassword, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        addFab.setOnClickListener(v -> showAddPasswordDialog(null));
        changeMasterPasswordButton.setOnClickListener(v -> showChangeMasterPasswordDialog());

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(PasswordViewModel.class);
        
        viewModel.getSearchResults().observe(this, passwords -> {
            if (passwords != null && !passwords.isEmpty()) {
                adapter.submitList(passwords);
                recyclerView.setVisibility(View.VISIBLE);
                emptyTextView.setVisibility(View.GONE);
            } else {
                recyclerView.setVisibility(View.GONE);
                emptyTextView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showAddPasswordDialog(Password existingPassword) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_password, null);
        builder.setView(dialogView);

        TextInputEditText siteNameEdit = dialogView.findViewById(R.id.siteNameEditText);
        TextInputEditText usernameEdit = dialogView.findViewById(R.id.usernameEditText);
        TextInputEditText passwordEdit = dialogView.findViewById(R.id.passwordEditText);
        TextInputEditText notesEdit = dialogView.findViewById(R.id.notesEditText);

        if (existingPassword != null) {
            siteNameEdit.setText(existingPassword.getSiteName());
            usernameEdit.setText(existingPassword.getUsername());
            try {
                passwordEdit.setText(CryptoUtil.decrypt(existingPassword.getEncryptedPassword(), masterPassword));
            } catch (Exception e) {
                passwordEdit.setText("");
            }
            notesEdit.setText(existingPassword.getNotes());
        }

        AlertDialog dialog = builder.create();

        dialogView.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.saveButton).setOnClickListener(v -> {
            String siteName = siteNameEdit.getText().toString().trim();
            String username = usernameEdit.getText().toString().trim();
            String password = passwordEdit.getText().toString();
            String notes = notesEdit.getText().toString().trim();

            if (siteName.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                String encryptedPassword = CryptoUtil.encrypt(password, masterPassword);
                Password newPassword = new Password(siteName, username, encryptedPassword, notes);
                
                if (existingPassword != null) {
                    newPassword.setId(existingPassword.getId());
                    newPassword.setCreatedAt(existingPassword.getCreatedAt());
                    viewModel.update(newPassword);
                } else {
                    viewModel.insert(newPassword);
                }
                dialog.dismiss();
            } catch (Exception e) {
                Toast.makeText(this, "Erreur de chiffrement", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void showChangeMasterPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_master_password, null);
        builder.setView(dialogView);
        builder.setTitle(R.string.change_master_password);

        TextInputEditText currentPasswordEdit = dialogView.findViewById(R.id.currentMasterPasswordEditText);
        TextInputEditText newPasswordEdit = dialogView.findViewById(R.id.newMasterPasswordEditText);
        TextInputEditText confirmPasswordEdit = dialogView.findViewById(R.id.confirmNewMasterPasswordEditText);

        builder.setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss());
        builder.setPositiveButton(R.string.save, null);

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String currentPassword = currentPasswordEdit.getText().toString();
            String newPassword = newPasswordEdit.getText().toString();
            String confirmPassword = confirmPasswordEdit.getText().toString();

            if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, R.string.enter_all_fields, Toast.LENGTH_SHORT).show();
                return;
            }

            if (!sessionManager.verifyMasterPassword(currentPassword)) {
                Toast.makeText(this, R.string.wrong_current_password, Toast.LENGTH_SHORT).show();
                return;
            }

            if (newPassword.length() < 4) {
                Toast.makeText(this, R.string.master_password_too_short, Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(this, R.string.passwords_do_not_match, Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.changeMasterPassword(currentPassword, newPassword, success -> runOnUiThread(() -> {
                if (success) {
                    sessionManager.setMasterPassword(newPassword);
                    masterPassword = newPassword;
                    Toast.makeText(this, R.string.master_password_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, R.string.master_password_update_failed, Toast.LENGTH_SHORT).show();
                }
            }));
        }));
        dialog.show();
    }

    @Override
    public void onDeleteClick(Password password) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_password)
                .setMessage(R.string.delete_confirmation)
                .setPositiveButton(R.string.yes, (dialog, which) -> viewModel.delete(password))
                .setNegativeButton(R.string.no, null)
                .show();
    }

    @Override
    public void onEditClick(Password password) {
        showAddPasswordDialog(password);
    }
}