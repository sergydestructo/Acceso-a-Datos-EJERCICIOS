package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.domain.enums.Language;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la trazabilidad de la sincronización.
 *
 * <p>El DAO de sincronización se encarga de {@code sync_metadata} y de delimitar
 * transacciones. No incluye aún las escrituras de entidades, que se añadirán en pasos
 * posteriores de la Fase 5.</p>
 */
public interface SyncDao {

    /**
     * Busca el estado registrado para un paso y un idioma.
     *
     * @param endpoint paso de sincronización
     * @param language idioma del paso
     * @return estado existente o {@code Optional.empty()}
     */
    Optional<SyncState> findState(Endpoint endpoint, Language language);

    /**
     * Registra que un paso ha comenzado.
     *
     * @param endpoint      paso de sincronización
     * @param language      idioma del paso
     * @param sourceVersion versión de la API consultada
     */
    void markRunning(Endpoint endpoint, Language language, String sourceVersion);

    /**
     * Registra que un paso terminó correctamente.
     *
     * @param endpoint      paso de sincronización
     * @param language      idioma del paso
     * @param sourceVersion versión de la API consultada
     * @param message       detalle del resultado
     */
    void markSuccess(Endpoint endpoint, Language language, String sourceVersion, String message);

    /**
     * Registra que un paso terminó con error.
     *
     * @param endpoint      paso de sincronización
     * @param language      idioma del paso
     * @param sourceVersion versión de la API consultada
     * @param message       detalle del error
     */
    void markFailed(Endpoint endpoint, Language language, String sourceVersion, String message);

    /**
     * Ejecuta una unidad de trabajo en una única transacción.
     *
     * <p>Las llamadas a este DAO realizadas dentro de {@code work} usan la misma conexión
     * transaccional. La transacción se hace rollback si se lanza una excepción y se
     * restaura el modo auto-commit original al terminar.</p>
     *
     * @param work operación a ejecutar
     */
    void runInTransaction(Runnable work);

    /**
     * Indica si un paso ya se sincronizó con éxito en ambos idiomas para una versión.
     *
     * @param endpoint      paso de sincronización
     * @param sourceVersion versión de la API consultada
     * @return {@code true} si ambos idiomas están actualizados
     */
    default boolean isUpToDate(Endpoint endpoint, String sourceVersion) {
        return Arrays.stream(Language.values()).allMatch(language -> findState(endpoint, language)
                .filter(state -> state.status() == SyncStatus.SUCCESS)
                .filter(state -> Objects.equals(state.sourceVersion(), sourceVersion))
                .isPresent());
    }
}
