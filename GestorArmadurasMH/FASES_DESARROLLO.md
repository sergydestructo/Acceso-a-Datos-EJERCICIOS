# GestorArmadurasMH - Fases de desarrollo

## Resumen
- Proyecto: Gestor de Armaduras de Monster Hunter Wilds
- Stack: Java 21, Maven, Swing, SQLite, Gson, SQLite JDBC
- API fuente: https://wilds.mhdb.io/ (documentación: https://docs.wilds.mhdb.io/)
- Idiomas soportados: español (`es`) e inglés (`en`)

## Fases realizadas

### Fase 1 - Base del proyecto Maven
- **Estado**: Completada
- **Proceso**:
  - Ajuste de `pom.xml` a Java 21 (`maven.compiler.source/target`).
  - Adición de dependencia Gson (`com.google.code.gson:gson:2.15.0`) para el parseo JSON de la API.
  - Verificación de compilación y commit/push del cambio.

### Fase 2 - Esquema SQLite inicial
- **Estado**: Completada
- **Proceso**:
  - Creación de `src/main/resources/db/schema.sql`.
  - Diseño canónico + i18n (`*_i18n`) con `lang IN ('es','en')`.
  - Tablas base: `skill`, `skill_rank`, `item`, `armor_set`, `armor_piece`, `charm`, `charm_rank`.
  - Tablas de relación: bonus set/grupo con umbrales explícitos, slots, skills, materiales de crafteo.
  - `sync_metadata` para trazabilidad de sincronización.
  - PK basada en `id` de API; `game_id` donde la API lo expone; sin `game_id` en `armor_piece`.
  - Validación de carga del esquema en SQLite (20 tablas creadas).

### Fase 3 - Dominio y contratos DAO
- **Estado**: Completada
- **Proceso**:
  - Creación de paquetes base (`config`, `domain.enums/model`, `dao.interfaces/sqlite/exception`, `api.dto/client`, `sync`, `ui`).
  - Enums: `ArmorKind`, `Rank`, `SkillKind`, `BonusKind`, `Language`.
  - Modelos de dominio: `Skill`, `SkillRank`, `Item`, `CraftingMaterial`, `ArmorSet`, `ArmorSetBonus`, `ArmorPiece`, `ResistanceType`, `Charm`, `CharmRank`.
  - Excepción propia `DaoException` (unchecked) para aislar JDBC.
  - Interfaces DAO: `SkillDao`, `ItemDao`, `ArmorSetDao`, `ArmorPieceDao`, `CharmDao`.

### Fase 4 - Infra JDBC/SQLite y DAOs de lectura
- **Estado**: Completada
- **Proceso**:
  - Adición de `org.xerial:sqlite-jdbc:3.54.1.0` al `pom.xml`.
  - `DatabaseConnectionProvider`: apertura de conexión SQLite en ruta configurable, `PRAGMA foreign_keys = ON`, errores como `DaoException`.
  - `DatabaseInitializer`: método explícito `initialize()`; si falta alguna tabla requerida, recrea el esquema desde `schema.sql`.
  - Implementaciones SQLite de lectura: `SqliteSkillDao`, `SqliteItemDao`, `SqliteArmorSetDao`, `SqliteArmorPieceDao`, `SqliteCharmDao`.
  - Uso de `PreparedStatement` y try-with-resources.
  - Verificación T4.5: `mvn clean compile` OK; smoke test temporal confirmó inicialización y creación de 20 tablas.

### Fase 5 - Sincronización API -> SQLite
- **Estado**: Completada
- **Proceso**:
  - Creación de DTOs Gson para `/skills`, `/items`, `/armor/sets`, `/armor`, `/charms` y `/version`, con paginación `limit/offset` en `MhApiClient`.
  - Implementación de `SyncDao`/`SqliteSyncDao` para trazabilidad en `sync_metadata`, transacciones y escrituras canónicas/i18n.
  - Implementación de modelos de escritura, `SyncValidator` y seis importadores: skills, items, armor sets base, armor pieces, charms y bonificaciones.
  - Implementación de `SyncCoordinator`: orden por dependencias, detención ante el primer fallo, `sourceVersion` desde `/version` y estados `running`/`success`/`failed` por endpoint e idioma.
  - Upsert por `id` de API con `ON CONFLICT DO UPDATE`; relaciones de slots, skills y materiales mediante borrado/reinserción por agregado.
  - Verificación: `mvn clean compile` OK (71 fuentes); commits `4fd7a49`, `8a3325f` y `385949e`.
