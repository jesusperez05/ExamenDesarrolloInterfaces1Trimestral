package com.cesur.appexamen.controllers;

import com.cesur.appexamen.common.AppContext;
import com.cesur.appexamen.common.SceneNavigator;
import com.cesur.appexamen.models.Mascota;
import com.cesur.appexamen.models.Visita;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ResourceBundle;

/**
 * Controlador de la ficha de una mascota con sus datos y su historial de visitas.
 */
public class FichaMascotaController implements Initializable {

    /**
     * Formato con el que se muestran las fechas.
     */
    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");

    /**
     * Visitas mostradas en la tabla del historial.
     */
    private final ObservableList<Visita> listaVisitas = FXCollections.observableArrayList();

    /**
     * Etiqueta con el nombre de la mascota.
     */
    @FXML
    private Label etiquetaNombre;

    /**
     * Etiqueta con la especie de la mascota.
     */
    @FXML
    private Label etiquetaEspecie;

    /**
     * Etiqueta con la fecha de nacimiento de la mascota.
     */
    @FXML
    private Label etiquetaFechaNacimiento;

    /**
     * Etiqueta con el nombre del dueño.
     */
    @FXML
    private Label etiquetaDueno;

    /**
     * Etiqueta con el teléfono del dueño.
     */
    @FXML
    private Label etiquetaTelefono;

    /**
     * Etiqueta con el total facturado por la mascota.
     */
    @FXML
    private Label etiquetaFacturado;

    /**
     * Tabla con el historial de visitas.
     */
    @FXML
    private TableView<Visita> tablaVisitas;

    /**
     * Columna con la fecha de la visita.
     */
    @FXML
    private TableColumn<Visita, Date> columnaFecha;

    /**
     * Columna con el motivo de la visita.
     */
    @FXML
    private TableColumn<Visita, String> columnaMotivo;

    /**
     * Columna con el importe de la visita.
     */
    @FXML
    private TableColumn<Visita, Double> columnaImporte;

    /**
     * Etiqueta con el número de visitas.
     */
    @FXML
    private Label etiquetaNumeroVisitas;

    /**
     * Etiqueta con el coste total de las visitas.
     */
    @FXML
    private Label etiquetaCosteTotal;

    /**
     * Configura la tabla y muestra la mascota seleccionada en el listado.
     *
     * @param url    ubicación del FXML.
     * @param bundle recursos de internacionalización.
     */
    @Override
    public void initialize(URL url, ResourceBundle bundle) {
        configurarColumnas();
        tablaVisitas.setItems(listaVisitas);
        AppContext.getInstancia().obtener(AppContext.MASCOTA_SELECCIONADA)
                .map(Mascota.class::cast)
                .ifPresent(this::mostrarDatosMascota);
    }

    /**
     * Vuelve a la ventana principal.
     *
     * @param evento evento generado al pulsar el botón Volver.
     */
    @FXML
    private void volverAlListado(ActionEvent evento) {
        SceneNavigator.navegarA("main-view.fxml", "Clínica veterinaria");
    }

    /**
     * Indica qué dato de la visita muestra cada columna y cómo se formatea.
     */
    private void configurarColumnas() {
        columnaFecha.setCellValueFactory(fila -> new SimpleObjectProperty<>(fila.getValue().getFecha()));
        columnaMotivo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getMotivo()));
        columnaImporte.setCellValueFactory(fila -> new SimpleObjectProperty<>(fila.getValue().getImporte()));
        columnaFecha.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Date fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setText(vacia ? "" : formatoFecha.format(fecha));
            }
        });
        columnaImporte.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Double importe, boolean vacia) {
                super.updateItem(importe, vacia);
                setText(vacia ? "" : formatearEuros(importe));
            }
        });
    }

    /**
     * Rellena los datos de la mascota, su historial y el resumen de visitas.
     *
     * @param mascota mascota a mostrar.
     */
    private void mostrarDatosMascota(Mascota mascota) {
        etiquetaNombre.setText(mascota.getNombre());
        etiquetaEspecie.setText(mascota.getEspecie());
        etiquetaFechaNacimiento.setText(formatoFecha.format(mascota.getFechaNacimiento()));
        etiquetaDueno.setText(mascota.getNombreDueno());
        etiquetaTelefono.setText(String.valueOf(mascota.getTelefonoDueno()));
        etiquetaFacturado.setText(formatearEuros(mascota.calcularTotalFacturado()));
        listaVisitas.setAll(mascota.getVisitas());
        etiquetaNumeroVisitas.setText("Visitas: " + mascota.getVisitas().size());
        etiquetaCosteTotal.setText("Coste total: " + formatearEuros(mascota.calcularTotalFacturado()));
    }

    /**
     * Da formato de euros con dos decimales a un importe.
     *
     * @param importe importe a formatear.
     * @return importe con el símbolo del euro.
     */
    private String formatearEuros(Double importe) {
        return String.format("%.2f €", importe);
    }
}
