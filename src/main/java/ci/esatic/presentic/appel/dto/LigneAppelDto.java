package ci.esatic.presentic.appel.dto;

/**
 * DTO utilisé lors de la prise d'appel (étudiant + case à cocher présent).
 */
public class LigneAppelDto {
    private Integer idEtudiant;
    private String matricule;
    private String nom;
    private String prenom;
    private boolean present;

    public LigneAppelDto() {
    }

    public LigneAppelDto(Integer idEtudiant, String matricule, String nom,
                         String prenom, boolean present) {
        this.idEtudiant = idEtudiant;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.present = present;
    }

    public String getNomComplet() {
        String p = prenom == null ? "" : prenom.trim();
        String n = nom == null ? "" : nom.trim();
        return (p + " " + n).trim();
    }

    public Integer getIdEtudiant() {
        return idEtudiant;
    }

    public void setIdEtudiant(Integer idEtudiant) {
        this.idEtudiant = idEtudiant;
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

    public boolean isPresent() {
        return present;
    }

    public void setPresent(boolean present) {
        this.present = present;
    }
}
