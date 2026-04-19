package com.example.gymapp;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class PaymentActivity extends AppCompatActivity {

    GymDBHelper helper;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Initialisation du helper
        helper = new GymDBHelper(this);

        // Récupération de l'ID utilisateur
        userId = getIntent().getIntExtra("USER_ID", -1);

        // Si l'ID est invalide, on ne peut pas payer
        if (userId == -1) {
            Toast.makeText(this, "Erreur d'utilisateur, veuillez vous reconnecter", Toast.LENGTH_SHORT).show();
            finish();
        }

        RadioGroup rgAbo = findViewById(R.id.rgAbo);
        EditText etCard = findViewById(R.id.etCardNumber);
        Button btnPay = findViewById(R.id.btnPay);

        btnPay.setOnClickListener(v -> {
            String cardNumber = etCard.getText().toString().trim();

            // 1. Validation du numéro de carte
            if (cardNumber.length() < 16) {
                Toast.makeText(this, "Numéro de carte invalide (16 chiffres requis)", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2. Déterminer le type d'abonnement choisi via le RadioGroup
            String typeAbo = "Mensuel"; // Par défaut
            int selectedId = rgAbo.getCheckedRadioButtonId();

            if (selectedId == R.id.rbAnnuel) {
                typeAbo = "Annuel";
            }

            // 3. Mise à jour de la base de données
            try {
                SQLiteDatabase db = helper.getWritableDatabase();
                ContentValues cv = new ContentValues();
                cv.put("abonnement", typeAbo);

                // On met à jour la table USER pour cet ID précis
                int rows = db.update("USER", cv, "id = ?", new String[]{String.valueOf(userId)});

                if (rows > 0) {
                    Toast.makeText(this, "Paiement de " + typeAbo + " réussi !", Toast.LENGTH_LONG).show();
                    finish(); // Retourne à UserHomeActivity
                } else {
                    Toast.makeText(this, "Erreur lors de la mise à jour du compte", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Erreur base de données : " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}