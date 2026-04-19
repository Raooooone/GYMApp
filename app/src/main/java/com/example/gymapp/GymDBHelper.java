package com.example.gymapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class GymDBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "GymSport.db";
    private static final int DATABASE_VERSION = 3;

    public GymDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Table ADMIN
        db.execSQL("CREATE TABLE ADMIN (username TEXT PRIMARY KEY, password TEXT)");

        // 2. Table ADHERENT (Pour la gestion admin)
        db.execSQL("CREATE TABLE ADHERENT (id INTEGER PRIMARY KEY AUTOINCREMENT, nom TEXT, prenom TEXT, telephone TEXT, abonnement TEXT)");

        // 3. Table USER (CORRIGÉE : Ajout de la colonne 'abonnement')
        db.execSQL("CREATE TABLE USER (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nom TEXT, " +
                "email TEXT UNIQUE, " +
                "password TEXT, " +
                "solde REAL DEFAULT 0.0, " +
                "abonnement TEXT DEFAULT 'Aucun')");

        db.execSQL("CREATE TABLE SALLE (id INTEGER PRIMARY KEY AUTOINCREMENT, nom_salle TEXT, heure TEXT, places_totales INTEGER, places_dispo INTEGER, image Texte)");

        db.execSQL("CREATE TABLE RESERVATION (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, salle_id INTEGER)");

        ContentValues adminValues = new ContentValues();
        adminValues.put("username", "admin");
        adminValues.put("password", "1234");
        db.insert("ADMIN", null, adminValues);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS ADMIN");
        db.execSQL("DROP TABLE IF EXISTS ADHERENT");
        db.execSQL("DROP TABLE IF EXISTS USER");
        db.execSQL("DROP TABLE IF EXISTS SALLE");
        db.execSQL("DROP TABLE IF EXISTS RESERVATION");
        onCreate(db);
    }
}