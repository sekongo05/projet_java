package ci.esatic.presentic.appel.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO détaillé d'une fiche d'appel (avec liste des lignes de présence).
 */
public class FicheAppelDto {
    private Integer id;
    private LocalDateTime dateHeure;
    private String enseignantNomComplet;
    private String classeLibelle;
    private String matiereLibelle;
    private String creneauHoraire;
    private int nombrePresents;
    private int nombreAbsents;
    private List<LignePresenceDto> lignes = new ArrayList<>();

    public FicheAppelDto() {
    }

    public FicheAppelDto(Integer id, LocalDateTime dateHeure, String enseignantNomComplet,
                         String classeLibelle, String matiereLibelle,
                         int nombrePresents, int nombreAbsents,
                         List<LignePresenceDto> lignes) {
        this(id, dateHeure, enseignantNomComplet, classeLibelle, matiereLibelle,
                null, nombrePresents, nombreAbsents, lignes);
    }

    public FicheAppelDto(Integer id, LocalDateTime dateHeure, String enseignantNomComplet,
                         String classeLibelle, String matiereLibelle, String creneauHoraire,
                         int nombrePresents, int nombreAbsents,
                         List<LignePresenceDto> lignes) {
        this.id = id;
        this.dateHeure = dateHeure;
        this.enseignantNomComplet = enseignantNomComplet;
        this.classeLibelle = classeLibelle;
        this.matiereLibelle = matiereLibelle;
        this.creneauHoraire = creneauHoraire;
        this.nombrePresents = nombrePresents;
        this.nombreAbsents = nombreAbsents;
        this.lignes = lignes == null ? new ArrayList<>() : new ArrayList<>(lignes);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getEnseignantNomComplet() {
        return enseignantNomComplet;
    }

    public void setEnseignantNomComplet(String enseignantNomComplet) {
        this.enseignantNomComplet = enseignantNomComplet;
    }

    public String getClasseLibelle() {
        return classeLibelle;
    }

    public void setClasseLibelle(String classeLibelle) {
        this.classeLibelle = classeLibelle;
    }

    public String getMatiereLibelle() {
        return matiereLibelle;
    }

    public void setMatiereLibelle(String matiereLibelle) {
        this.matiereLibelle = matiereLibelle;
    }

    public String getCreneauHoraire() {
        return creneauHoraire;
    }

    public void setCreneauHoraire(String creneauHoraire) {
        this.creneauHoraire = creneauHoraire;
    }

    public int getNombrePresents() {
        return nombrePresents;
    }

    public void setNombrePresents(int nombrePresents) {
        this.nombrePresents = nombrePresents;
    }

    public int getNombreAbsents() {
        return nombreAbsents;
    }

    public void setNombreAbsents(int nombreAbsents) {
        this.nombreAbsents = nombreAbsents;
    }

    public List<LignePresenceDto> getLignes() {
        return lignes;
    }

    public void setLignes(List<LignePresenceDto> lignes) {
        this.lignes = lignes == null ? new ArrayList<>() : new ArrayList<>(lignes);
    }
}
