package ci.esatic.presentic.appel.entity;

import ci.esatic.presentic.enums.StatutPresence;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une fiche d'appel figée (snapshot immuable à l'enregistrement).
 */
public class FicheAppel {
    private Integer id;
    private LocalDateTime dateHeure;
    private Integer idEnseignant;
    private Integer idClasse;
    private Integer idMatiere;
    private String enseignantNomComplet;
    private String classeLibelle;
    private String matiereLibelle;
    private String creneauHoraire;
    private boolean isDeleted;
    private List<LignePresence> lignes = new ArrayList<>();

    public FicheAppel() {
    }

    public FicheAppel(Integer id, LocalDateTime dateHeure, Integer idEnseignant,
                      Integer idClasse, Integer idMatiere, String enseignantNomComplet,
                      String classeLibelle, String matiereLibelle, boolean isDeleted) {
        this(id, dateHeure, idEnseignant, idClasse, idMatiere,
                enseignantNomComplet, classeLibelle, matiereLibelle, null, isDeleted);
    }

    public FicheAppel(Integer id, LocalDateTime dateHeure, Integer idEnseignant,
                      Integer idClasse, Integer idMatiere, String enseignantNomComplet,
                      String classeLibelle, String matiereLibelle, String creneauHoraire, boolean isDeleted) {
        this.id = id;
        this.dateHeure = dateHeure;
        this.idEnseignant = idEnseignant;
        this.idClasse = idClasse;
        this.idMatiere = idMatiere;
        this.enseignantNomComplet = enseignantNomComplet;
        this.classeLibelle = classeLibelle;
        this.matiereLibelle = matiereLibelle;
        this.creneauHoraire = creneauHoraire;
        this.isDeleted = isDeleted;
    }

    public void ajouterLigne(LignePresence ligne) {
        if (ligne != null) {
            lignes.add(ligne);
        }
    }

    public int getNombrePresents() {
        int count = 0;
        for (LignePresence ligne : lignes) {
            if (ligne.getStatut() == StatutPresence.PRESENT) {
                count++;
            }
        }
        return count;
    }

    public int getNombreAbsents() {
        int count = 0;
        for (LignePresence ligne : lignes) {
            if (ligne.getStatut() == StatutPresence.ABSENT) {
                count++;
            }
        }
        return count;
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

    public Integer getIdEnseignant() {
        return idEnseignant;
    }

    public void setIdEnseignant(Integer idEnseignant) {
        this.idEnseignant = idEnseignant;
    }

    public Integer getIdClasse() {
        return idClasse;
    }

    public void setIdClasse(Integer idClasse) {
        this.idClasse = idClasse;
    }

    public Integer getIdMatiere() {
        return idMatiere;
    }

    public void setIdMatiere(Integer idMatiere) {
        this.idMatiere = idMatiere;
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

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }

    public List<LignePresence> getLignes() {
        return lignes;
    }

    public void setLignes(List<LignePresence> lignes) {
        this.lignes = lignes == null ? new ArrayList<>() : new ArrayList<>(lignes);
    }
}
