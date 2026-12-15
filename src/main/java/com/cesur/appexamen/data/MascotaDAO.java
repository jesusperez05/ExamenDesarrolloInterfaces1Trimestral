package com.cesur.appexamen.data;

import com.cesur.appexamen.models.Mascota;

import java.util.List;

/**
 * Operaciones de acceso a datos propias de las mascotas.
 */
public interface MascotaDAO extends DAO<Mascota> {

    /**
     * Busca las mascotas cuyo nombre contiene el texto indicado y que son de la especie indicada.
     *
     * @param texto   parte del nombre a buscar, sin distinguir mayúsculas; vacío para no filtrar por nombre.
     * @param especie especie a filtrar; vacía para no filtrar por especie.
     * @return lista de mascotas que cumplen ambos criterios, vacía si no hay ninguna.
     */
    List<Mascota> buscar(String texto, String especie);
}
