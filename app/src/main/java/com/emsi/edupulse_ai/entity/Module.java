package com.emsi.edupulse_ai.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;


@Entity( //C'est une annotation de Room. Elle indique que cette classe représente une table dans la base de données.
        tableName = "modules",
        foreignKeys = {
                @ForeignKey(//Définit le nom de la table SQLite : modules.
                        entity = Etudiant.class, //la table parent est représentée par la classe Etudiant
                        parentColumns = "id", //on utilise l'identifiant de l'étudiant
                        childColumns = "etudiantId", //la colonne etudiantId de la table modules fait référence à cet identifiant.
                        onDelete = ForeignKey.CASCADE //Cela signifie que si un étudiant est supprimé, ses modules associés sont automatiquement supprimés également.
                )
        },
        indices = {@Index("etudiantId")}//Crée un index sur la colonne etudiantId pour améliorer les performances des recherches qui utilisent cette colonne.
)
public class Module {

    @PrimaryKey(autoGenerate = true) //SQLite génère automatiquement un identifiant lors de l'insertion.
    private int id;

    private int etudiantId;
    private String nom;
    private String code;
    private int progression;
    private String activite;
    private String vigilance;


    //Le constructeur permet de créer un objet Module en initialisant ses attributs.
    public Module(int etudiantId, String nom, String code,
                  int progression, String activite, String vigilance) {
        this.etudiantId = etudiantId;
        this.nom = nom;
        this.code = code;
        this.progression = progression;
        this.activite = activite;
        this.vigilance = vigilance;
    }
    //Pourquoi ne pas passer id dans le constructeur ?
    //
    //Parce que l'identifiant est généré automatiquement par Room lors de l'insertion.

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

