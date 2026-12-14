package ci.esatic.presentic.affectation.entity;

import ci.esatic.presentic.classe.entity.Classe;
import ci.esatic.presentic.enseignant.entity.Enseignant;
import ci.esatic.presentic.matiere.entity.Matiere;

/**
 * Entité représentant l'affectation d'un enseignant à une matière dans une classe.
 */
public class Affectation {
    private Integer id;
    private Classe classe;
    private Matiere matiere;
    private Enseignant enseignant;
    private boolean isDeleted;

    public Affectation() {
    }

    public Affectation(Integer id, Classe classe, Matiere matiere,
                       Enseignant enseignant, boolean isDeleted) {
        this.id = id;
        this.classe = classe;
        this.matiere = matiere;
        this.enseignant = enseignant;
        this.isDeleted = isDeleted;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Classe getClasse() {
        return classe;
    }

    public void setClasse(Classe classe) {
        this.classe = classe;
    }

    public Matiere getMatiere() {
        return matiere;
    }

    public void setMatiere(Matiere matiere) {
        this.matiere = matiere;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
}
