package com.gestorarmadurasmh.api.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Amuleto devuelto por el endpoint {@code /charms}.
 *
 * @param id         identificador del amuleto
 * @param gameId     identificador en los archivos del juego
 * @param randomized si el amuleto se genera aleatoriamente
 * @param ranks      rangos disponibles del amuleto
 */
public record CharmDto(
        int id,
        Integer gameId,
        @SerializedName("random") boolean randomized,
        List<CharmRankDto> ranks
) {
}
