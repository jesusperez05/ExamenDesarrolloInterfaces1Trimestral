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
     * Identificador que se asignará a la próxima mascota (el 1 al 5 son de los datos de ejemplo).
     */
    private Long siguienteIdMascota = 6L;

    /**
     * Identificador que se asignará a la próxima visita (el 1 al 6 son de los datos de ejemplo).
     */
    private Long siguienteIdVisita = 7L;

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
     * Guarda una nueva mascota asignándole el siguiente identificador.
     *
     * @param mascota mascota a guardar.
     */
    @Override
    public void insertar(Mascota mascota) {
        mascota.setId(siguienteIdMascota);
        siguienteIdMascota++;
        mascotas.add(mascota);
    }

    /**
     * Elimina la mascota indicada.
     *
     * @param mascota mascota a eliminar.
     */
    @Override
    public void eliminar(Mascota mascota) {
        mascotas.remove(mascota);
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
        List<Mascota> encontradas = new ArrayList<>();
        for (Mascota mascota : mascotas) {
            boolean coincideNombre = mascota.getNombre().toLowerCase().contains(texto.toLowerCase());
            boolean coincideEspecie = especie.isEmpty() || mascota.getEspecie().equals(especie);
            if (coincideNombre && coincideEspecie) {
                encontradas.add(mascota);
            }
        }
        return encontradas;
    }

    /**
     * Cuenta cuántas mascotas hay de la especie indicada.
     *
     * @param especie especie a contar.
     * @return número de mascotas de esa especie.
     */
    @Override
    public long contarPorEspecie(String especie) {
        long cantidad = 0;
        for (Mascota mascota : mascotas) {
            if (mascota.getEspecie().equals(especie)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Calcula el total facturado sumando lo facturado por cada mascota.
     *
     * @return total facturado en euros.
     */
    @Override
    public double calcularTotalFacturado() {
        double total = 0;
        for (Mascota mascota : mascotas) {
            total = total + mascota.calcularTotalFacturado();
        }
        return total;
    }

    /**
     * Registra una nueva visita en el historial de la mascota asignándole el siguiente identificador.
     *
     * @param mascota mascota que recibe la visita.
     * @param visita  visita a registrar.
     */
    @Override
    public void registrarVisita(Mascota mascota, Visita visita) {
        visita.setId(siguienteIdVisita);
        siguienteIdVisita++;
        mascota.agregarVisita(visita);
    }

    /**
     * Rellena la lista con las mascotas de ejemplo y sus visitas.
     */
    private void cargarDatosEjemplo() {
        List<Visita> visitasToby = new ArrayList<>();
        visitasToby.add(new Visita(1L, crearFecha(2026, 3, 10), "Vacunación", 35.0));
        visitasToby.add(new Visita(2L, crearFecha(2026, 10, 2), "Revisión", 25.0));
        mascotas.add(new Mascota(1L, "Toby", "Perro", crearFecha(2019, 4, 12), "Laura Gómez", 611223344, visitasToby));

        List<Visita> visitasMisi = new ArrayList<>();
        visitasMisi.add(new Visita(3L, crearFecha(2026, 7, 21), "Cirugía", 180.0));
        mascotas.add(new Mascota(2L, "Misi", "Gato", crearFecha(2021, 9, 3), "Carlos Ruiz", 622334455, visitasMisi));

        List<Visita> visitasCopo = new ArrayList<>();
        visitasCopo.add(new Visita(4L, crearFecha(2026, 11, 5), "Revisión", 30.0));
        mascotas.add(new Mascota(3L, "Copo", "Conejo", crearFecha(2022, 1, 20), "Ana Martín", 633445566, visitasCopo));

        mascotas.add(new Mascota(4L, "Kiwi", "Ave", crearFecha(2020, 6, 15), "Pedro Sánchez", 644556677, new ArrayList<>()));

        List<Visita> visitasLuna = new ArrayList<>();
        visitasLuna.add(new Visita(5L, crearFecha(2026, 2, 14), "Vacunación", 40.0));
        visitasLuna.add(new Visita(6L, crearFecha(2026, 9, 18), "Revisión", 25.0));
        mascotas.add(new Mascota(5L, "Luna", "Perro", crearFecha(2018, 11, 30), "Marta López", 655667788, visitasLuna));
    }

    /**
     * Crea una fecha {@link Date} a partir del año, el mes y el día.
     *
     * @param anio año.
     * @param mes  mes (1 a 12).
     * @param dia  día del mes.
     * @return fecha creada.
     */
    private Date crearFecha(int anio, int mes, int dia) {
        return Date.from(LocalDate.of(anio, mes, dia).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
