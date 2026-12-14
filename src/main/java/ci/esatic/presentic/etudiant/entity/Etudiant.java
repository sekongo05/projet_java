package ci.esatic.presentic.etudiant.entity;

import ci.esatic.presentic.classe.entity.Classe;

/**
 * Entité représentant un étudiant rattaché à une classe unique.
 */
public class Etudiant {
    private Integer id;
    private String matricule;
    private String nom;
    private String prenom;
    private Integer idClasse;
    private Classe classe;
    private boolean isDeleted;

    public Etudiant() {
    }

    public Etudiant(Integer id, String matricule, String nom, String prenom,
                    Integer idClasse, boolean isDeleted) {
        this.id = id;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.idClasse = idClasse;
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

    public Integer getIdClasse() {
        return idClasse;
    }

    public void setIdClasse(Integer idClasse) {
        this.idClasse = idClasse;
    }

    public Classe getClasse() {
        return classe;
    }

    public void setClasse(Classe classe) {
        this.classe = classe;
        if (classe != null && classe.getId() != null) {
            this.idClasse = classe.getId();
        }
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
}
