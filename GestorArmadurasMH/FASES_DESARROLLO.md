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
- **Estado**: Completada
- **Proceso**:
  - `Main`/`AppBootstrap`: composition root que inicializa SQLite y conecta DAOs, servicios y `LanguageContext`.
  - `MainFrame` con `JTabbedPane`: Conjuntos, Piezas, Amuletos y Sincronización; selector es/en y barra de estado.
  - MVP ligero: los paneles implementan contratos de vista (`ArmorSetView`, `ArmorPieceView`, `CharmView`, `SyncView`) y los presenters ejecutan los casos de uso.
  - `TableModel` tipados para los listados; paneles de detalle con defensa, resistencias, ranuras, habilidades, materiales, bonificaciones y rangos de amuleto.
  - Búsqueda por habilidad en piezas y amuletos; seleccionar una pieza desde el detalle de un conjunto abre su ficha en la pestaña Piezas.
  - `SyncPanel` con `SwingWorker`, barra indeterminada, bloqueo de reentradas e informe final de `SyncResult`.
  - Sin dependencias nuevas: solo Swing del JDK; ejecución desde IDE.
- **Decisiones adoptadas**:
  - Consultas síncronas en el EDT para los listados locales; la única operación larga en segundo plano es la sincronización.
  - No se añadió `listArmorPieces()`: las piezas se consultan por habilidad o desde el detalle del conjunto.
  - Etiquetas de interfaz en español; el selector de idioma cambia los datos localizados de los DTOs.
  - Empaquetado ejecutable pospuesto: requeriría modificar `pom.xml` con aprobación explícita.

### Fase 8 - Pruebas, calidad y documentación
- **Estado**: Completada.
- **Proceso**:
  - Adición de `org.junit.jupiter:junit-jupiter:5.11.4` (scope `test`) y `maven-surefire-plugin:3.5.4` al `pom.xml`, con aprobación explícita del usuario.
  - Creación de 7 clases de test y 4 fixtures JSON en `src/test`: validaciones puras, importadores, esquema/FK, DAOs SQLite, cliente HTTP y coordinador de sincronización.
  - `SyncDao` falso para tests unitarios y de orquestación; `HttpServer` local para simular `/version`, paginación y errores HTTP sin depender de la API externa.
  - Bases SQLite temporales con `@TempDir` en lugar de bases en memoria, para que todas las conexiones vean el mismo archivo.
  - Verificación de casos críticos: 20 tablas, `PRAGMA foreign_keys`, inicialización idempotente, upsert, reemplazo de relaciones, rollback transaccional, i18n es/en, fallback del nombre de habilidad, paginación `limit/offset`, omisión por versión, `force` y parada en el primer fallo.
- **Decisiones adoptadas**:
  - Los tests no consultan la API real: los conteos API vs BD se contrastan con fixtures locales y el smoke contra la API queda como comprobación manual fuera de `mvn test`.
  - No se han creado interfaces de producción adicionales: `MhApiClient` ya admite `HttpClient` inyectable y `SyncDao` ya es una interfaz.
  - Convención de tests: `@DisplayName` en español, aserciones con mensaje descriptivo y sin impresiones por consola.
  - No se fija cobertura mínima ni se añade plugin de cobertura; se priorizan los casos críticos anteriores sobre un porcentaje arbitrario.
- **Verificación**: `mvn test` → BUILD SUCCESS; 32 tests ejecutados, 0 fallos, 0 errores, 0 omitidos.
  - Actualización de `CONTEXT.md` con el estado y las decisiones técnicas estables (sección 10), previo acuerdo de la propuesta.
- **Avisos no bloqueantes detectados**: compilación con JDK 25 usando `-source/-target 21` (Maven sugiere `--release 21`) y aviso de acceso nativo de SQLite JDBC (sugiere `--enable-native-access=ALL-UNNAMED`). No se han cambiado las opciones del build por requerir aprobación adicional.

## Correcciones tras pruebas manuales

- **Origen**: ejecución y prueba real de la aplicación desde IntelliJ realizada por una persona (el usuario), no por el agente. El agente solo analizó los síntomas y aplicó los cambios autorizados.
- **Estado**: Aplicadas y verificadas con `mvn clean compile` y con la prueba funcional del usuario.

### Corrección 1 - Proyecto no importado como Maven en IntelliJ
- **Síntoma detectado por el humano**: errores de paquetes y símbolos no encontrados al ejecutar desde el IDE.
- **Causa**: IntelliJ tenía abierta la carpeta sin importar `pom.xml`, por lo que `src/main/java` no era *Sources Root* y faltaban Gson y SQLite JDBC en el classpath.
- **Acción**: recargar el proyecto Maven desde `pom.xml` y reconstruir. No hizo falta modificar código ni dependencias.

