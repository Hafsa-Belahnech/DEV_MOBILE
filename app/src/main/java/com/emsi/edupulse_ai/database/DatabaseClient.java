package com.emsi.edupulse_ai.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

public class DatabaseClient {

    private static final String DATABASE_NAME = "edupulse_database";

    private static AppDB instance;

    private DatabaseClient() {
    }

    // Callback exécuté lors de la création initiale de la base.
    private static final RoomDatabase.Callback DATABASE_CALLBACK =
            new RoomDatabase.Callback() {

                @Override
                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                    super.onCreate(db);

                    // Insertion des comptes de démonstration.
                    insererEtudiantAvecModules(db, "etudiant", "1234");
                    insererEtudiantAvecModules(db, "amine", "edu2026");
                    insererEtudiantAvecModules(db, "sara", "1234");
                }
            };

    // Retourne l'instance unique de la base de données.
    public static synchronized AppDB getInstance(Context context) {

        if (instance == null) {

            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDB.class,
                            DATABASE_NAME
                    )
                    .addCallback(DATABASE_CALLBACK)
                    //appel du DAO
                    .allowMainThreadQueries()
                    .build();
        }

        return instance;
    }

    // Insère un étudiant puis les six modules qui lui sont associés.
    private static void insererEtudiantAvecModules(
            SupportSQLiteDatabase db,
            String username,
            String password
    ) {

        ContentValues valeursEtudiant = new ContentValues();

        valeursEtudiant.put("username", username);
        valeursEtudiant.put("password", password);
        valeursEtudiant.put("role", "Etudiant");

        // Récupération de l'identifiant généré après insertion.
        long etudiantId = db.insert(
                "etudiants",
                SQLiteDatabase.CONFLICT_ABORT,
                valeursEtudiant
        );

        if (etudiantId == -1) {
            return;
        }

        // Liste des modules initiaux.
        String[][] modules = {
                {"Programmation Java", "INF101", "85", "Très active", "Faible"},
                {"Bases de données", "INF102", "60", "Moyenne", "Moyen"},
                {"Réseaux", "INF103", "40", "Faible", "Élevé"},
                {"Mathématiques", "MAT101", "55", "Moyenne", "Moyen"},
                {"Anglais", "LNG101", "90", "Très active", "Faible"},
                {"Systèmes d'exploitation", "INF104", "30", "Faible", "Élevé"}
        };

        // Insertion des modules associés à cet étudiant.
        for (String[] module : modules) {

            ContentValues valeursModule = new ContentValues();

            valeursModule.put("etudiantId", etudiantId);
            valeursModule.put("nom", module[0]);
            valeursModule.put("code", module[1]);
            valeursModule.put("progression", Integer.parseInt(module[2]));
            valeursModule.put("activite", module[3]);
            valeursModule.put("vigilance", module[4]);

            db.insert(
                    "modules",
                    SQLiteDatabase.CONFLICT_ABORT,
                    valeursModule
            );
        }
    }
}