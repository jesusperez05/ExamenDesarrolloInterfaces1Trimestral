package com.cesur.appexamen.data;

import com.cesur.appexamen.models.Mascota;
import com.cesur.appexamen.models.Visita;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Acceso a las mascotas guardadas en memoria, con datos de ejemplo.
 */
public class MascotaMemoriaDAO implements MascotaDAO {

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
     * Guarda una nueva mascota con el siguiente identificador libre.
     *
     * @param mascota mascota a guardar.
     */
    @Override
    public void insertar(Mascota mascota) {
        mascota.setId(calcularSiguienteId());
        mascotas.add(mascota);
    }

    /**
     * Calcula el identificador siguiente al mayor de los existentes.
     *
     * @return identificador para una nueva mascota.
     */
    private Long calcularSiguienteId() {
        return mascotas.stream()
                .mapToLong(Mascota::getId)
                .max()
                .orElse(0L) + 1;
    }

    /**
     * Elimina la mascota con el mismo identificador que la indicada.
     *
     * @param mascota mascota a eliminar.
     */
    @Override
    public void eliminar(Mascota mascota) {
        mascotas.removeIf(guardada -> guardada.getId().equals(mascota.getId()));
    }

    /**
     * Busca las mascotas cuyo nombre contiene el texto indicado y que son de la especie indicada.
     *
     * @param texto   parte del nombre a buscar, sin distinguir mayúsculas; vacío para no filtrar por nombre.
     * @param especie especie a filtrar; vacía para no filtrar por especie.
     * @return lista de mascotas que cumplen ambos criterios.
     */
    @Override
    public List<Mascota> buscar(String texto, String especie) {
        String textoBuscado = texto.toLowerCase();
        return mascotas.stream()
                .filter(mascota -> mascota.getNombre().toLowerCase().contains(textoBuscado))
                .filter(mascota -> especie.isEmpty() || mascota.getEspecie().equals(especie))
                .toList();
    }

    /**
     * Cuenta cuántas mascotas hay de la especie indicada.
     *
     * @param especie especie a contar.
     * @return número de mascotas de esa especie.
     */
    @Override
    public Long contarPorEspecie(String especie) {
        return mascotas.stream()
                .filter(mascota -> mascota.getEspecie().equals(especie))
                .count();
    }

    /**
     * Calcula el total facturado sumando las visitas de todas las mascotas.
     *
     * @return total facturado en euros.
     */
    @Override
    public Double calcularTotalFacturado() {
        return mascotas.stream()
                .mapToDouble(Mascota::calcularTotalFacturado)
                .sum();
    }

    /**
     * Registra una nueva visita en el historial de la mascota con el siguiente identificador libre.
     *
     * @param mascota mascota que recibe la visita.
     * @param visita  visita a registrar.
     */
    @Override
    public void registrarVisita(Mascota mascota, Visita visita) {
        visita.setId(calcularSiguienteIdVisita());
        mascota.agregarVisita(visita);
    }

    /**
     * Calcula el identificador siguiente al mayor de todas las visitas existentes.
     *
     * @return identificador para una nueva visita.
     */
    private Long calcularSiguienteIdVisita() {
        return mascotas.stream()
                .flatMap(mascota -> mascota.getVisitas().stream())
                .mapToLong(Visita::getId)
                .max()
                .orElse(0L) + 1;
    }

    /**
     * Rellena la lista con las mascotas de ejemplo y sus visitas.
     */
    private void cargarDatosEjemplo() {
        mascotas.add(Mascota.builder().id(1L).nombre("Toby").especie("Perro")
                .fechaNacimiento(crearFecha(LocalDate.of(2019, 4, 12)))
                .nombreDueno("Laura Gómez").telefonoDueno(611223344)
                .visitas(new ArrayList<>(List.of(
                        crearVisita(1L, LocalDate.of(2026, 3, 10), "Vacunación", 35.0),
                        crearVisita(2L, LocalDate.of(2026, 10, 2), "Revisión", 25.0))))
                .build());
        mascotas.add(Mascota.builder().id(2L).nombre("Misi").especie("Gato")
                .fechaNacimiento(crearFecha(LocalDate.of(2021, 9, 3)))
                .nombreDueno("Carlos Ruiz").telefonoDueno(622334455)
                .visitas(new ArrayList<>(List.of(
                        crearVisita(3L, LocalDate.of(2026, 7, 21), "Cirugía", 180.0))))
                .build());
        mascotas.add(Mascota.builder().id(3L).nombre("Copo").especie("Conejo")
                .fechaNacimiento(crearFecha(LocalDate.of(2022, 1, 20)))
                .nombreDueno("Ana Martín").telefonoDueno(633445566)
                .visitas(new ArrayList<>(List.of(
                        crearVisita(4L, LocalDate.of(2026, 11, 5), "Revisión", 30.0))))
                .build());
        mascotas.add(Mascota.builder().id(4L).nombre("Kiwi").especie("Ave")
                .fechaNacimiento(crearFecha(LocalDate.of(2020, 6, 15)))
                .nombreDueno("Pedro Sánchez").telefonoDueno(644556677).build());
        mascotas.add(Mascota.builder().id(5L).nombre("Luna").especie("Perro")
                .fechaNacimiento(crearFecha(LocalDate.of(2018, 11, 30)))
                .nombreDueno("Marta López").telefonoDueno(655667788)
                .visitas(new ArrayList<>(List.of(
                        crearVisita(5L, LocalDate.of(2026, 2, 14), "Vacunación", 40.0),
                        crearVisita(6L, LocalDate.of(2026, 9, 18), "Revisión", 25.0))))
                .build());
    }

    /**
     * Crea una visita de ejemplo.
     *
     * @param id      identificador de la visita.
     * @param fecha   fecha de la visita.
     * @param motivo  motivo de la visita.
     * @param importe importe en euros.
     * @return visita creada.
     */
    private Visita crearVisita(Long id, LocalDate fecha, String motivo, Double importe) {
        return Visita.builder().id(id).fecha(crearFecha(fecha)).motivo(motivo).importe(importe).build();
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
