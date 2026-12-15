package ci.esatic.presentic.appel.service;

import ci.esatic.presentic.affectation.dto.AffectationDto;
import ci.esatic.presentic.affectation.entity.Affectation;
import ci.esatic.presentic.affectation.repository.AffectationRepository;
import ci.esatic.presentic.affectation.transformer.AffectationTransformer;
import ci.esatic.presentic.appel.dto.FicheAppelDto;
import ci.esatic.presentic.appel.dto.FicheAppelResumeDto;
import ci.esatic.presentic.appel.dto.LigneAppelDto;
import ci.esatic.presentic.appel.entity.FicheAppel;
import ci.esatic.presentic.appel.entity.LignePresence;
import ci.esatic.presentic.appel.repository.FicheAppelRepository;
import ci.esatic.presentic.appel.transformer.FicheAppelTransformer;
import ci.esatic.presentic.auth.dto.UtilisateurDto;
import ci.esatic.presentic.enums.Role;
import ci.esatic.presentic.enums.StatutPresence;
import ci.esatic.presentic.etudiant.entity.Etudiant;
import ci.esatic.presentic.etudiant.repository.EtudiantRepository;
import ci.esatic.presentic.exception.AccesRefuseException;
import ci.esatic.presentic.exception.MetierException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Règles métier des appels (contrôle d'accès enseignant, snapshot figé, historique).
 */
public class AppelService {
    private final AffectationRepository affectationRepository;
    private final EtudiantRepository etudiantRepository;
    private final FicheAppelRepository ficheAppelRepository;
    private final AffectationTransformer affectationTransformer;
    private final FicheAppelTransformer ficheAppelTransformer;

    public AppelService(AffectationRepository affectationRepository,
                        EtudiantRepository etudiantRepository,
                        FicheAppelRepository ficheAppelRepository,
                        AffectationTransformer affectationTransformer,
                        FicheAppelTransformer ficheAppelTransformer) {
        this.affectationRepository = affectationRepository;
        this.etudiantRepository = etudiantRepository;
        this.ficheAppelRepository = ficheAppelRepository;
        this.affectationTransformer = affectationTransformer;
        this.ficheAppelTransformer = ficheAppelTransformer;
    }

    public List<AffectationDto> listerAffectations(UtilisateurDto enseignantConnecte) {
        verifierUtilisateur(enseignantConnecte);
        return affectationRepository.trouverParEnseignant(enseignantConnecte.getId()).stream()
                .map(affectationTransformer::toDto)
                .toList();
    }

    public List<LigneAppelDto> listerEtudiantsPourAppel(Integer idAffectation,
                                                        UtilisateurDto enseignantConnecte) {
        Affectation affectation = verifierAcces(idAffectation, enseignantConnecte);
        return etudiantRepository.trouverParClasse(affectation.getClasse().getId()).stream()
                .map(e -> new LigneAppelDto(
                        e.getId(),
                        e.getMatricule(),
                        e.getNom(),
                        e.getPrenom(),
                        false
                ))
                .toList();
    }

    public FicheAppelDto enregistrerAppel(Integer idAffectation,
                                          List<Integer> idsPresents,
                                          UtilisateurDto enseignantConnecte) {
        return enregistrerAppel(idAffectation, idsPresents, null, enseignantConnecte);
    }

    public FicheAppelDto enregistrerAppel(Integer idAffectation,
                                          List<Integer> idsPresents,
                                          String creneauHoraire,
                                          UtilisateurDto enseignantConnecte) {
        Affectation affectation = verifierAcces(idAffectation, enseignantConnecte);
        List<Etudiant> etudiants = etudiantRepository.trouverParClasse(affectation.getClasse().getId());
        if (etudiants.isEmpty()) {
            throw new MetierException("Aucun étudiant actif n'est inscrit dans cette classe.");
        }

        Set<Integer> presents = idsPresents == null ? Set.of() : new HashSet<>(idsPresents);
        String creneau = creneauHoraire == null || creneauHoraire.isBlank() ? null : creneauHoraire.trim();

        FicheAppel fiche = new FicheAppel(
                null,
                LocalDateTime.now(),
                enseignantConnecte.getId(),
                affectation.getClasse().getId(),
                affectation.getMatiere().getId(),
                affectation.getEnseignant().getNomComplet(),
                affectation.getClasse().getLibelle(),
                affectation.getMatiere().getLibelle(),
                creneau,
                false
        );

        for (Etudiant etudiant : etudiants) {
            StatutPresence statut = presents.contains(etudiant.getId())
                    ? StatutPresence.PRESENT
                    : StatutPresence.ABSENT;
            fiche.ajouterLigne(new LignePresence(
                    null,
                    null,
                    etudiant.getMatricule(),
                    etudiant.getNom(),
                    etudiant.getPrenom(),
                    statut,
                    false
            ));
        }

        FicheAppel saved = ficheAppelRepository.enregistrer(fiche);
        return ficheAppelTransformer.toDto(saved);
    }

    public List<FicheAppelResumeDto> listerHistorique(UtilisateurDto utilisateurConnecte) {
        verifierUtilisateur(utilisateurConnecte);
        List<FicheAppel> fiches = utilisateurConnecte.getRole() == Role.ADMINISTRATEUR
                ? ficheAppelRepository.trouverToutes()
                : ficheAppelRepository.trouverParEnseignant(utilisateurConnecte.getId());
        return fiches.stream()
                .map(ficheAppelTransformer::toResumeDto)
                .toList();
    }

    public FicheAppelDto consulterFiche(Integer idFiche, UtilisateurDto enseignantConnecte) {
        verifierUtilisateur(enseignantConnecte);
        if (idFiche == null) {
            throw new MetierException("Identifiant de fiche manquant.");
        }
        FicheAppel fiche = ficheAppelRepository.trouverParId(idFiche)
                .orElseThrow(() -> new MetierException("Fiche d'appel introuvable."));
        if (!fiche.getIdEnseignant().equals(enseignantConnecte.getId())) {
            throw new AccesRefuseException("Accès refusé à cette fiche d'appel.");
        }
        return ficheAppelTransformer.toDto(fiche);
    }

    private Affectation verifierAcces(Integer idAffectation, UtilisateurDto enseignantConnecte) {
        verifierUtilisateur(enseignantConnecte);
        if (idAffectation == null) {
            throw new MetierException("Veuillez sélectionner une classe et une matière.");
        }
        Affectation affectation = affectationRepository.trouverParId(idAffectation)
                .orElseThrow(() -> new AccesRefuseException("Accès non autorisé : affectation introuvable."));
        if (affectation.getEnseignant() == null
                || !affectation.getEnseignant().getId().equals(enseignantConnecte.getId())) {
            throw new AccesRefuseException("Accès non autorisé à ce cours.");
        }
        return affectation;
    }

    private void verifierUtilisateur(UtilisateurDto enseignantConnecte) {
        if (enseignantConnecte == null || enseignantConnecte.getId() == null) {
            throw new AccesRefuseException("Session expirée : veuillez vous reconnecter.");
        }
    }
}
