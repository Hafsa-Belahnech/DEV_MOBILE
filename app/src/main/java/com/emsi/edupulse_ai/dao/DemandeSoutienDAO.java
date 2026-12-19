package com.emsi.edupulse_ai.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.emsi.edupulse_ai.entity.DemandeSoutien;

import java.util.List;

@Dao
public interface DemandeSoutienDAO {

    // CREATE : enregistrer une demande de soutien.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long inserer(DemandeSoutien demande);

    // READ : afficher les demandes d'un étudiant.
    @Query("SELECT * FROM demandes_soutien WHERE etudiantId = :etudiantId ORDER BY dateCreation DESC")
    List<DemandeSoutien> afficherParEtudiant(int etudiantId);

    // READ : rechercher une demande par identifiant.
    @Query("SELECT * FROM demandes_soutien WHERE id = :id LIMIT 1")
    DemandeSoutien rechercherParId(int id);

    // UPDATE : modifier une demande.
    @Update
    int modifier(DemandeSoutien demande);

    // DELETE : supprimer une demande.
    @Delete
    int supprimer(DemandeSoutien demande);

    // DELETE : supprimer une demande par identifiant.
    @Query("DELETE FROM demandes_soutien WHERE id = :id")
    int supprimerParId(int id);
}