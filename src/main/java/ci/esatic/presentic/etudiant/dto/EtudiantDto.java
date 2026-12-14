package ci.esatic.presentic.etudiant.dto;

/**
 * DTO représentant un étudiant avec les informations de sa classe pour l'affichage.
 */
public class EtudiantDto {
    private Integer id;
    private String matricule;
    private String nom;
    private String prenom;
    private Integer idClasse;
    private String classeCode;
    private String classeLibelle;

    public EtudiantDto() {
    }

    public EtudiantDto(Integer id, String matricule, String nom, String prenom,
                       Integer idClasse, String classeCode, String classeLibelle) {
        this.id = id;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.idClasse = idClasse;
        this.classeCode = classeCode;
        this.classeLibelle = classeLibelle;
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

    public String getClasseCode() {
        return classeCode;
    }

    public void setClasseCode(String classeCode) {
        this.classeCode = classeCode;
    }

    public String getClasseLibelle() {
        return classeLibelle;
    }

    public void setClasseLibelle(String classeLibelle) {
        this.classeLibelle = classeLibelle;
    }

    @Override
    public String toString() {
        return matricule + " — " + getNomComplet();
    }
}
