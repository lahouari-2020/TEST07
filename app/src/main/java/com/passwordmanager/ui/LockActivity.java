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

public class LockActivity extends AppCompatActivity {
    private TextInputEditText masterPasswordEditText;
    private TextView errorTextView;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lock);
        
        sessionManager = SessionManager.getInstance(this);
        
        masterPasswordEditText = findViewById(R.id.masterPasswordEditText);
        errorTextView = findViewById(R.id.errorTextView);
        Button unlockButton = findViewById(R.id.unlockButton);
        
        unlockButton.setOnClickListener(v -> {
            String password = masterPasswordEditText.getText().toString();
            if (sessionManager.verifyMasterPassword(password)) {
                Intent resultIntent = new Intent();
                resultIntent.putExtra("master_password", password);
                setResult(RESULT_OK, resultIntent);
                finish();
            } else {
                errorTextView.setText(R.string.incorrect_password);
                errorTextView.setVisibility(View.VISIBLE);
            }
        });
    }
}