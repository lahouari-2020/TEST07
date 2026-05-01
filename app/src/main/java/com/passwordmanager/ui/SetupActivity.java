package com.passwordmanager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.passwordmanager.R;
import com.passwordmanager.util.SessionManager;

public class SetupActivity extends AppCompatActivity {
    private TextInputEditText masterPasswordEditText;
    private TextInputEditText confirmPasswordEditText;
    private TextView errorTextView;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);
        
        sessionManager = SessionManager.getInstance(this);
        
        masterPasswordEditText = findViewById(R.id.masterPasswordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        errorTextView = findViewById(R.id.errorTextView);
        Button createButton = findViewById(R.id.createButton);
        
        createButton.setOnClickListener(v -> {
            String password = masterPasswordEditText.getText().toString();
            String confirmPassword = confirmPasswordEditText.getText().toString();
            
            if (password.isEmpty()) {
                errorTextView.setText("Veuillez entrer un mot de passe");
                errorTextView.setVisibility(View.VISIBLE);
                return;
            }
            
            if (password.length() < 4) {
                errorTextView.setText("Le mot de passe doit contenir au moins 4 caractères");
                errorTextView.setVisibility(View.VISIBLE);
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                errorTextView.setText(R.string.passwords_do_not_match);
                errorTextView.setVisibility(View.VISIBLE);
                return;
            }
            
            sessionManager.setMasterPassword(password);
            
            Intent intent = new Intent(this, LockActivity.class);
            startActivityForResult(intent, 1);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if (resultCode == RESULT_OK) {
                setResult(RESULT_OK);
                finish();
            }
        }
    }
}