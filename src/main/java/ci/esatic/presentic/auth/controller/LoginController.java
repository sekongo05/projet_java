package ci.esatic.presentic.auth.controller;

import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.auth.service.AuthService;
import ci.esatic.presentic.util.Session;

/**
 * Contrôleur Java pur pour l'authentification et la gestion de session.
 */
public class LoginController {
    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    public UtilisateurDto connecter(String login, String motDePasse) {
        UtilisateurDto utilisateur = authService.authentifier(login, motDePasse);
        Session.ouvrir(utilisateur);
        return utilisateur;
    }

    public void deconnecter() {
        Session.fermer();
    }
}
