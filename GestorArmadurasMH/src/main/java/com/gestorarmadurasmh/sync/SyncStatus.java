package com.gestorarmadurasmh.sync;

/**
 * Estados permitidos en la columna {@code status} de {@code sync_metadata}.
 */
public enum SyncStatus {

    /** Sincronización todavía no iniciada. */
    PENDING("pending"),

    /** Sincronización en curso. */
    RUNNING("running"),

    /** Sincronización completada correctamente. */
    SUCCESS("success"),

    /** Sincronización terminada con error. */
    FAILED("failed");

    private final String code;

    SyncStatus(String code) {
        this.code = code;
    }

    /**
     * Devuelve el valor almacenado en la base de datos.
     *
     * @return código del estado
     */
    public String getCode() {
        return code;
    }

    /**
     * Convierte un código almacenado en la base de datos a estado tipado.
     *
     * @param code código leído de {@code sync_metadata}
     * @return estado correspondiente
     */
    public static SyncStatus fromCode(String code) {
        for (SyncStatus status : values()) {
            if (status.code.equalsIgnoreCase(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Estado de sincronización desconocido: " + code);
    }
}