- **Decisiones adoptadas**:
  - La API no provoca borrados en la BD local; los elementos eliminados en la API se conservan.
  - Sincronización completa manual, con omisión de pasos ya correctos para la misma versión y opción de forzar reimportación.
  - Transacción por endpoint con ambas localizaciones; rollback total y registro de `failed` ante cualquier error.
  - Idioma en la ruta (`/es`, `/en`) y validación de consistencia estructural entre localizaciones.
  - Nombres obligatorios con fallback al inglés; descripciones no se importan.
  - `skill_rank` se actualiza sin borrar por las FK restrictivas; `armor_set` base y bonificaciones se importan por separado, y las piezas se toman de `/armor`.

## Fases pendientes

### Fase 6 - Casos de uso y servicios
- **Estado**: Completada
- **Proceso**:
  - Creación de capa `service` con contratos por capacidad: `ArmorCatalogService`, `CharmCatalogService`, `ReferenceDataService`, `SyncService` y `LanguageContext`.
  - Implementaciones `Default*Service` con mapeo a DTOs de servicio y captura de `DaoException`/`SyncException` como `ServiceException` (mensaje apto para UI + causa técnica).
  - DTOs Java 21 `record` en `service.dto`: resúmenes, detalles, vistas de skills/materiales/bonificaciones y `SyncResult` desacoplado de `sync.SyncReport`.
  - `LanguageContext`/`DefaultLanguageContext` para idioma activo (`es/en`), usado por los servicios en consultas.
  - Añadidas proyecciones ligeras en `dao.projection` y métodos DAO específicos para evitar grafos completos en listados: resúmenes de sets, resúmenes de piezas por set/skill, resúmenes de charms y búsqueda de charms por skill, opciones de skill.
  - `SyncService` ejecuta sincronización vía `SyncCoordinatorFactory` y devuelve `SyncResult`; la ejecución en background queda para la UI (Fase 7).
- **Decisiones adoptadas**:
  - DTOs híbridos: resúmenes ligeros para listados/búsquedas y DTOs de detalle por caso de uso; dominio no expuesto a UI.
  - Carga directa a SQLite por consulta, sin caché en memoria; datos cambian solo en sync explícita.
  - Servicios por capacidad, no espejo de DAO.
  - Búsqueda por habilidad soportada en piezas y charms; no hay búsqueda por material (los materiales se muestran en detalle).
  - `CharmSummary.displayName` usa el rango con mayor `level`, desempate `id DESC`.

### Fase 7 - Interfaz Swing
- **Estado**: Pendiente
- **Implementación pendiente**:
  - Ventana principal y navegación por secciones (Sets, Piezas, Charms, Skills, Materiales/Sync).
  - Selector de idioma `es/en`.
  - Vistas de detalle: pieza con defensa, resistencias, slots, skills y materiales; set con bonus y piezas.
  - Filtros/búsqueda y manejo de estados vacíos/cargando/error.
  - Acción explícita de inicializar BD y sincronizar datos.
- **Decisiones de diseño pendientes**:
  - Estructura UI: MVC simple, MVP, o separación por panels/controladores.
  - Componentes Swing a usar (`JTable`, `JList`, `CardLayout`, etc.) según complejidad.
  - UX para sincronización (progreso, bloqueo, hilo en background con `SwingWorker`).
  - Empaquetado/ejecución: run desde IDE, Maven exec/plugin, o JAR ejecutable.

### Fase 8 - Pruebas, calidad y documentación
- **Estado**: Pendiente
- **Implementación pendiente**:
  - Pruebas de integración DAO con SQLite temporal.
  - Pruebas de importación: conteos API vs BD y muestreo de relaciones.
  - Validar constraints/FKs y comportamiento ante datos incompletos.
  - Ejecutar comandos de verificación Maven disponibles (`test/verify`) y revisar warnings relevantes.
  - Actualizar `GestorArmadurasMH/CONTEXT.md` con decisiones técnicas y estado real.
- **Decisiones de diseño pendientes**:
  - Framework de tests (JUnit 5 recomendado; requiere dependencia y aprobación).
  - Cobertura mínima objetivo y casos críticos.
  - Estrategia para tests que dependen de la API externa: fixtures locales, mocks o smoke tests controlados.
  - Convención de logging y mensajes de error para depuración.

## Notas de control
- No se realizan cambios de Git sin autorización explícita del usuario.
- No se añaden dependencias sin justificación y aprobación.
- Decorations quedan fuera del alcance actual; el diseño debe permitir incorporarlas más adelante.
