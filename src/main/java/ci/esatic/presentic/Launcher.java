package ci.esatic.presentic;

/**
 * Point d'entrée principal de l'application (délègue à MainApp pour la compatibilité JavaFX).
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        MainApp.launch(MainApp.class, args);
    }
}
