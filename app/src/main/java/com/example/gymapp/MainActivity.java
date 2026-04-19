package com.example.gymapp;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    GymDBHelper helper;
    ListView lv;
    EditText etSearch;
    Spinner spinnerFiltre;
    ArrayList<Integer> ids = new ArrayList<>();
    ArrayList<String> typesOrigine = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        helper = new GymDBHelper(this);
        lv = findViewById(R.id.lv);//listeview
        etSearch = findViewById(R.id.etSearch);
        spinnerFiltre = findViewById(R.id.spinnerFiltre);

        etSearch.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) { actualiser(); }
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
        });

        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra("ID", -1); // -1 indique une création
            startActivity(i);
        });

        findViewById(R.id.btnGoToSalles).setOnClickListener(v ->
                startActivity(new Intent(this, AdminSalleActivity.class)));

        findViewById(R.id.btnLogoutAdmin).setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        lv.setOnItemClickListener((ad, view, pos, id) -> {
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra("ID", ids.get(pos));
            i.putExtra("TYPE", typesOrigine.get(pos));
            startActivity(i);
        });

        actualiser();
    }

    // Fonction pour charger et filtrer les données
    void actualiser() {
        SQLiteDatabase db = helper.getReadableDatabase();
        ids.clear();
        typesOrigine.clear();
        ArrayList<AdherentModel> maListeTable = new ArrayList<>();
        String nom = etSearch.getText().toString().trim();

        // Requête UNION pour fusionner ADHERENT (Manuel) et USER (Inscrit via App)
        // On récupère : ID, Nom, Abonnement, Origine, et le Nom de la Salle réservée
        String query = "SELECT id, nom, abonnement, 'ADHERENT' as ori, '---' as salle FROM ADHERENT WHERE nom LIKE ? " +
                "UNION " +
                "SELECT U.id, U.nom, U.abonnement, 'USER' as ori, IFNULL(S.nom_salle, 'Aucune') as salle " +
                "FROM USER U " +
                "LEFT JOIN RESERVATION R ON U.id = R.user_id " +
                "LEFT JOIN SALLE S ON R.salle_id = S.id " +
                "WHERE U.nom LIKE ?";

        Cursor c = db.rawQuery(query, new String[]{nom + "%", nom + "%"});

        while (c.moveToNext()) {
            ids.add(c.getInt(0));           // ID réel
            typesOrigine.add(c.getString(3)); // 'USER' ou 'ADHERENT'

            // On remplit le modèle pour l'affichage dans la table
            maListeTable.add(new AdherentModel(
                    c.getString(1), // Nom
                    c.getString(2), // Abonnement
                    c.getString(4)  // Salle
            ));
        }

        // On applique l'Adapter personnalisé
        lv.setAdapter(new MyTableAdapter(this, maListeTable));
        c.close();
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiser();
    }

    // --- L'ADAPTER PERSONNALISÉ (DESSINE LES LIGNES DU TABLEAU) ---
    class MyTableAdapter extends BaseAdapter {
        Context context;
        ArrayList<AdherentModel> data;

        public MyTableAdapter(Context c, ArrayList<AdherentModel> d) {
            this.context = c;
            this.data = d;
        }

        @Override public int getCount() { return data.size(); }
        @Override public Object getItem(int i) { return data.get(i); }
        @Override public long getItemId(int i) { return i; }

        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            // Utilise row_adherent.xml pour chaque ligne
            if (view == null) {
                view = LayoutInflater.from(context).inflate(R.layout.row_adherent, null);
            }

            TextView tNom = view.findViewById(R.id.txtNom);
            TextView tAbo = view.findViewById(R.id.txtAbo);
            TextView tSal = view.findViewById(R.id.txtSalle);

            // Remplissage des colonnes
            tNom.setText(data.get(i).nom);
            tAbo.setText(data.get(i).abo);
            tSal.setText(data.get(i).salle);

            return view;
        }
    }
}