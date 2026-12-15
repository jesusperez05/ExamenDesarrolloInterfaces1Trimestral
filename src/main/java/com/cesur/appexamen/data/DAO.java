package com.cesur.appexamen.data;

import java.util.List;

/**
 * Operaciones de acceso a datos de una entidad.
 *
 * @param <T> tipo de entidad que gestiona el DAO.
 */
public interface DAO<T> {

    /**
     * Devuelve todas las entidades almacenadas.
     *
     * @return lista con todas las entidades, vacía si no hay ninguna.
     */
    List<T> obtenerTodos();

    /**
     * Guarda una nueva entidad asignándole un identificador.
     *
     * @param elemento entidad a guardar.
     */
    void insertar(T elemento);

    /**
     * Elimina la entidad indicada.
     *
     * @param elemento entidad a eliminar.
     */
    void eliminar(T elemento);
}
