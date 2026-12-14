package ci.esatic.presentic.util;

import ci.esatic.presentic.auth.dto.UtilisateurDto;

/**
 * Session applicative conservant l'utilisateur actuellement authentifié.
 */
public final class Session {
    private static UtilisateurDto utilisateurConnecte;

    private Session() {
    }

    public static void ouvrir(UtilisateurDto utilisateur) {
        utilisateurConnecte = utilisateur;
    }

    public static void fermer() {
        utilisateurConnecte = null;
    }

    public static UtilisateurDto getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public static boolean estConnecte() {
        return utilisateurConnecte != null;
    }
}
