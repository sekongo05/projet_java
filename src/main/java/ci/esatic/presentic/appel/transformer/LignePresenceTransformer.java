package ci.esatic.presentic.appel.transformer;

import ci.esatic.presentic.appel.dto.LignePresenceDto;
import ci.esatic.presentic.appel.entity.LignePresence;

/**
 * Conversion entre LignePresence et LignePresenceDto.
 */
public class LignePresenceTransformer {

    public LignePresenceDto toDto(LignePresence entity) {
        if (entity == null) {
            return null;
        }
        return new LignePresenceDto(
                entity.getId(),
                entity.getMatricule(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getStatut()
        );
    }
}
