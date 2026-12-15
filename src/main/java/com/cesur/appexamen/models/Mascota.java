package com.cesur.appexamen.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Mascota atendida en la clínica veterinaria.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mascota {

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
}
