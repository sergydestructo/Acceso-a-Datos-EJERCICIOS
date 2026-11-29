package com.gestorarmadurasmh.sync;

import java.util.List;

/**
 * Importador de un agregado de la API hacia la base de datos.
 *
 * @param <T> tipo de DTO de la API
 */
public interface SyncImporter<T> {

    /**
     * Devuelve el paso de sincronización al que corresponde este importador.
     *
     * @return endpoint asociado
     */
    Endpoint endpoint();

    /**
     * Valida y escribe todas las entidades del agregado.
     *
     * @param en   entidades en inglés
     * @param es   entidades en español
     * @param dao  DAO de escritura
     */
    void importAll(List<T> en, List<T> es, SyncDao dao);
}
