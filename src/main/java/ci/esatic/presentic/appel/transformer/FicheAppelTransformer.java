package ci.esatic.presentic.appel.transformer;

import ci.esatic.presentic.appel.dto.FicheAppelDto;
import ci.esatic.presentic.appel.dto.FicheAppelResumeDto;
import ci.esatic.presentic.appel.dto.LignePresenceDto;
import ci.esatic.presentic.appel.entity.FicheAppel;

import java.util.List;

/**
 * Conversion entre FicheAppel et FicheAppelDto / FicheAppelResumeDto.
 */
public class FicheAppelTransformer {
    private final LignePresenceTransformer lignePresenceTransformer;

    public FicheAppelTransformer(LignePresenceTransformer lignePresenceTransformer) {
        this.lignePresenceTransformer = lignePresenceTransformer;
    }

    public FicheAppelDto toDto(FicheAppel entity) {
        if (entity == null) {
            return null;
        }
        List<LignePresenceDto> lignes = entity.getLignes().stream()
                .map(lignePresenceTransformer::toDto)
                .toList();
        return new FicheAppelDto(
                entity.getId(),
                entity.getDateHeure(),
                entity.getEnseignantNomComplet(),
                entity.getClasseLibelle(),
                entity.getMatiereLibelle(),
                entity.getCreneauHoraire(),
                entity.getNombrePresents(),
                entity.getNombreAbsents(),
                lignes
        );
    }

    public FicheAppelResumeDto toResumeDto(FicheAppel entity) {
        if (entity == null) {
            return null;
        }
        return new FicheAppelResumeDto(
                entity.getId(),
                entity.getDateHeure(),
                entity.getEnseignantNomComplet(),
                entity.getClasseLibelle(),
                entity.getMatiereLibelle(),
                entity.getCreneauHoraire(),
                entity.getNombrePresents(),
                entity.getNombreAbsents()
        );
    }
}
