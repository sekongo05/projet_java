package ci.esatic.presentic.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilitaire de hachage et de vérification des mots de passe avec BCrypt.
 */
public final class PasswordHasher {
    private static final int BCRYPT_ROUNDS = 10;

    private PasswordHasher() {
    }

    public static String hacher(String motDePasseEnClair) {
        return BCrypt.hashpw(motDePasseEnClair, BCrypt.gensalt(BCRYPT_ROUNDS));
    }

    public static boolean verifier(String motDePasseEnClair, String hashStocke) {
        if (motDePasseEnClair == null || hashStocke == null || hashStocke.isBlank()) {
            return false;
        }
        return BCrypt.checkpw(motDePasseEnClair, hashStocke);
    }
}
