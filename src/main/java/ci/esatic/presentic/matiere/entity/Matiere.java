package ci.esatic.presentic.matiere.entity;

/**
 * Entité représentant une matière enseignée.
 */
public class Matiere {
    private Integer id;
    private String code;
    private String libelle;
    private boolean isDeleted;

    public Matiere() {
    }

    public Matiere(Integer id, String code, String libelle, boolean isDeleted) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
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

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
}
