package ci.esatic.presentic.enseignant.service;

import ci.esatic.presentic.enseignant.dto.EnseignantDto;
import ci.esatic.presentic.enseignant.entity.Enseignant;
import ci.esatic.presentic.exception.MetierException;
import ci.esatic.presentic.enseignant.repository.EnseignantRepository;
import ci.esatic.presentic.auth.repository.UtilisateurRepository;
import ci.esatic.presentic.enseignant.transformer.EnseignantTransformer;
import ci.esatic.presentic.util.PasswordHasher;

import java.util.List;

/**
 * Règles métier pour la gestion des enseignants (hachage BCrypt, unicité login, soft delete).
 */
public class EnseignantService {
    private static final int MIN_PASSWORD_LENGTH = 6;

    private final EnseignantRepository enseignantRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EnseignantTransformer enseignantTransformer;

    public EnseignantService(EnseignantRepository enseignantRepository,
                             UtilisateurRepository utilisateurRepository,
                             EnseignantTransformer enseignantTransformer) {
        this.enseignantRepository = enseignantRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.enseignantTransformer = enseignantTransformer;
    }

    public List<EnseignantDto> listerTout() {
        return enseignantRepository.trouverTous().stream()
                .map(enseignantTransformer::toDto)
                .toList();
    }

    public EnseignantDto creer(EnseignantDto dto, String motDePasseEnClair) {
        valider(dto);
        if (motDePasseEnClair == null || motDePasseEnClair.length() < MIN_PASSWORD_LENGTH) {
            throw new MetierException("Le mot de passe initial doit contenir au moins 6 caractères.");
        }
        String login = dto.getLogin().trim();
        if (utilisateurRepository.existeLoginActif(login, null)) {
            throw new MetierException("Cet identifiant est déjà utilisé : " + login);
        }

        Enseignant enseignant = new Enseignant(
                null,
                dto.getNom().trim(),
                dto.getPrenom().trim(),
                login,
                PasswordHasher.hacher(motDePasseEnClair),
                dto.getEmail() == null ? null : dto.getEmail().trim(),
                dto.getTelephone() == null ? null : dto.getTelephone().trim(),
                false
        );
        return enseignantTransformer.toDto(enseignantRepository.enregistrer(enseignant));
    }

    public EnseignantDto modifier(EnseignantDto dto, String nouveauMotDePasse) {
        if (dto == null || dto.getId() == null) {
            throw new MetierException("Enseignant à modifier introuvable.");
        }
        valider(dto);
        enseignantRepository.trouverParId(dto.getId())
                .orElseThrow(() -> new MetierException("Enseignant introuvable ou supprimé."));

        String login = dto.getLogin().trim();
        if (utilisateurRepository.existeLoginActif(login, dto.getId())) {
            throw new MetierException("Un autre utilisateur actif utilise déjà l'identifiant : " + login);
        }

        Enseignant enseignant = new Enseignant(
                dto.getId(),
                dto.getNom().trim(),
                dto.getPrenom().trim(),
                login,
                null,
                dto.getEmail() == null ? null : dto.getEmail().trim(),
                dto.getTelephone() == null ? null : dto.getTelephone().trim(),
                false
        );
        enseignantRepository.modifier(enseignant);

        if (nouveauMotDePasse != null && !nouveauMotDePasse.isBlank()) {
            if (nouveauMotDePasse.length() < MIN_PASSWORD_LENGTH) {
                throw new MetierException("Le nouveau mot de passe doit contenir au moins 6 caractères.");
            }
            enseignantRepository.modifierMotDePasse(dto.getId(), PasswordHasher.hacher(nouveauMotDePasse));
        }

        return enseignantTransformer.toDto(enseignant);
    }

    public void supprimer(Integer id) {
        if (id == null) {
            throw new MetierException("Identifiant d'enseignant manquant.");
        }
        enseignantRepository.trouverParId(id)
                .orElseThrow(() -> new MetierException("Enseignant introuvable ou déjà supprimé."));
        enseignantRepository.supprimerLogiquement(id);
    }

    private void valider(EnseignantDto dto) {
        if (dto == null) {
            throw new MetierException("Données de l'enseignant manquantes.");
        }
        if (dto.getNom() == null || dto.getNom().isBlank()) {
            throw new MetierException("Le nom de l'enseignant est obligatoire.");
        }
        if (dto.getPrenom() == null || dto.getPrenom().isBlank()) {
            throw new MetierException("Le prénom de l'enseignant est obligatoire.");
        }
        if (dto.getLogin() == null || dto.getLogin().isBlank()) {
            throw new MetierException("L'identifiant (login) est obligatoire.");
        }
    }
}
