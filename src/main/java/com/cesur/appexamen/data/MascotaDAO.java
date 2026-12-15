package com.cesur.appexamen.data;

import com.cesur.appexamen.models.Mascota;
import com.cesur.appexamen.models.Visita;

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

    /**
     * Cuenta cuántas mascotas hay de la especie indicada.
     *
     * @param especie especie a contar.
     * @return número de mascotas de esa especie.
     */
    Long contarPorEspecie(String especie);

    /**
     * Calcula el total facturado por la clínica sumando las visitas de todas las mascotas.
     *
     * @return total facturado en euros.
     */
    Double calcularTotalFacturado();

    /**
     * Registra una nueva visita en el historial de la mascota, asignándole un identificador.
     *
     * @param mascota mascota que recibe la visita.
     * @param visita  visita a registrar.
     */
    void registrarVisita(Mascota mascota, Visita visita);
}
