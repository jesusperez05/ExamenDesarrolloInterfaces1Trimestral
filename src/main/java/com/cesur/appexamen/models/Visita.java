package com.cesur.appexamen.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Visita de una mascota a la clínica veterinaria.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Visita {

    /**
     * Identificador de la visita.
     */
    private Long id;

    /**
     * Fecha de la visita.
     */
    private Date fecha;

    /**
     * Motivo de la visita (vacunación, revisión, cirugía...).
     */
    private String motivo;

    /**
     * Importe cobrado en euros.
     */
    private Double importe;
}
