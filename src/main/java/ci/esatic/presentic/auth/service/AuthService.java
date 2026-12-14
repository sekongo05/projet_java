package ci.esatic.presentic.auth.service;

import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.auth.entity.Utilisateur;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.auth.repository.UtilisateurRepository;
import ci.esatic.presentic.auth.transformer.UtilisateurTransformer;
import ci.esatic.presentic.util.PasswordHasher;

import java.util.Optional;

/**
 * Service d'authentification (BCrypt + contrôle is_deleted).
 */
public class AuthService {
    private static final String ERREUR_IDENTIFIANTS = "Identifiant ou mot de passe incorrect";

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurTransformer utilisateurTransformer;

    public AuthService(UtilisateurRepository utilisateurRepository,
                       UtilisateurTransformer utilisateurTransformer) {
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurTransformer = utilisateurTransformer;
    }

    public UtilisateurDto authentifier(String login, String motDePasse) {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            throw new MetierException(ERREUR_IDENTIFIANTS);
        }

        Optional<Utilisateur> opt = utilisateurRepository.trouverParLogin(login.trim());
        if (opt.isEmpty()) {
            throw new MetierException(ERREUR_IDENTIFIANTS);
        }

        Utilisateur utilisateur = opt.get();
        if (utilisateur.isDeleted()
                || !PasswordHasher.verifier(motDePasse, utilisateur.getMotDePasseHash())) {
            throw new MetierException(ERREUR_IDENTIFIANTS);
        }

        return utilisateurTransformer.toDto(utilisateur);
    }
}
