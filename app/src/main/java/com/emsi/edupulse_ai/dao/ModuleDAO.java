package com.emsi.edupulse_ai.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.emsi.edupulse_ai.entity.ModuleEntity;

import java.util.List;

@Dao
public interface ModuleDAO {

    // CREATE : ajouter un module.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long inserer(ModuleEntity module);

    // READ : récupérer les modules d'un étudiant.
    @Query("SELECT * FROM modules WHERE etudiantId = :etudiantId")
    List<ModuleEntity> afficherParEtudiant(int etudiantId);

    // READ : rechercher un module par son identifiant.
    @Query("SELECT * FROM modules WHERE id = :id LIMIT 1")
    ModuleEntity rechercherParId(int id);

    // READ : filtrer les modules selon le niveau de vigilance.
    @Query("SELECT * FROM modules WHERE etudiantId = :etudiantId AND vigilance = :vigilance")
    List<ModuleEntity> filtrerParVigilance(int etudiantId, String vigilance);

    // UPDATE : modifier un module.
    @Update
    int modifier(ModuleEntity module);

    // DELETE : supprimer un module.
    @Delete
    int supprimer(ModuleEntity module);

    // DELETE : supprimer un module à partir de son identifiant.
    @Query("DELETE FROM modules WHERE id = :id")
    int supprimerParId(int id);
}