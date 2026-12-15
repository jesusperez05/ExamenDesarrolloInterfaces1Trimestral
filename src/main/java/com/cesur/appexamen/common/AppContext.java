package com.cesur.appexamen.common;

import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;

import java.util.Optional;

/**
 * Contenedor singleton de los datos compartidos entre vistas.
 */
public class AppContext {

    /**
     * Clave de la mascota seleccionada en el listado.
     */
    public static final String MASCOTA_SELECCIONADA = "mascotaSeleccionada";

    /**
     * Instancia única del contexto.
     */
    private static final AppContext INSTANCIA = new AppContext();

    /**
     * Datos compartidos indexados por clave.
     */
    private final ObservableMap<String, Object> datos = FXCollections.observableHashMap();

    /**
     * Constructor privado para impedir instancias externas.
     */
    private AppContext() {
    }

    /**
     * Devuelve la instancia única del contexto.
     *
     * @return instancia compartida de {@link AppContext}.
     */
    public static AppContext getInstancia() {
        return INSTANCIA;
    }

    /**
     * Guarda o actualiza un dato compartido.
     *
     * @param clave clave del dato.
     * @param valor valor a guardar.
     */
    public void guardar(String clave, Object valor) {
        datos.put(clave, valor);
    }

    /**
     * Obtiene un dato compartido.
     *
     * @param clave clave del dato.
     * @return {@link Optional} con el valor o vacío si no existe.
     */
    public Optional<Object> obtener(String clave) {
        return Optional.ofNullable(datos.get(clave));
    }
}
