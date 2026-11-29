package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.domain.enums.Language;
import com.gestorarmadurasmh.sync.model.ArmorPieceWrite;
import com.gestorarmadurasmh.sync.model.ArmorSetWrite;
import com.gestorarmadurasmh.sync.model.BonusWrite;
import com.gestorarmadurasmh.sync.model.CharmWrite;
import com.gestorarmadurasmh.sync.model.ItemWrite;
import com.gestorarmadurasmh.sync.model.SkillWrite;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la sincronización.
 *
 * <p>El DAO gestiona {@code sync_metadata}, delimita transacciones y escribe las
 * entidades validadas por los importadores.</p>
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
     * Escribe una habilidad, sus textos y sus rangos.
     *
     * @param skill habilidad validada
     */
    void writeSkill(SkillWrite skill);

    /**
     * Escribe un objeto y sus textos.
     *
     * @param item objeto validado
     */
    void writeItem(ItemWrite item);

    /**
     * Escribe un conjunto de armadura y sus textos.
     *
     * @param armorSet conjunto validado
     */
    void writeArmorSet(ArmorSetWrite armorSet);

    /**
     * Escribe una pieza y reemplaza sus relaciones.
     *
     * @param armorPiece pieza validada
     */
    void writeArmorPiece(ArmorPieceWrite armorPiece);

    /**
     * Escribe un amuleto, sus rangos y las relaciones de cada rango.
     *
     * @param charm amuleto validado
     */
    void writeCharm(CharmWrite charm);

    /**
     * Reemplaza las bonificaciones de un conjunto.
     *
     * @param armorSetId identificador del conjunto
     * @param bonuses    bonificaciones validadas
     */
    void replaceBonuses(int armorSetId, List<BonusWrite> bonuses);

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
