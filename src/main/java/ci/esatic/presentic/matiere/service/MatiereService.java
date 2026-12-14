package ci.esatic.presentic.matiere.service;

import ci.esatic.presentic.matiere.dto.MatiereDto;
import ci.esatic.presentic.matiere.entity.Matiere;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.matiere.repository.MatiereRepository;
import ci.esatic.presentic.matiere.transformer.MatiereTransformer;

import java.util.List;

/**
 * Règles métier pour la gestion des matières.
 */
public class MatiereService {
    private final MatiereRepository matiereRepository;
    private final MatiereTransformer matiereTransformer;

    public MatiereService(MatiereRepository matiereRepository, MatiereTransformer matiereTransformer) {
        this.matiereRepository = matiereRepository;
        this.matiereTransformer = matiereTransformer;
    }

    public List<MatiereDto> listerTout() {
        return matiereRepository.trouverTous().stream()
                .map(matiereTransformer::toDto)
                .toList();
    }

    public MatiereDto creer(MatiereDto dto) {
        valider(dto);
        String code = dto.getCode().trim().toUpperCase();
        if (matiereRepository.existeCodeActif(code, null)) {
            throw new MetierException("Une matière active porte déjà le code : " + code);
        }
        Matiere matiere = new Matiere(null, code, dto.getLibelle().trim(), false);
        return matiereTransformer.toDto(matiereRepository.enregistrer(matiere));
    }

    public MatiereDto modifier(MatiereDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new MetierException("Matière à modifier introuvable.");
        }
        valider(dto);
        matiereRepository.trouverParId(dto.getId())
                .orElseThrow(() -> new MetierException("Matière introuvable ou supprimée."));

        String code = dto.getCode().trim().toUpperCase();
        if (matiereRepository.existeCodeActif(code, dto.getId())) {
            throw new MetierException("Une autre matière active porte déjà le code : " + code);
        }

        Matiere matiere = new Matiere(dto.getId(), code, dto.getLibelle().trim(), false);
        matiereRepository.modifier(matiere);
        return matiereTransformer.toDto(matiere);
    }

    public void supprimer(Integer id) {
        if (id == null) {
            throw new MetierException("Identifiant de matière manquant.");
        }
        matiereRepository.trouverParId(id)
                .orElseThrow(() -> new MetierException("Matière introuvable ou déjà supprimée."));
        matiereRepository.supprimerLogiquement(id);
    }

    private void valider(MatiereDto dto) {
        if (dto == null) {
            throw new MetierException("Données de la matière manquantes.");
        }
        if (dto.getCode() == null || dto.getCode().isBlank()) {
            throw new MetierException("Le code de la matière est obligatoire.");
        }
        if (dto.getLibelle() == null || dto.getLibelle().isBlank()) {
            throw new MetierException("Le libellé de la matière est obligatoire.");
        }
    }
}
