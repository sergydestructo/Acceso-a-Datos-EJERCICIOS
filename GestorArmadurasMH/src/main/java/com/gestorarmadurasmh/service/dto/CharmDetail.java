package com.gestorarmadurasmh.service.dto;

import java.util.List;

/**
 * Detalle de amuleto para UI.
 *
 * @param id         identificador del amuleto
 * @param gameId     identificador externo del juego, si existe
 * @param randomized indica si es aleatorio
 * @param ranks      rangos del amuleto
 */
public record CharmDetail(int id, Integer gameId, boolean randomized, List<CharmRankView> ranks) {
    public CharmDetail {
        ranks = List.copyOf(ranks);
    }
}
