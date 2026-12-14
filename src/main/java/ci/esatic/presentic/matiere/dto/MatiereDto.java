package ci.esatic.presentic.matiere.dto;

/**
 * DTO représentant une matière.
 */
public class MatiereDto {
    private Integer id;
    private String code;
    private String libelle;

    public MatiereDto() {
    }

    public MatiereDto(Integer id, String code, String libelle) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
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

    @Override
    public String toString() {
        if (code == null || code.isBlank()) {
            return libelle == null ? "" : libelle;
        }
        return code + " — " + (libelle == null ? "" : libelle);
    }
}
