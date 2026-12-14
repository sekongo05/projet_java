package ci.esatic.presentic.classe.transformer;

import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.classe.entity.Classe;

/**
 * Conversion bidirectionnelle entre Classe et ClasseDto.
 */
public class ClasseTransformer {

    public ClasseDto toDto(Classe entity) {
        if (entity == null) {
            return null;
        }
        return new ClasseDto(
                entity.getId(),
                entity.getCode(),
                entity.getLibelle(),
                entity.getAnneeAcademique()
        );
    }

    public Classe toEntity(ClasseDto dto) {
        if (dto == null) {
            return null;
        }
        return new Classe(
                dto.getId(),
                dto.getCode(),
                dto.getLibelle(),
                dto.getAnneeAcademique(),
                false
        );
    }
}
