package ci.esatic.presentic.classe.entity;

/**
 * Entité représentant une classe / promotion (ex. L3-DASI).
 */
public class Classe {
    private Integer id;
    private String code;
    private String libelle;
    private String anneeAcademique;
    private boolean isDeleted;

    public Classe() {
    }

    public Classe(Integer id, String code, String libelle, String anneeAcademique, boolean isDeleted) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
        this.anneeAcademique = anneeAcademique;
        this.isDeleted = isDeleted;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getAnneeAcademique() {
        return anneeAcademique;
    }

    public void setAnneeAcademique(String anneeAcademique) {
        this.anneeAcademique = anneeAcademique;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
}
