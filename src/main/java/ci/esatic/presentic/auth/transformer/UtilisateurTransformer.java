package ci.esatic.presentic.auth.transformer;

import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.auth.entity.Utilisateur;

/**
 * Conversion entre Utilisateur (entité) et UtilisateurDto (sans mot de passe).
 */
public class UtilisateurTransformer {

    public UtilisateurDto toDto(Utilisateur entity) {
        if (entity == null) {
            return null;
        }
        return new UtilisateurDto(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getLogin(),
                entity.getRole()
        );
    }
}
