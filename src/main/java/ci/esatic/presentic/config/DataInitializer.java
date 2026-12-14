package ci.esatic.presentic.config;

/**
 * Initialise un jeu de données de démonstration lorsque la base est vide.
 */
public class DataInitializer {
    private final Database database;

    public DataInitializer(Database database) {
        this.database = database;
    }

    public void initialiserSiVide() {
        // TODO [LEAD] Vérifier si la table utilisateur est vide et insérer le jeu de données initial
        // (1 admin, 2 enseignants, 2 classes, 4 matières, ~10 étudiants, affectations, 1 fiche exemple)
    }
}
