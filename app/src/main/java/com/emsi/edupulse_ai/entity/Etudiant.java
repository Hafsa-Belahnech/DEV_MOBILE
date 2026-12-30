package com.emsi.edupulse_ai.entity;
/*
 * Projet : EduPulse AI
 * Fichier : Etudiant.java
 * Description :
 * Responsable : HAFSA BELAHNECH
 */

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "etudiants",
        indices = {@Index(value = {"username"}, unique = true)}
)
public class Etudiant {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    private String username;

    @NonNull
    private String password;

    @NonNull
    private String role;

    // Constructeur utilisé par Room pour créer un étudiant.
    public Etudiant(@NonNull String username,
                    @NonNull String password,
                    @NonNull String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Retourne l'identifiant de l'étudiant.
    public int getId() {
        return id;
    }

    // Modifie l'identifiant de l'étudiant.
    public void setId(int id) {
        this.id = id;
    }

    @NonNull
    public String getUsername() {
        return username;
    }

    public void setUsername(@NonNull String username) {
        this.username = username;
    }

    @NonNull
    public String getPassword() {
        return password;
    }

    public void setPassword(@NonNull String password) {
        this.password = password;
    }

    @NonNull
    public String getRole() {
        return role;
    }

    public void setRole(@NonNull String role) {
        this.role = role;
    }
}
