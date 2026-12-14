package ci.esatic.presentic.etudiant.transformer;

import ci.esatic.presentic.etudiant.dto.EtudiantDto;
import ci.esatic.presentic.classe.entity.Classe;
import ci.esatic.presentic.etudiant.entity.Etudiant;

/**
 * Conversion bidirectionnelle entre Etudiant et EtudiantDto.
 */
public class EtudiantTransformer {

    public EtudiantDto toDto(Etudiant entity) {
        if (entity == null) {
            return null;
        }
        Classe classe = entity.getClasse();
        return new EtudiantDto(
                entity.getId(),
                entity.getMatricule(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getIdClasse(),
                classe != null ? classe.getCode() : null,
                classe != null ? classe.getLibelle() : null
        );
    }

    public Etudiant toEntity(EtudiantDto dto) {
        if (dto == null) {
            return null;
        }
        return new Etudiant(
                dto.getId(),
                dto.getMatricule(),
                dto.getNom(),
                dto.getPrenom(),
                dto.getIdClasse(),
                false
        );
    }
}
