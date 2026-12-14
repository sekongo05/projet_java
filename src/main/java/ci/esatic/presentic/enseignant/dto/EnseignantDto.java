package ci.esatic.presentic.enseignant.dto;

/**
 * DTO représentant un enseignant (sans mot de passe haché).
 */
public class EnseignantDto {
    private Integer id;
    private String nom;
    private String prenom;
    private String login;
    private String email;
    private String telephone;

    public EnseignantDto() {
    }

    public EnseignantDto(Integer id, String nom, String prenom, String login,
                         String email, String telephone) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.email = email;
        this.telephone = telephone;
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

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    @Override
    public String toString() {
        return getNomComplet();
    }
}
