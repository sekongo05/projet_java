package ci.esatic.presentic.auth.entity;

import ci.esatic.presentic.enums.Role;

/**
 * Entité abstraite représentant un utilisateur du système (Administrateur ou Enseignant).
 */
public abstract class Utilisateur {
    private Integer id;
    private String nom;
    private String prenom;
    private String login;
    private String motDePasseHash;
    private Role role;
    private boolean isDeleted;

    protected Utilisateur() {
    }

    protected Utilisateur(Integer id, String nom, String prenom, String login,
                          String motDePasseHash, Role role, boolean isDeleted) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.motDePasseHash = motDePasseHash;
        this.role = role;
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

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public void setMotDePasseHash(String motDePasseHash) {
        this.motDePasseHash = motDePasseHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
}
