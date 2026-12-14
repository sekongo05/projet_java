package ci.esatic.presentic.classe.dto;

/**
 * DTO représentant une classe.
 */
public class ClasseDto {
    private Integer id;
    private String code;
    private String libelle;
    private String anneeAcademique;

    public ClasseDto() {
    }

    public ClasseDto(Integer id, String code, String libelle, String anneeAcademique) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
        this.anneeAcademique = anneeAcademique;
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

    @Override
    public String toString() {
        if (code == null || code.isBlank()) {
            return libelle == null ? "" : libelle;
        }
        return code + " — " + (libelle == null ? "" : libelle);
    }
}
