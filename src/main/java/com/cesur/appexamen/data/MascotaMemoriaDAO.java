package com.cesur.appexamen.data;

import com.cesur.appexamen.models.Mascota;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Acceso a las mascotas guardadas en memoria, con datos de ejemplo.
 */
public class MascotaMemoriaDAO implements DAO<Mascota> {

    /**
     * Mascotas almacenadas en memoria.
     */
    private final List<Mascota> mascotas = new ArrayList<>();

    /**
     * Crea el DAO y carga las mascotas de ejemplo.
     */
    public MascotaMemoriaDAO() {
        cargarDatosEjemplo();
    }

    /**
     * Devuelve todas las mascotas almacenadas.
     *
     * @return lista con todas las mascotas.
     */
    @Override
    public List<Mascota> obtenerTodos() {
        return new ArrayList<>(mascotas);
    }

    /**
     * Rellena la lista con las mascotas de ejemplo.
     */
    private void cargarDatosEjemplo() {
        mascotas.add(Mascota.builder().id(1L).nombre("Toby").especie("Perro")
                .fechaNacimiento(crearFecha(LocalDate.of(2019, 4, 12)))
                .nombreDueno("Laura Gómez").telefonoDueno(611223344).build());
        mascotas.add(Mascota.builder().id(2L).nombre("Misi").especie("Gato")
                .fechaNacimiento(crearFecha(LocalDate.of(2021, 9, 3)))
                .nombreDueno("Carlos Ruiz").telefonoDueno(622334455).build());
        mascotas.add(Mascota.builder().id(3L).nombre("Copo").especie("Conejo")
                .fechaNacimiento(crearFecha(LocalDate.of(2022, 1, 20)))
                .nombreDueno("Ana Martín").telefonoDueno(633445566).build());
        mascotas.add(Mascota.builder().id(4L).nombre("Kiwi").especie("Ave")
                .fechaNacimiento(crearFecha(LocalDate.of(2020, 6, 15)))
                .nombreDueno("Pedro Sánchez").telefonoDueno(644556677).build());
        mascotas.add(Mascota.builder().id(5L).nombre("Luna").especie("Perro")
                .fechaNacimiento(crearFecha(LocalDate.of(2018, 11, 30)))
                .nombreDueno("Marta López").telefonoDueno(655667788).build());
    }

    /**
     * Convierte una fecha {@link LocalDate} en {@link Date}.
     *
     * @param fecha fecha a convertir.
     * @return fecha convertida.
     */
    private Date crearFecha(LocalDate fecha) {
        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
