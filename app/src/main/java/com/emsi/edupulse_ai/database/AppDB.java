package com.emsi.edupulse_ai.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.emsi.edupulse_ai.dao.EtudiantDAO;
import com.emsi.edupulse_ai.dao.ModuleDAO;
import com.emsi.edupulse_ai.dao.SeanceDAO;
import com.emsi.edupulse_ai.dao.DemandeSoutienDAO;

import com.emsi.edupulse_ai.entity.Etudiant;
import com.emsi.edupulse_ai.entity.ModuleEntity;
import com.emsi.edupulse_ai.entity.Seance;
import com.emsi.edupulse_ai.entity.DemandeSoutien;

// Déclaration de la base de données et de ses tables.
@Database(
        entities = {
                Etudiant.class,
                ModuleEntity.class,
                Seance.class,
                DemandeSoutien.class
        },
        version = 1,
        exportSchema = false
)
public abstract class AppDB extends RoomDatabase {

    // Fournit l'accès aux opérations de la table Etudiant.
    public abstract EtudiantDAO recupEtudiantDAO();

    // Fournit l'accès aux opérations de la table Module.
    public abstract ModuleDAO recupModuleDAO();

    // Fournit l'accès aux opérations de la table Seance.
    public abstract SeanceDAO recupSeanceDAO();

    // Fournit l'accès aux opérations de la table DemandeSoutien.
    public abstract DemandeSoutienDAO recupDemandeSoutienDAO();
}