package com.emsi.edupulse_ai.dao;
/*
 * Projet : EduPulse AI
 * Fichier : EtudiantDAO.java
 * Description :
 * Responsable : HAFSA BELAHNECH
 */
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.emsi.edupulse_ai.entity.Etudiant;

import java.util.List;

@Dao
public interface EtudiantDAO {

    // CREATE : ajouter un étudiant.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long inserer(Etudiant etudiant);

    // READ : rechercher un étudiant par son nom d'utilisateur.
    @Query("SELECT * FROM etudiants WHERE username = :username LIMIT 1")
    Etudiant rechercherParUsername(String username);

    // READ : vérifier les identifiants lors de la connexion.
    @Query("SELECT * FROM etudiants WHERE username = :username AND password = :password LIMIT 1")
    Etudiant verifierConnexion(String username, String password);

    // READ : rechercher un étudiant par son identifiant.
    @Query("SELECT * FROM etudiants WHERE id = :id LIMIT 1")
    Etudiant rechercherParId(int id);

    // READ : récupérer tous les étudiants.
    @Query("SELECT * FROM etudiants")
    List<Etudiant> afficherTous();

    // UPDATE : modifier les informations d'un étudiant.
    @Update
    int modifier(Etudiant etudiant);

    // DELETE : supprimer un étudiant.
    @Delete
    int supprimer(Etudiant etudiant);
}
