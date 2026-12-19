package com.emsi.edupulse_ai.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.emsi.edupulse_ai.entity.Seance;

import java.util.List;

@Dao
public interface SeanceDAO {

    // CREATE : enregistrer une séance.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long inserer(Seance seance);

    // READ : afficher les séances d'un étudiant.
    @Query("SELECT * FROM seances WHERE etudiantId = :etudiantId ORDER BY id DESC")
    List<Seance> afficherParEtudiant(int etudiantId);

    // READ : rechercher une séance par son identifiant.
    @Query("SELECT * FROM seances WHERE id = :id LIMIT 1")
    Seance rechercherParId(int id);

    // UPDATE : modifier une séance.
    @Update
    int modifier(Seance seance);

    // DELETE : supprimer une séance.
    @Delete
    int supprimer(Seance seance);

    // DELETE : supprimer une séance par identifiant.
    @Query("DELETE FROM seances WHERE id = :id")
    int supprimerParId(int id);
}