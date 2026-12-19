package com.emsi.edupulse_ai.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "seances",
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
public class Seance {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int etudiantId;
    private String titre;
    private String module;
    private String date;
    private String heure;
    private String rappel;

    public Seance(int etudiantId, String titre, String module,
                  String date, String heure, String rappel) {
        this.etudiantId = etudiantId;
        this.titre = titre;
        this.module = module;
        this.date = date;
        this.heure = heure;
        this.rappel = rappel;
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

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getHeure() {
        return heure;
    }

    public void setHeure(String heure) {
        this.heure = heure;
    }

    public String getRappel() {
        return rappel;
    }

    public void setRappel(String rappel) {
        this.rappel = rappel;
    }
}