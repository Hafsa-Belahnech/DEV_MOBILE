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

@Dao //indique à Room que cette interface contient les méthodes permettant d'interagir avec la table de la base de données.

//CRUD signifie :
//- Create : créer.
//- Read : lire.
//- Update : modifier.
//- Delete : supprimer.
public interface ModuleDAO {

    // CREATE : ajouter un module.
    @Insert(onConflict = OnConflictStrategy.ABORT) //signifie que l'insertion est annulée en cas de conflit.
    long inserer(Module module); //représente l'identifiant de la ligne insérée.

    // READ : récupérer les modules d'un étudiant.
    @Query("SELECT * FROM Module WHERE etudiantId = :etudiantId")
    List<Module> afficherParEtudiant(int etudiantId); //retourner une liste d'objets ModuleEntity.

    // READ : rechercher un module par son identifiant.
    @Query("SELECT * FROM Module WHERE id = :id LIMIT 1") //limite le résultat à une seule ligne.
    Module rechercherParId(int id);

    // READ : filtrer les modules selon le niveau de vigilance.
    @Query("SELECT * FROM Module WHERE etudiantId = :etudiantId AND vigilance = :vigilance")
    List<Module> filtrerParVigilance(int etudiantId, String vigilance);

    // UPDATE : modifier un module.
    @Update
    int modifier(Module module);

    // DELETE : supprimer un module.
    @Delete
    int supprimer(Module module);

    // DELETE : supprimer un module à partir de son identifiant.
    @Query("DELETE FROM Module WHERE id = :id")
    int supprimerParId(int id);
}
