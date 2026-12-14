package ci.esatic.presentic.classe.service;

import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.classe.entity.Classe;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.classe.repository.ClasseRepository;
import ci.esatic.presentic.classe.transformer.ClasseTransformer;

import java.util.List;

/**
 * Règles métier pour la gestion des classes.
 */
public class ClasseService {
    private final ClasseRepository classeRepository;
    private final ClasseTransformer classeTransformer;

    public ClasseService(ClasseRepository classeRepository, ClasseTransformer classeTransformer) {
        this.classeRepository = classeRepository;
        this.classeTransformer = classeTransformer;
    }

    public List<ClasseDto> listerTout() {
        return classeRepository.trouverTous().stream()
                .map(classeTransformer::toDto)
                .toList();
    }

    public ClasseDto creer(ClasseDto dto) {
        valider(dto);
        String code = dto.getCode().trim().toUpperCase();
        if (classeRepository.existeCodeActif(code, null)) {
            throw new MetierException("Une classe active porte déjà le code : " + code);
        }
        Classe classe = new Classe(
                null,
                code,
                dto.getLibelle().trim(),
                dto.getAnneeAcademique().trim(),
                false
        );
        return classeTransformer.toDto(classeRepository.enregistrer(classe));
    }

    public ClasseDto modifier(ClasseDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new MetierException("Classe à modifier introuvable.");
        }
        valider(dto);
        classeRepository.trouverParId(dto.getId())
                .orElseThrow(() -> new MetierException("Classe introuvable ou supprimée."));

        String code = dto.getCode().trim().toUpperCase();
        if (classeRepository.existeCodeActif(code, dto.getId())) {
            throw new MetierException("Une autre classe active porte déjà le code : " + code);
        }

        Classe classe = new Classe(
                dto.getId(),
                code,
                dto.getLibelle().trim(),
                dto.getAnneeAcademique().trim(),
                false
        );
        classeRepository.modifier(classe);
        return classeTransformer.toDto(classe);
    }

    public void supprimer(Integer id) {
        if (id == null) {
            throw new MetierException("Identifiant de classe manquant.");
        }
        classeRepository.trouverParId(id)
                .orElseThrow(() -> new MetierException("Classe introuvable ou déjà supprimée."));
        classeRepository.supprimerLogiquement(id);
    }

    private void valider(ClasseDto dto) {
        if (dto == null) {
            throw new MetierException("Données de la classe manquantes.");
        }
        if (dto.getCode() == null || dto.getCode().isBlank()) {
            throw new MetierException("Le code de la classe est obligatoire.");
        }
        if (dto.getLibelle() == null || dto.getLibelle().isBlank()) {
            throw new MetierException("Le libellé de la classe est obligatoire.");
        }
        if (dto.getAnneeAcademique() == null || dto.getAnneeAcademique().isBlank()) {
            throw new MetierException("L'année académique est obligatoire (ex. 2026-2027).");
        }
    }
}
