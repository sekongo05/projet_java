package ci.esatic.presentic.enseignant.transformer;

import ci.esatic.presentic.enseignant.dto.EnseignantDto;
import ci.esatic.presentic.enseignant.entity.Enseignant;

/**
 * Conversion bidirectionnelle entre Enseignant et EnseignantDto.
 */
public class EnseignantTransformer {

    public EnseignantDto toDto(Enseignant entity) {
        if (entity == null) {
            return null;
        }
        return new EnseignantDto(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getLogin(),
                entity.getEmail(),
                entity.getTelephone()
        );
    }

    public Enseignant toEntity(EnseignantDto dto) {
        if (dto == null) {
            return null;
        }
        return new Enseignant(
                dto.getId(),
                dto.getNom(),
                dto.getPrenom(),
                dto.getLogin(),
                null,
                dto.getEmail(),
                dto.getTelephone(),
                false
        );
    }
}
