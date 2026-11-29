package com.gestorarmadurasmh.sync;

import com.gestorarmadurasmh.api.dto.CraftingCostDto;
import com.gestorarmadurasmh.sync.model.MaterialWrite;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

/**
 * Validaciones puras aplicadas antes de escribir en la base de datos.
 */
public final class SyncValidator {

    private SyncValidator() {
    }

    /**
     * Comprueba que las dos localizaciones contienen exactamente los mismos identificadores.
     *
     * @param en       elementos en inglés
     * @param es       elementos en español
     * @param idGetter función que extrae el identificador
     * @param endpoint nombre del paso de sincronización
     * @param <T>      tipo de elemento
     */
    public static <T> void assertSameIds(List<T> en, List<T> es, ToIntFunction<T> idGetter, String endpoint) {
        Set<Integer> enIds = en.stream().mapToInt(idGetter).boxed().collect(Collectors.toSet());
        Set<Integer> esIds = es.stream().mapToInt(idGetter).boxed().collect(Collectors.toSet());
        if (enIds.equals(esIds)) {
            return;
        }
        Set<Integer> missingInEs = new TreeSet<>(enIds);
        missingInEs.removeAll(esIds);
        Set<Integer> missingInEn = new TreeSet<>(esIds);
        missingInEn.removeAll(enIds);
        throw new SyncException("Ids inconsistentes en " + endpoint
                + "; faltan en es=" + missingInEs + ", faltan en en=" + missingInEn);
    }

    /**
     * Comprueba que un campo estructural coincide en ambos idiomas.
     *
     * @param enValue valor en inglés
     * @param esValue valor en español
     * @param field   nombre del campo
     * @param context descripción de la entidad
     */
    public static void assertSameValue(Object enValue, Object esValue, String field, String context) {
        if (!Objects.equals(enValue, esValue)) {
            throw new SyncException("Valor inconsistente en " + context + " (" + field
                    + "): en=" + enValue + ", es=" + esValue);
        }
    }

    /**
     * Resuelve un nombre obligatorio con fallback al inglés.
     *
     * @param localized texto en el idioma solicitado
     * @param english   texto en inglés
     * @param entity    tipo de entidad, para el mensaje de error
     * @param id        identificador de la entidad
     * @return nombre no vacío
     */
    public static String requireName(String localized, String english, String entity, int id) {
        if (localized != null && !localized.isBlank()) {
            return localized;
        }
        if (english != null && !english.isBlank()) {
            return english;
        }
        throw new SyncException("Nombre ausente en es y en para " + entity + " con id " + id);
    }

    /**
     * Convierte un valor textual de la API a un enum del dominio.
     *
     * @param enumType tipo de enum destino
     * @param raw      valor leído de la API
     * @param field    nombre del campo, para el mensaje de error
     * @param <E>      tipo de enum
     * @return constante del enum
     */
    public static <E extends Enum<E>> E requireEnum(Class<E> enumType, String raw, String field) {
        if (raw == null || raw.isBlank()) {
            throw new SyncException("Valor ausente en " + field);
        }
        try {
            return Enum.valueOf(enumType, raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new SyncException("Valor no soportado en " + field + ": " + raw, e);
        }
    }

    /**
     * Convierte los materiales de la API a modelos de escritura validados.
     *
     * @param costs   materiales devueltos por la API
     * @param context descripción del agregado, para el mensaje de error
     * @return lista inmutable de materiales
     */
    public static List<MaterialWrite> toMaterials(List<CraftingCostDto> costs, String context) {
        if (costs == null || costs.isEmpty()) {
            return List.of();
        }
        return costs.stream().map(cost -> {
            if (cost.item() == null) {
                throw new SyncException("Material sin referencia a objeto en " + context);
            }
            if (cost.quantity() <= 0) {
                throw new SyncException("Cantidad no válida en " + context + " para el objeto " + cost.item().id());
            }
            return new MaterialWrite(cost.item().id(), cost.quantity());
        }).toList();
    }

    /**
     * Extrae los identificadores de una lista de elementos de la API.
     *
     * @param refs     elementos devueltos por la API
     * @param idGetter función que extrae el identificador
     * @param field    nombre del campo, para el mensaje de error
     * @param <T>      tipo de elemento
     * @return lista inmutable de identificadores
     */
    public static <T> List<Integer> toIds(List<T> refs, ToIntFunction<T> idGetter, String field) {
        if (refs == null || refs.isEmpty()) {
            return List.of();
        }
        return refs.stream().mapToInt(ref -> {
            if (ref == null) {
                throw new SyncException("Referencia null en " + field);
            }
            return idGetter.applyAsInt(ref);
        }).boxed().toList();
    }
}
