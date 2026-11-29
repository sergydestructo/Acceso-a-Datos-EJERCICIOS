package com.gestorarmadurasmh.sync;

import java.util.List;

/**
 * Pasos lógicos de la sincronización y su correspondencia con la API.
 */
public enum Endpoint {

    /** Habilidades y sus rangos. */
    SKILLS("skills", "skills"),

    /** Objetos y materiales de crafteo. */
    ITEMS("items", "items"),

    /** Conjuntos de armadura, sin bonificaciones. */
    ARMOR_SETS("armor/sets", "armor/sets"),

    /** Piezas de armadura con slots, habilidades y materiales. */
    ARMOR("armor", "armor"),

    /** Amuletos con rangos, habilidades y materiales. */
    CHARMS("charms", "charms"),

    /** Bonificaciones de conjunto y grupo, importadas al final. */
    ARMOR_SETS_BONUS("armor/sets", "armor/sets/bonus");

    private final String apiPath;
    private final String metadataKey;

    Endpoint(String apiPath, String metadataKey) {
        this.apiPath = apiPath;
        this.metadataKey = metadataKey;
    }

    /**
     * Devuelve la ruta que debe consultarse en la API.
     *
     * @return ruta relativa del endpoint
     */
    public String apiPath() {
        return apiPath;
    }

    /**
     * Devuelve la clave usada en {@code sync_metadata}.
     *
     * @return clave lógica del paso
     */
    public String metadataKey() {
        return metadataKey;
    }

    /**
     * Devuelve el orden de importación impuesto por las dependencias entre entidades.
     *
     * @return lista inmutable de endpoints en orden
     */
    public static List<Endpoint> importOrder() {
        return List.of(SKILLS, ITEMS, ARMOR_SETS, ARMOR, CHARMS, ARMOR_SETS_BONUS);
    }
}
