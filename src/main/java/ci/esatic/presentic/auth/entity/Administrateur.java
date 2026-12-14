package ci.esatic.presentic.auth.entity;

import ci.esatic.presentic.enums.Role;

/**
 * Entité représentant un administrateur de l'application.
 */
public class Administrateur extends Utilisateur {

    public Administrateur() {
        setRole(Role.ADMINISTRATEUR);
    }

    public Administrateur(Integer id, String nom, String prenom, String login,
                          String motDePasseHash, boolean isDeleted) {
        super(id, nom, prenom, login, motDePasseHash, Role.ADMINISTRATEUR, isDeleted);
    }
}
