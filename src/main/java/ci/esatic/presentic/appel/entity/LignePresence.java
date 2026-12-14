package ci.esatic.presentic.appel.entity;

import ci.esatic.presentic.enums.StatutPresence;

/**
 * Entité représentant une ligne de présence figée (snapshot étudiant + statut).
 */
public class LignePresence {
    private Integer id;
    private Integer idFicheAppel;
    private String matricule;
    private String nom;
    private String prenom;
    private StatutPresence statut;
    private boolean isDeleted;

    public LignePresence() {
    }

    public LignePresence(Integer id, Integer idFicheAppel, String matricule, String nom,
                         String prenom, StatutPresence statut, boolean isDeleted) {
        this.id = id;
        this.idFicheAppel = idFicheAppel;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.statut = statut;
        this.isDeleted = isDeleted;
    }

    public String getNomComplet() {
        String p = prenom == null ? "" : prenom.trim();
        String n = nom == null ? "" : nom.trim();
        return (p + " " + n).trim();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdFicheAppel() {
        return idFicheAppel;
    }

    public void setIdFicheAppel(Integer idFicheAppel) {
        this.idFicheAppel = idFicheAppel;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public StatutPresence getStatut() {
        return statut;
    }

    public void setStatut(StatutPresence statut) {
        this.statut = statut;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
}
