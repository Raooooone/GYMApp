package com.example.gymapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class UserHomeActivity extends AppCompatActivity {
    GymDBHelper helper;
    ArrayList<Integer> salleIds = new ArrayList<>();
    int currentUserId; // Récupéré depuis l'Intent du Login

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_home);

        helper = new GymDBHelper(this);

        // 1. Récupérer l'ID de l'utilisateur connecté
        currentUserId = getIntent().getIntExtra("USER_ID", -1);

        // Si l'ID est invalide (erreur de transmission), on renvoie au login
        if (currentUserId == -1) {
            Toast.makeText(this, "Session expirée", Toast.LENGTH_SHORT).show();
            deconnecter();
        }

        Button btnPay = findViewById(R.id.btnGoToPay);
        Button btnLogout = findViewById(R.id.btnLogout);
        ListView lv = findViewById(R.id.lvSalles);

        // Charger la liste des cours au démarrage
        chargerSalles();

        // --- BOUTON S'ABONNER ---
        btnPay.setOnClickListener(v -> {
            ouvrirPaiement();
        });

        // --- BOUTON DÉCONNECTER ---
        btnLogout.setOnClickListener(v -> {
            deconnecter();
        });

        // --- CLIC SUR UN COURS (RÉSERVATION) ---
        lv.setOnItemClickListener((ad, v, pos, id) -> {
            verifierStatutEtReserver(salleIds.get(pos));
        });
    }

    void chargerSalles() {
        salleIds.clear();
        SQLiteDatabase db = helper.getReadableDatabase();
        // On affiche uniquement les salles où il reste des places
        Cursor c = db.rawQuery("SELECT * FROM SALLE WHERE places_dispo > 0", null);
        ArrayList<String> list = new ArrayList<>();

        while(c.moveToNext()){
            salleIds.add(c.getInt(0)); // ID de la salle
            String info = c.getString(1) + "\nHeure: " + c.getString(2) + " | Dispo: " + c.getInt(4);
            list.add(info);
        }
        ((ListView)findViewById(R.id.lvSalles)).setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list));
        c.close();
    }

    void verifierStatutEtReserver(int salleId) {
        SQLiteDatabase db = helper.getReadableDatabase();

        // On vérifie si l'utilisateur a déjà payé (champ abonnement dans la table USER)
        Cursor c = db.rawQuery("SELECT abonnement FROM USER WHERE id = ?", new String[]{String.valueOf(currentUserId)});

        if (c.moveToFirst()) {
            String statut = c.getString(0);

            // Si l'utilisateur n'a pas payé (null, vide ou "Aucun")
            if (statut == null || statut.isEmpty() || statut.equals("Aucun")) {
                Toast.makeText(this, "Accès refusé : Payez votre abonnement d'abord.", Toast.LENGTH_LONG).show();
                ouvrirPaiement();
            } else {
                // L'utilisateur est abonné, on enregistre sa place
                validerReservation(salleId);
            }
        }
        c.close();
    }

    void ouvrirPaiement() {
        Intent intent = new Intent(this, PaymentActivity.class);
        intent.putExtra("USER_ID", currentUserId);
        startActivity(intent);
    }

    void validerReservation(int salleId) {
        SQLiteDatabase db = helper.getWritableDatabase();

        // 1. Décrémenter les places disponibles dans la salle
        db.execSQL("UPDATE SALLE SET places_dispo = places_dispo - 1 WHERE id = ?", new Object[]{salleId});

        // 2. Créer l'enregistrement de la réservation
        db.execSQL("INSERT INTO RESERVATION (user_id, salle_id) VALUES (?, ?)", new Object[]{currentUserId, salleId});

        Toast.makeText(this, "Place réservée avec succès !", Toast.LENGTH_SHORT).show();
        chargerSalles(); // Rafraîchir la liste pour voir le nouveau nombre de places
    }

    void deconnecter() {
        Intent intent = new Intent(this, LoginActivity.class);
        // Nettoyer la pile d'activités pour empêcher le retour arrière
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Rafraîchir la liste si l'utilisateur revient du paiement
        chargerSalles();
    }
}