package com.example.gymapp;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {
    EditText etN, etP, etT;
    Spinner spA;
    GymDBHelper helper;
    int id;
    String typeOrigine; // 'USER' ou 'ADHERENT'

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        helper = new GymDBHelper(this);
        etN = findViewById(R.id.etNom); etP = findViewById(R.id.etPrenom); etT = findViewById(R.id.etTel);
        spA = findViewById(R.id.spAbo);
        Button btnS = findViewById(R.id.btnSave);
        Button btnD = findViewById(R.id.btnDelete);

        String[] abos = {"Mensuel", "Annuel"};
        spA.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, abos));

        id = getIntent().getIntExtra("ID", -1);
        typeOrigine = getIntent().getStringExtra("TYPE");

        if (id != -1) {
            btnD.setVisibility(View.VISIBLE);
            String table = typeOrigine.equals("USER") ? "USER" : "ADHERENT";
            SQLiteDatabase db = helper.getReadableDatabase();
            Cursor c = db.rawQuery("SELECT * FROM " + table + " WHERE id=?", new String[]{String.valueOf(id)});
            if (c.moveToFirst()) {
                etN.setText(c.getString(1));
                // Si c'est un USER, le prénom n'existe pas dans ta table USER (seulement 'nom' complet)
                if(!typeOrigine.equals("USER")) etP.setText(c.getString(2));

                String abo = typeOrigine.equals("USER") ? c.getString(5) : c.getString(4);
                spA.setSelection(abo.equals("Annuel") ? 1 : 0);
            }
            c.close();
        }

        // SUPPRIMER
        btnD.setOnClickListener(v -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            String table = typeOrigine.equals("USER") ? "USER" : "ADHERENT";
            db.delete(table, "id=?", new String[]{String.valueOf(id)});
            if(typeOrigine.equals("USER")) db.delete("RESERVATION", "user_id=?", new String[]{String.valueOf(id)});
            Toast.makeText(this, "Supprimé !", Toast.LENGTH_SHORT).show();
            finish();
        });

        // ENREGISTRER / MODIFIER
        btnS.setOnClickListener(v -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("nom", etN.getText().toString());
            String selection = spA.getSelectedItem().toString();

            if (id == -1) { // Nouvel ajout manuel
                cv.put("prenom", etP.getText().toString());
                cv.put("telephone", etT.getText().toString());
                cv.put("abonnement", selection);
                db.insert("ADHERENT", null, cv);
            } else { // Modification
                String table = typeOrigine.equals("USER") ? "USER" : "ADHERENT";
                String colAbo = typeOrigine.equals("USER") ? "abonnement" : "abonnement";
                cv.put(colAbo, selection);
                db.update(table, cv, "id=?", new String[]{String.valueOf(id)});
            }
            finish();
        });
    }
}