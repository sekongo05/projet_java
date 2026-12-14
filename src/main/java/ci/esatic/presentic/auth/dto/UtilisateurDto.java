package ci.esatic.presentic.auth.dto;

import ci.esatic.presentic.enums.Role;

/**
 * DTO représentant un utilisateur authentifié et ses informations de session.
 */
public class UtilisateurDto {
    private Integer id;
    private String nom;
    private String prenom;
    private String login;
    private Role role;

    public UtilisateurDto() {
    }

    public UtilisateurDto(Integer id, String nom, String prenom, String login, Role role) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.role = role;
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

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return getNomComplet();
    }
}
