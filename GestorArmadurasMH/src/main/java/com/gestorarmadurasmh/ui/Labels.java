package com.gestorarmadurasmh.ui;

import com.gestorarmadurasmh.domain.enums.ArmorKind;
import com.gestorarmadurasmh.domain.enums.BonusKind;
import com.gestorarmadurasmh.domain.enums.Rank;

/**
 * Etiquetas en español para los enumerados del dominio.
 */
public final class Labels {

    private Labels() {
    }

    /**
     * @param kind tipo de pieza
     * @return etiqueta legible
     */
    public static String kind(ArmorKind kind) {
        if (kind == null) {
            return "—";
        }
        return switch (kind) {
            case HEAD -> "Cabeza";
            case CHEST -> "Pecho";
            case ARMS -> "Brazos";
            case WAIST -> "Cintura";
            case LEGS -> "Piernas";
        };
    }

    /**
     * @param rank rango de equipamiento
     * @return etiqueta legible
     */
    public static String rank(Rank rank) {
        if (rank == null) {
            return "—";
        }
        return switch (rank) {
            case LOW -> "Bajo";
            case HIGH -> "Alto";
            case MASTER -> "Maestro";
        };
    }

    /**
     * @param bonusKind tipo de bonificación
     * @return etiqueta legible
     */
    public static String bonus(BonusKind bonusKind) {
        if (bonusKind == null) {
            return "—";
        }
        return switch (bonusKind) {
            case SET -> "Conjunto";
            case GROUP -> "Grupo";
        };
    }
}