### Corrección 2 - Datos no visibles tras la primera sincronización
- **Síntoma detectado por el humano**: después de sincronizar manualmente, los listados seguían vacíos hasta cambiar de idioma o reiniciar la aplicación.
- **Causa**: `MainFrame` recargaba solo la pestaña activa y lo hacía antes de sincronizar; `SyncPresenter` no notificaba el fin de la sincronización a los catálogos.
- **Acción**: añadir `reloadCatalogs()` para Sets, Piezas y Amuletos; invocarlo al arrancar, al cambiar idioma y mediante un callback al completar una sincronización correcta.

### Corrección 3 - Sincronización inicial no automática
- **Síntoma detectado por el humano**: una instalación nueva no podía funcionar sin sincronizar manualmente primero.
- **Decisión del humano**: preguntar al usuario en el arranque, en lugar de sincronizar siempre o nunca.
- **Acción**: si `ReferenceDataService.listSkills()` está vacío, mostrar un diálogo; al aceptar, seleccionar la pestaña Sincronización y ejecutar `synchronize(false)`. Si se rechaza, se informa en la barra de estado cómo hacerlo después.

### Corrección 4 - Imports en rojo tras la corrección del IDE
- **Síntoma detectado por el humano**: IntelliJ seguía marcando imports de `MhApiClient` como inexistentes.
- **Causa**: marcadores obsoletos del índice del IDE; `javac` y `mvn clean compile` los resolvían correctamente. La ruta correcta es `api/client/MhApiClient.java`, no `api/dto/MhApiClient.java`.
- **Acción**: recargar/reconstruir el proyecto y, si persiste, invalidar cachés de IntelliJ. Sin cambios en el código.

### Corrección 5 - Celdas editables en el detalle
- **Síntoma detectado por el humano**: las tablas de detalle permitían escribir en sus celdas.
- **Causa**: usaban `DefaultTableModel`, cuyo `isCellEditable` devuelve `true` por defecto; los listados ya usaban `AbstractTableModel`.
- **Acción**: crear `ReadOnlyTableModel` y usarlo en bonificaciones, piezas, habilidades, materiales y rangos de amuleto.

### Corrección 6 - Nombre vacío en habilidades que no son de set
- **Síntoma detectado por el humano**: `arkvulcan mail a` tiene cuatro habilidades, dos de set y dos normales; estas últimas no mostraban nombre ni en español ni en inglés.
- **Causa**: `SkillRankDto.name` solo existe en bonificaciones de set/grupo; el importador guarda `null` en `skill_rank_i18n` y las consultas seleccionaban únicamente ese campo.
- **Acción**: aplicar `COALESCE(NULLIF(sri.name, ''), si.name)` con JOIN a `skill_i18n` en `SqliteArmorPieceDao`, `SqliteCharmDao` y `SqliteSkillDao`. Sin cambios de esquema ni resincronización.
- **Resultado**: las habilidades normales muestran el nombre de la habilidad padre y las de set conservan el nombre de su rango.

## Fases pendientes

### Decisiones de calidad aún no cerradas
- Cobertura mínima objetivo (no se ha añadido plugin de cobertura).
- Convención de logging y mensajes de error para depuración.

### Empaquetado para ejecución sin IDE (pendiente)
- **Estado**: Pendiente; pospuesto por decisión del usuario tras una consulta informativa.
- **Motivo**: permitir comprobar la aplicación en un equipo sin IntelliJ ni Maven.
- **Trabajo previsto**:
  - Añadir `maven-shade-plugin` y `Main-Class` en `pom.xml` para generar un JAR con Gson y SQLite JDBC incluidos.
  - Verificar `mvn package` y `java -jar target/GestorArmadurasMH-1.0-SNAPSHOT.jar` con Java 21.
  - Recordar que `GestorArmadurasMH.sqlite` se resuelve respecto al directorio de ejecución: copiarlo junto al JAR o dejar que la aplicación ofrezca la sincronización inicial.
- **Alternativa futura**: `jpackage`/`jlink` para obtener un ejecutable con el runtime embebido y no depender del JRE.
- **Restricción**: cualquier cambio en `pom.xml` requiere aprobación explícita.

## Notas de control
- No se realizan cambios de Git sin autorización explícita del usuario.
- No se añaden dependencias sin justificación y aprobación.
- Decorations quedan fuera del alcance actual; el diseño debe permitir incorporarlas más adelante.
