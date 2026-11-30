package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.config.DatabaseInitializer;
import com.gestorarmadurasmh.dao.interfaces.ArmorPieceDao;
import com.gestorarmadurasmh.dao.interfaces.ArmorSetDao;
import com.gestorarmadurasmh.dao.interfaces.CharmDao;
import com.gestorarmadurasmh.dao.interfaces.SkillDao;
import com.gestorarmadurasmh.dao.sqlite.SqliteArmorPieceDao;
import com.gestorarmadurasmh.dao.sqlite.SqliteArmorSetDao;
import com.gestorarmadurasmh.dao.sqlite.SqliteCharmDao;
import com.gestorarmadurasmh.dao.sqlite.SqliteSkillDao;
import com.gestorarmadurasmh.service.ArmorCatalogService;
import com.gestorarmadurasmh.service.CharmCatalogService;
import com.gestorarmadurasmh.service.DefaultArmorCatalogService;
import com.gestorarmadurasmh.service.DefaultCharmCatalogService;
import com.gestorarmadurasmh.service.DefaultLanguageContext;
import com.gestorarmadurasmh.service.DefaultReferenceDataService;
import com.gestorarmadurasmh.service.DefaultSyncService;
import com.gestorarmadurasmh.service.LanguageContext;
import com.gestorarmadurasmh.service.ReferenceDataService;
import com.gestorarmadurasmh.service.SyncService;
import com.gestorarmadurasmh.sync.SqliteSyncDao;
import com.gestorarmadurasmh.sync.SyncCoordinator;
import com.gestorarmadurasmh.sync.SyncDao;
import com.gestorarmadurasmh.api.client.MhApiClient;
import com.gestorarmadurasmh.config.DatabaseConnectionProvider;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Punto de composición de la aplicación: crea y conecta infraestructura, DAOs y servicios.
 */
public final class AppBootstrap {

    private final DatabaseInitializer databaseInitializer;
    private final LanguageContext languageContext;
    private final ArmorCatalogService armorCatalogService;
    private final CharmCatalogService charmCatalogService;
    private final ReferenceDataService referenceDataService;
    private final SyncService syncService;

    /**
     * Crea el grafo de dependencias para la base de datos indicada.
     *
     * @param databasePath ruta del fichero SQLite
     */
    public AppBootstrap(Path databasePath) {
        Objects.requireNonNull(databasePath, "databasePath");
        DatabaseConnectionProvider connectionProvider = new DatabaseConnectionProvider(databasePath);
        this.databaseInitializer = new DatabaseInitializer(connectionProvider);

        ArmorPieceDao armorPieceDao = new SqliteArmorPieceDao(connectionProvider);
        ArmorSetDao armorSetDao = new SqliteArmorSetDao(connectionProvider, armorPieceDao);
        CharmDao charmDao = new SqliteCharmDao(connectionProvider);
        SkillDao skillDao = new SqliteSkillDao(connectionProvider);
        SyncDao syncDao = new SqliteSyncDao(connectionProvider);

        this.languageContext = new DefaultLanguageContext();
        this.armorCatalogService = new DefaultArmorCatalogService(armorSetDao, armorPieceDao, languageContext);
        this.charmCatalogService = new DefaultCharmCatalogService(charmDao, languageContext);
        this.referenceDataService = new DefaultReferenceDataService(skillDao, languageContext);

        MhApiClient apiClient = new MhApiClient();
        this.syncService = new DefaultSyncService(force -> new SyncCoordinator(apiClient, syncDao, force));
    }

    /**
     * Crea el esquema SQLite si todavía no existe.
     */
    public void initializeDatabase() {
        databaseInitializer.initialize();
    }

    /**
     * @return contexto de idioma compartido por los servicios de consulta
     */
    public LanguageContext getLanguageContext() {
        return languageContext;
    }

    /**
     * @return servicios de consulta de armaduras
     */
    public ArmorCatalogService getArmorCatalogService() {
        return armorCatalogService;
    }

    /**
     * @return servicios de consulta de amuletos
     */
    public CharmCatalogService getCharmCatalogService() {
        return charmCatalogService;
    }

    /**
     * @return datos de referencia para selectores
     */
    public ReferenceDataService getReferenceDataService() {
        return referenceDataService;
    }

    /**
     * @return servicio de sincronización
     */
    public SyncService getSyncService() {
        return syncService;
    }
}
