package com.example.gymapp;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etNom, etEmail, etPass;
    Button btnRegister;

    boolean isEmailValid = false;
    boolean isPasswordStrong = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        GymDBHelper helper = new GymDBHelper(this);

        etNom = findViewById(R.id.etRegNom);
        etEmail = findViewById(R.id.etRegEmail);
        etPass = findViewById(R.id.etRegPass);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setEnabled(false);


        etEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                String email = s.toString();

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etEmail.setError("Email invalide");
                    isEmailValid = false;
                } else {
                    etEmail.setError(null);
                    isEmailValid = true;
                }

                updateButton();
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        // PASSWORD VALIDATION
        etPass.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                String password = s.toString();

                if (password.length() < 6) {
                    etPass.setError("Minimum 6 caractères");
                    isPasswordStrong = false;

                } else if (!password.matches(".*[A-Z].*")) {
                    etPass.setError("Ajouter une majuscule");
                    isPasswordStrong = false;

                } else if (!password.matches(".*[0-9].*")) {
                    etPass.setError("Ajouter un chiffre");
                    isPasswordStrong = false;

                } else if (!password.matches(".*[@#$%^&+=!].*")) {
                    etPass.setError("Ajouter un caractère spécial");
                    isPasswordStrong = false;

                } else {
                    etPass.setError(null);
                    isPasswordStrong = true;
                }

                updateButton();
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        // REGISTER BUTTON
        btnRegister.setOnClickListener(v -> {

            if (isEmailValid && isPasswordStrong) {

                SQLiteDatabase db = helper.getWritableDatabase();
                ContentValues cv = new ContentValues();

                cv.put("nom", etNom.getText().toString());
                cv.put("email", etEmail.getText().toString());
                cv.put("password", etPass.getText().toString());

                db.insert("USER", null, cv);

                Toast.makeText(this, "Compte créé !", Toast.LENGTH_SHORT).show();
                finish();

            } else {
                Toast.makeText(this, "Corrige les erreurs !", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateButton() {
        btnRegister.setEnabled(isEmailValid && isPasswordStrong);
    }
}