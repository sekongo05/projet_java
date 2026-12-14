package ci.esatic.presentic.affectation.dto;

/**
 * DTO représentant une affectation (classe + matière + enseignant).
 */
public class AffectationDto {
    private Integer id;
    private Integer idClasse;
    private String classeCode;
    private String classeLibelle;
    private Integer idMatiere;
    private String matiereCode;
    private String matiereLibelle;
    private Integer idEnseignant;
    private String enseignantNomComplet;

    public AffectationDto() {
    }

    public AffectationDto(Integer id, Integer idClasse, String classeCode, String classeLibelle,
                          Integer idMatiere, String matiereCode, String matiereLibelle,
                          Integer idEnseignant, String enseignantNomComplet) {
        this.id = id;
        this.idClasse = idClasse;
        this.classeCode = classeCode;
        this.classeLibelle = classeLibelle;
        this.idMatiere = idMatiere;
        this.matiereCode = matiereCode;
        this.matiereLibelle = matiereLibelle;
        this.idEnseignant = idEnseignant;
        this.enseignantNomComplet = enseignantNomComplet;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public Integer getIdMatiere() {
        return idMatiere;
    }

    public void setIdMatiere(Integer idMatiere) {
        this.idMatiere = idMatiere;
    }

    public String getMatiereCode() {
        return matiereCode;
    }

    public void setMatiereCode(String matiereCode) {
        this.matiereCode = matiereCode;
    }

    public String getMatiereLibelle() {
        return matiereLibelle;
    }

    public void setMatiereLibelle(String matiereLibelle) {
        this.matiereLibelle = matiereLibelle;
    }

    public Integer getIdEnseignant() {
        return idEnseignant;
    }

    public void setIdEnseignant(Integer idEnseignant) {
        this.idEnseignant = idEnseignant;
    }

    public String getEnseignantNomComplet() {
        return enseignantNomComplet;
    }

    public void setEnseignantNomComplet(String enseignantNomComplet) {
        this.enseignantNomComplet = enseignantNomComplet;
    }

    @Override
    public String toString() {
        String c = classeCode != null ? classeCode : classeLibelle;
        String m = matiereLibelle != null ? matiereLibelle : matiereCode;
        return (c == null ? "" : c) + " — " + (m == null ? "" : m);
    }
}
