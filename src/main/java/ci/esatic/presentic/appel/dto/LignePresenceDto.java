package ci.esatic.presentic.appel.dto;

import ci.esatic.presentic.enums.StatutPresence;

/**
 * DTO représentant une ligne de présence enregistrée (snapshot étudiant + statut).
 */
public class LignePresenceDto {
    private Integer id;
    private String matricule;
    private String nom;
    private String prenom;
    private StatutPresence statut;

    public LignePresenceDto() {
    }

    public LignePresenceDto(Integer id, String matricule, String nom,
                            String prenom, StatutPresence statut) {
        this.id = id;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.statut = statut;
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
}
