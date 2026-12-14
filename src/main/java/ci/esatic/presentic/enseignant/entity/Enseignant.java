package ci.esatic.presentic.enseignant.entity;

import ci.esatic.presentic.auth.entity.Utilisateur;
import ci.esatic.presentic.enums.Role;

/**
 * Entité représentant un enseignant (hérite de Utilisateur).
 */
public class Enseignant extends Utilisateur {
    private String email;
    private String telephone;

    public Enseignant() {
        setRole(Role.ENSEIGNANT);
    }

    public Enseignant(Integer id, String nom, String prenom, String login,
                      String motDePasseHash, String email, String telephone, boolean isDeleted) {
        super(id, nom, prenom, login, motDePasseHash, Role.ENSEIGNANT, isDeleted);
        this.email = email;
        this.telephone = telephone;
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
}
