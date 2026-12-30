package com.emsi.edupulse_ai.entity;
 /*
 * Projet : EduPulse AI
 * Fichier : Etudiant.java
 * Description :
 * Responsable : HAFSA BELAHNECH
 */
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;


@Entity( 
        tableName = "modules",
        foreignKeys = {
                @ForeignKey(
                        entity = Etudiant.class,
                        parentColumns = "id", 
                        childColumns = "etudiantId",
                        onDelete = ForeignKey.CASCADE 
                )
        },
        indices = {@Index("etudiantId")}
)
public class Module {

    @PrimaryKey(autoGenerate = true) 
    private int id;

    private int etudiantId;
    private String nom;
    private String code;
    private int progression;
    private String activite;
    private String vigilance;


    public Module(int etudiantId, String nom, String code,
                  int progression, String activite, String vigilance) {
        this.etudiantId = etudiantId;
        this.nom = nom;
        this.code = code;
        this.progression = progression;
        this.activite = activite;
        this.vigilance = vigilance;
    }
   
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(int etudiantId) {
        this.etudiantId = etudiantId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getProgression() {
        return progression;
    }

    public void setProgression(int progression) {
        this.progression = progression;
    }

    public String getActivite() {
        return activite;
    }

    public void setActivite(String activite) {
        this.activite = activite;
    }

    public String getVigilance() {
        return vigilance;
    }

    public void setVigilance(String vigilance) {
        this.vigilance = vigilance;
    }
}

//Les getters permettent de lire les attributs et les setters permettent de les modifier.

