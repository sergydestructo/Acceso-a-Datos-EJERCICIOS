package com.gestorarmadurasmh.sync.model;

import java.util.List;

/**
 * Amuleto validado con sus rangos.
 *
 * @param id         identificador del amuleto
 * @param gameId     identificador en los archivos del juego
 * @param randomized si se genera aleatoriamente
 * @param ranks      rangos del amuleto
 */
public record CharmWrite(
        int id,
        Integer gameId,
        boolean randomized,
        List<CharmRankWrite> ranks
) {
}
