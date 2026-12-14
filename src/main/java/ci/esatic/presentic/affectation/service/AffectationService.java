package ci.esatic.presentic.affectation.service;

import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.classe.dto.ClasseDto;
import ci.esatic.presentic.enseignant.dto.EnseignantDto;
import ci.esatic.presentic.matiere.dto.MatiereDto;
import ci.esatic.presentic.affectation.entity.Affectation;
import ci.esatic.presentic.classe.entity.Classe;
import ci.esatic.presentic.enseignant.entity.Enseignant;
import ci.esatic.presentic.matiere.entity.Matiere;
import ci.esatic.presentic.exception.AffectationExistanteException;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.affectation.repository.AffectationRepository;
import ci.esatic.presentic.classe.repository.ClasseRepository;
import ci.esatic.presentic.enseignant.repository.EnseignantRepository;
import ci.esatic.presentic.matiere.repository.MatiereRepository;
import ci.esatic.presentic.affectation.transformer.AffectationTransformer;
import ci.esatic.presentic.classe.transformer.ClasseTransformer;
import ci.esatic.presentic.enseignant.transformer.EnseignantTransformer;
import ci.esatic.presentic.matiere.transformer.MatiereTransformer;

import java.util.List;

/**
 * Règles métier d'affectation enseignant / matière / classe (unicité classe + matière).
 */
public class AffectationService {
    private final AffectationRepository affectationRepository;
    private final ClasseRepository classeRepository;
    private final MatiereRepository matiereRepository;
    private final EnseignantRepository enseignantRepository;
    private final AffectationTransformer affectationTransformer;
    private final ClasseTransformer classeTransformer;
    private final MatiereTransformer matiereTransformer;
    private final EnseignantTransformer enseignantTransformer;

    public AffectationService(AffectationRepository affectationRepository,
                              ClasseRepository classeRepository,
                              MatiereRepository matiereRepository,
                              EnseignantRepository enseignantRepository,
                              AffectationTransformer affectationTransformer,
                              ClasseTransformer classeTransformer,
                              MatiereTransformer matiereTransformer,
                              EnseignantTransformer enseignantTransformer) {
        this.affectationRepository = affectationRepository;
        this.classeRepository = classeRepository;
        this.matiereRepository = matiereRepository;
        this.enseignantRepository = enseignantRepository;
        this.affectationTransformer = affectationTransformer;
        this.classeTransformer = classeTransformer;
        this.matiereTransformer = matiereTransformer;
        this.enseignantTransformer = enseignantTransformer;
    }

    public List<ClasseDto> listerClasses() {
        return classeRepository.trouverTous().stream()
                .map(classeTransformer::toDto)
                .toList();
    }

    public List<MatiereDto> listerMatieres() {
        return matiereRepository.trouverTous().stream()
                .map(matiereTransformer::toDto)
                .toList();
    }

    public List<EnseignantDto> listerEnseignantsActifs() {
        return enseignantRepository.trouverTous().stream()
                .map(enseignantTransformer::toDto)
                .toList();
    }

    public List<AffectationDto> listerTout() {
        return affectationRepository.trouverTous().stream()
                .map(affectationTransformer::toDto)
                .toList();
    }

    public List<AffectationDto> listerParEnseignant(Integer idEnseignant) {
        if (idEnseignant == null) {
            return List.of();
        }
        return affectationRepository.trouverParEnseignant(idEnseignant).stream()
                .map(affectationTransformer::toDto)
                .toList();
    }

    public AffectationDto affecterEnseignant(Integer idClasse, Integer idMatiere, Integer idEnseignant) {
        if (idClasse == null || idMatiere == null || idEnseignant == null) {
            throw new MetierException("Veuillez sélectionner une classe, une matière et un enseignant.");
        }

        Classe classe = classeRepository.trouverParId(idClasse)
                .orElseThrow(() -> new MetierException("Classe introuvable ou supprimée."));
        Matiere matiere = matiereRepository.trouverParId(idMatiere)
                .orElseThrow(() -> new MetierException("Matière introuvable ou supprimée."));
        Enseignant enseignant = enseignantRepository.trouverParId(idEnseignant)
                .orElseThrow(() -> new MetierException("Enseignant introuvable ou supprimé."));

        if (affectationRepository.existePour(idClasse, idMatiere)) {
            throw new AffectationExistanteException(
                    "Cette matière a déjà un enseignant dans cette classe"
            );
        }

        Affectation affectation = new Affectation(null, classe, matiere, enseignant, false);
        Affectation saved = affectationRepository.enregistrer(affectation);
        return affectationTransformer.toDto(saved);
    }

    public void supprimer(Integer idAffectation) {
        if (idAffectation == null) {
            throw new MetierException("Identifiant d'affectation manquant.");
        }
        affectationRepository.trouverParId(idAffectation)
                .orElseThrow(() -> new MetierException("Affectation introuvable ou déjà supprimée."));
        affectationRepository.supprimerLogiquement(idAffectation);
    }
}
