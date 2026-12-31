
package com.emsi.edupulse_ai.dao;

/*
 * Projet : EduPulse AI
 * Fichier : EtudiantDAO.java
 * Description :
 * Responsable : HAFSA AJABBOUNE
 */
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.emsi.edupulse_ai.entity.Module;

import java.util.List;

// Indique à Room que cette interface contient
// les méthodes d'accès à la table des modules.
@Dao
public interface ModuleDAO {

    // CREATE : ajouter un module.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long inserer(Module module);

    // READ : récupérer les modules d'un étudiant.
    @Query("SELECT * FROM modules WHERE etudiantId = :etudiantId")
    List<Module> afficherParEtudiant(int etudiantId);

    // READ : rechercher un module par son identifiant.
    @Query("SELECT * FROM modules WHERE id = :id LIMIT 1")
    Module rechercherParId(int id);

    // READ : filtrer les modules selon leur niveau de vigilance.
    @Query("SELECT * FROM modules WHERE etudiantId = :etudiantId AND vigilance = :vigilance")
    List<Module> filtrerParVigilance(int etudiantId, String vigilance);

    // UPDATE : modifier un module.
    @Update
    int modifier(Module module);

    // DELETE : supprimer un module.
    @Delete
    int supprimer(Module module);

    // DELETE : supprimer un module à partir de son identifiant.
    @Query("DELETE FROM modules WHERE id = :id")
    int supprimerParId(int id);
}
