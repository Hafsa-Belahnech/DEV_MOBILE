package com.emsi.edupulse_ai.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "demandes_soutien",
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
public class DemandeSoutien {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int etudiantId;
    private String module;
    private String vigilance;
    private String ressenti;
    private String difficultes;
    private long dateCreation;

    public DemandeSoutien(int etudiantId, String module, String vigilance,
                          String ressenti, String difficultes, long dateCreation) {
        this.etudiantId = etudiantId;
        this.module = module;
        this.vigilance = vigilance;
        this.ressenti = ressenti;
        this.difficultes = difficultes;
        this.dateCreation = dateCreation;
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

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getVigilance() {
        return vigilance;
    }

    public void setVigilance(String vigilance) {
        this.vigilance = vigilance;
    }

    public String getRessenti() {
        return ressenti;
    }

    public void setRessenti(String ressenti) {
        this.ressenti = ressenti;
    }

    public String getDifficultes() {
        return difficultes;
    }

    public void setDifficultes(String difficultes) {
        this.difficultes = difficultes;
    }

    public long getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(long dateCreation) {
        this.dateCreation = dateCreation;
    }
}