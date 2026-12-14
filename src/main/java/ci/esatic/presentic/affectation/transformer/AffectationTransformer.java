package ci.esatic.presentic.affectation.transformer;

import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.affectation.entity.Affectation;
import ci.esatic.presentic.classe.entity.Classe;
import ci.esatic.presentic.enseignant.entity.Enseignant;
import ci.esatic.presentic.matiere.entity.Matiere;

/**
 * Conversion entre Affectation et AffectationDto.
 */
public class AffectationTransformer {

    public AffectationDto toDto(Affectation entity) {
        if (entity == null) {
            return null;
        }
        Classe classe = entity.getClasse();
        Matiere matiere = entity.getMatiere();
        Enseignant enseignant = entity.getEnseignant();

        return new AffectationDto(
                entity.getId(),
                classe != null ? classe.getId() : null,
                classe != null ? classe.getCode() : null,
                classe != null ? classe.getLibelle() : null,
                matiere != null ? matiere.getId() : null,
                matiere != null ? matiere.getCode() : null,
                matiere != null ? matiere.getLibelle() : null,
                enseignant != null ? enseignant.getId() : null,
                enseignant != null ? enseignant.getNomComplet() : null
        );
    }
}
