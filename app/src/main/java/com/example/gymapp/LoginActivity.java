package com.example.gymapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        GymDBHelper dbh = new GymDBHelper(this);
        EditText etUser = findViewById(R.id.etUser);
        EditText etPass = findViewById(R.id.etPass);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvRegister = findViewById(R.id.tvGoToRegister);

        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent); // objet de communication d'une activité à une autre
        });

        btnLogin.setOnClickListener(v -> {
            String login = etUser.getText().toString().trim();
            String pass = etPass.getText().toString().trim();

            if (login.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbh.getReadableDatabase(); //Elle sert à ouvrir la base de données en mode lectureElle sert à ouvrir la base de données en mode lecture

            Cursor cAdmin = db.rawQuery("SELECT * FROM ADMIN WHERE username=? AND password=?", new String[]{login, pass});
            if (cAdmin.moveToFirst()) {
                Toast.makeText(this, "Connexion Admin réussie", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, MainActivity.class));
                finish();
                cAdmin.close();
                return;
            }
            cAdmin.close();

            // 2. VÉRIFICATION UTILISATEUR (CLIENT)
            // On récupère l'ID (colonne 0) pour le transmettre à l'interface suivante
            Cursor cUser = db.rawQuery("SELECT id, email, password FROM USER WHERE email=? AND password=?", new String[]{login, pass});

            if (cUser.moveToFirst()) {
                int userId = cUser.getInt(0); // RÉCUPÉRATION DE L'ID

                Toast.makeText(this, "Bienvenue !", Toast.LENGTH_SHORT).show();

                // CRUCIAL : On envoie l'ID à UserHomeActivity
                Intent intent = new Intent(this, UserHomeActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);

                finish();
            } else {
                Toast.makeText(this, "Identifiants incorrects", Toast.LENGTH_SHORT).show();
            }
            cUser.close();
        });
    }
}