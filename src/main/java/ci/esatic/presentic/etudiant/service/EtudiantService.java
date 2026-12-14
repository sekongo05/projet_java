package ci.esatic.presentic.etudiant.service;

import ci.esatic.presentic.etudiant.dto.EtudiantDto;
import ci.esatic.presentic.classe.entity.Classe;
import ci.esatic.presentic.etudiant.entity.Etudiant;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.classe.repository.ClasseRepository;
import ci.esatic.presentic.etudiant.repository.EtudiantRepository;
import ci.esatic.presentic.etudiant.transformer.EtudiantTransformer;

import java.util.List;

/**
 * Règles métier pour la gestion des étudiants et leur affectation à une classe unique.
 */
public class EtudiantService {
    private final EtudiantRepository etudiantRepository;
    private final ClasseRepository classeRepository;
    private final EtudiantTransformer etudiantTransformer;

    public EtudiantService(EtudiantRepository etudiantRepository,
                           ClasseRepository classeRepository,
                           EtudiantTransformer etudiantTransformer) {
        this.etudiantRepository = etudiantRepository;
        this.classeRepository = classeRepository;
        this.etudiantTransformer = etudiantTransformer;
    }

    public List<EtudiantDto> listerTout() {
        return etudiantRepository.trouverTous().stream()
                .map(etudiantTransformer::toDto)
                .toList();
    }

    public List<EtudiantDto> listerParClasse(Integer idClasse) {
        if (idClasse == null) {
            return listerTout();
        }
        return etudiantRepository.trouverParClasse(idClasse).stream()
                .map(etudiantTransformer::toDto)
                .toList();
    }

    public EtudiantDto creer(EtudiantDto dto) {
        valider(dto);
        Classe classe = classeRepository.trouverParId(dto.getIdClasse())
                .orElseThrow(() -> new MetierException("La classe sélectionnée est introuvable."));

        String matricule = dto.getMatricule().trim().toUpperCase();
        if (etudiantRepository.existeMatriculeActif(matricule, null)) {
            throw new MetierException("Un étudiant actif porte déjà le matricule : " + matricule);
        }

        Etudiant etudiant = new Etudiant(
                null,
                matricule,
                dto.getNom().trim(),
                dto.getPrenom().trim(),
                classe.getId(),
                false
        );
        etudiant.setClasse(classe);
        return etudiantTransformer.toDto(etudiantRepository.enregistrer(etudiant));
    }

    public EtudiantDto modifier(EtudiantDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new MetierException("Étudiant à modifier introuvable.");
        }
        valider(dto);
        etudiantRepository.trouverParId(dto.getId())
                .orElseThrow(() -> new MetierException("Étudiant introuvable ou supprimé."));
        Classe classe = classeRepository.trouverParId(dto.getIdClasse())
                .orElseThrow(() -> new MetierException("La classe sélectionnée est introuvable."));

        String matricule = dto.getMatricule().trim().toUpperCase();
        if (etudiantRepository.existeMatriculeActif(matricule, dto.getId())) {
            throw new MetierException("Un autre étudiant actif porte déjà le matricule : " + matricule);
        }

        Etudiant etudiant = new Etudiant(
                dto.getId(),
                matricule,
                dto.getNom().trim(),
                dto.getPrenom().trim(),
                classe.getId(),
                false
        );
        etudiant.setClasse(classe);
        etudiantRepository.modifier(etudiant);
        return etudiantTransformer.toDto(etudiant);
    }

    public void affecterClasse(Integer idEtudiant, Integer idClasse) {
        if (idEtudiant == null || idClasse == null) {
            throw new MetierException("Veuillez sélectionner un étudiant et une classe.");
        }
        etudiantRepository.trouverParId(idEtudiant)
                .orElseThrow(() -> new MetierException("Étudiant introuvable."));
        classeRepository.trouverParId(idClasse)
                .orElseThrow(() -> new MetierException("Classe introuvable."));
        etudiantRepository.affecterClasse(idEtudiant, idClasse);
    }

    public void supprimer(Integer id) {
        if (id == null) {
            throw new MetierException("Identifiant d'étudiant manquant.");
        }
        etudiantRepository.trouverParId(id)
                .orElseThrow(() -> new MetierException("Étudiant introuvable ou déjà supprimé."));
        etudiantRepository.supprimerLogiquement(id);
    }

    private void valider(EtudiantDto dto) {
        if (dto == null) {
            throw new MetierException("Données de l'étudiant manquantes.");
        }
        if (dto.getMatricule() == null || dto.getMatricule().isBlank()) {
            throw new MetierException("Le matricule est obligatoire.");
        }
        if (dto.getNom() == null || dto.getNom().isBlank()) {
            throw new MetierException("Le nom est obligatoire.");
        }
        if (dto.getPrenom() == null || dto.getPrenom().isBlank()) {
            throw new MetierException("Le prénom est obligatoire.");
        }
        if (dto.getIdClasse() == null) {
            throw new MetierException("La classe de l'étudiant est obligatoire.");
        }
    }
}
