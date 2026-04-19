package com.example.gymapp;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.view.View;

import java.util.ArrayList;
import java.util.HashMap;

public class AdminSalleActivity extends AppCompatActivity {

    EditText etNom, etHeure, etPlaces;
    ImageView imgSalle;
    Button btnPickImage;

    ListView lvSalles;
    GymDBHelper helper;

    ArrayList<Integer> ids = new ArrayList<>();
    ArrayList<HashMap<String, String>> list = new ArrayList<>();
    SimpleAdapter adapter;

    String imagePath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_salle);

        helper = new GymDBHelper(this);

        etNom = findViewById(R.id.etNomSalle);
        etHeure = findViewById(R.id.etHeure);
        etPlaces = findViewById(R.id.etPlaces);
        lvSalles = findViewById(R.id.lvAdminSalles);

        Button btnAdd = findViewById(R.id.btnAddSalle);

        imgSalle = findViewById(R.id.imgSalle);
        btnPickImage = findViewById(R.id.btnPickImage);

        // ✅ Adapter
        adapter = new SimpleAdapter(
                this,
                list,
                R.layout.item_simple,
                new String[]{"text", "image"},
                new int[]{R.id.txt, R.id.img}
        );

        lvSalles.setAdapter(adapter);

        // 🔥 Affichage image
        adapter.setViewBinder((view, data, textRepresentation) -> {
            if (view instanceof ImageView) {
                try {
                    String uriString = (String) data;
                    if (uriString != null && !uriString.isEmpty()) {
                        Uri uri = Uri.parse(uriString);
                        ((ImageView) view).setImageURI(uri);
                    } else {
                        ((ImageView) view).setImageResource(android.R.drawable.ic_menu_gallery);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return true;
            }
            return false;
        });

        chargerDonnees();

        // 📸 Choisir image
        btnPickImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(intent, 100);
        });

        // ➕ Ajouter salle
        btnAdd.setOnClickListener(v -> {

            String nom = etNom.getText().toString().trim();
            String heure = etHeure.getText().toString().trim();
            String placesStr = etPlaces.getText().toString().trim();

            if (nom.isEmpty() || heure.isEmpty() || placesStr.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            int places = Integer.parseInt(placesStr);

            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues cv = new ContentValues();

            cv.put("nom_salle", nom);
            cv.put("heure", heure);
            cv.put("places_totales", places);
            cv.put("places_dispo", places);
            cv.put("image", imagePath); // 📸

            long res = db.insert("SALLE", null, cv);

            if (res != -1) {
                Toast.makeText(this, "Salle ajoutée !", Toast.LENGTH_SHORT).show();

                etNom.setText("");
                etHeure.setText("");
                etPlaces.setText("");
                imgSalle.setImageResource(android.R.drawable.ic_menu_gallery);
                imagePath = "";

                chargerDonnees();
            }
        });

        // 🗑 Suppression
        lvSalles.setOnItemLongClickListener((parent, view, position, id) -> {

            int idASupprimer = ids.get(position);

            new AlertDialog.Builder(this)
                    .setTitle("Suppression")
                    .setMessage("Voulez-vous supprimer cette salle ?")
                    .setPositiveButton("Oui", (dialog, which) -> {

                        SQLiteDatabase db = helper.getWritableDatabase();
                        db.delete("SALLE", "id = ?", new String[]{String.valueOf(idASupprimer)});

                        chargerDonnees();
                        Toast.makeText(this, "Salle supprimée", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Non", null)
                    .show();

            return true;
        });
    }

    // 📸 Résultat image
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {

            Uri uri = data.getData();
            imagePath = uri.toString();

            imgSalle.setImageURI(uri);

            // 🔥 garde accès après redémarrage
            getContentResolver().takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        }
    }

    // 📊 Charger données
    private void chargerDonnees() {

        list.clear();
        ids.clear();

        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM SALLE", null);

        while (c.moveToNext()) {

            ids.add(c.getInt(0));

            String nom = c.getString(1);
            String heure = c.getString(2);
            int total = c.getInt(3);
            int dispo = c.getInt(4);
            String image = c.getString(5);

            HashMap<String, String> map = new HashMap<>();

            map.put("text", nom + " [" + heure + "]\nPlaces: " + dispo + "/" + total);

            if (image == null || image.isEmpty()) {
                map.put("image", "");
            } else {
                map.put("image", image);
            }

            list.add(map);
        }

        c.close();
        adapter.notifyDataSetChanged();
    }
}