package com.cesur.appexamen.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Mascota atendida en la clínica veterinaria.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Mascota {

    /**
     * Especies que puede tener una mascota.
     */
    public static final List<String> ESPECIES = List.of("Perro", "Gato", "Conejo", "Ave", "Otro");

    /**
     * Identificador de la mascota.
     */
    private Long id;

    /**
     * Nombre de la mascota.
     */
    private String nombre;

    /**
     * Especie de la mascota (perro, gato, conejo, ave...).
     */
    private String especie;

    /**
     * Fecha de nacimiento de la mascota.
     */
    private Date fechaNacimiento;

    /**
     * Nombre del dueño de la mascota.
     */
    private String nombreDueno;

    /**
     * Teléfono del dueño de la mascota.
     */
    private Integer telefonoDueno;

    /**
     * Historial de visitas de la mascota.
     */
    private List<Visita> visitas = new ArrayList<>();

    /**
     * Crea una mascota nueva sin identificador ni visitas; el DAO le asigna el identificador al guardarla.
     *
     * @param nombre          nombre de la mascota.
     * @param especie         especie de la mascota.
     * @param fechaNacimiento fecha de nacimiento.
     * @param nombreDueno     nombre del dueño.
     * @param telefonoDueno   teléfono del dueño.
     */
    public Mascota(String nombre, String especie, Date fechaNacimiento, String nombreDueno, Integer telefonoDueno) {
        this.nombre = nombre;
        this.especie = especie;
        this.fechaNacimiento = fechaNacimiento;
        this.nombreDueno = nombreDueno;
        this.telefonoDueno = telefonoDueno;
    }

    /**
     * Añade una visita al historial de la mascota.
     *
     * @param visita visita a añadir.
     */
    public void agregarVisita(Visita visita) {
        visitas.add(visita);
    }

    /**
     * Calcula el total facturado sumando los importes de sus visitas.
     *
     * @return total facturado en euros.
     */
    public double calcularTotalFacturado() {
        double total = 0;
        for (Visita visita : visitas) {
            total = total + visita.getImporte();
        }
        return total;
    }
}
