package ci.esatic.presentic.config;

/**
 * Conteneur d'injection de dépendances manuel : instancie et câble toutes les couches.
 *
 * <p>TODO [LEAD] Câbler les repositories, transformers, exportateurs, services et controllers
 * au fur et à mesure de l'implémentation par le binôme.</p>
 */
public class AppContext {
    private final AppConfig appConfig;
    private final Database database;
    private final DataInitializer dataInitializer;

    public AppContext() {
        this(new AppConfig());
    }

    public AppContext(AppConfig appConfig) {
        this.appConfig = appConfig;
        this.database = new Database(appConfig);
        this.dataInitializer = new DataInitializer(database);
    }

    public AppConfig getAppConfig() {
        return appConfig;
    }

    public Database getDatabase() {
        return database;
    }

    public DataInitializer getDataInitializer() {
        return dataInitializer;
    }
}
