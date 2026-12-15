package com.cesur.appexamen.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * Visita de una mascota a la clínica veterinaria.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Visita {

    /**
     * Motivos posibles de una visita.
     */
    public static final List<String> MOTIVOS = List.of("Vacunación", "Revisión", "Cirugía", "Otro");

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

    /**
     * Crea una visita nueva sin identificador; el DAO se lo asigna al registrarla.
     *
     * @param fecha   fecha de la visita.
     * @param motivo  motivo de la visita.
     * @param importe importe en euros.
     */
    public Visita(Date fecha, String motivo, Double importe) {
        this.fecha = fecha;
        this.motivo = motivo;
        this.importe = importe;
    }
}
