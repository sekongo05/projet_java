package ci.esatic.presentic.matiere.transformer;

import ci.esatic.presentic.matiere.dto.MatiereDto;
import ci.esatic.presentic.matiere.entity.Matiere;

/**
 * Conversion bidirectionnelle entre Matiere et MatiereDto.
 */
public class MatiereTransformer {

    public MatiereDto toDto(Matiere entity) {
        if (entity == null) {
            return null;
        }
        return new MatiereDto(
                entity.getId(),
                entity.getCode(),
                entity.getLibelle()
        );
    }

    public Matiere toEntity(MatiereDto dto) {
        if (dto == null) {
            return null;
        }
        return new Matiere(
                dto.getId(),
                dto.getCode(),
                dto.getLibelle(),
                false
        );
    }
}
