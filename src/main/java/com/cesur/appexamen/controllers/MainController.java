package com.cesur.appexamen.controllers;

import com.cesur.appexamen.data.MascotaDAO;
import com.cesur.appexamen.models.Mascota;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador de la vista principal con el listado de mascotas.
 */
public class MainController implements Initializable {

    /**
     * Acceso a los datos de las mascotas.
     */
    private final MascotaDAO mascotaDAO;

    /**
     * Mascotas mostradas en la tabla.
     */
    private final ObservableList<Mascota> listaMascotas = FXCollections.observableArrayList();

    /**
     * Especie por la que se filtra el listado; vacía si no hay filtro.
     */
    private String especieFiltrada = "";

    /**
     * Campo para buscar mascotas por parte del nombre.
     */
    @FXML
    private TextField campoBusqueda;

    /**
     * Tabla con el listado de mascotas.
     */
    @FXML
    private TableView<Mascota> tablaMascotas;

    /**
     * Columna con el nombre de la mascota.
     */
    @FXML
    private TableColumn<Mascota, String> columnaNombre;

    /**
     * Columna con la especie de la mascota.
     */
    @FXML
    private TableColumn<Mascota, String> columnaEspecie;

    /**
     * Columna con el nombre del dueño.
     */
    @FXML
    private TableColumn<Mascota, String> columnaDueno;

    /**
     * Crea el controlador con el acceso a datos de mascotas.
     *
     * @param mascotaDAO DAO de mascotas.
     */
    public MainController(MascotaDAO mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
    }

    /**
     * Configura las columnas de la tabla, carga todas las mascotas y
     * actualiza el listado cada vez que cambia el texto de búsqueda.
     *
     * @param url    ubicación del FXML.
     * @param bundle recursos de internacionalización.
     */
    @Override
    public void initialize(URL url, ResourceBundle bundle) {
        configurarColumnas();
        tablaMascotas.setItems(listaMascotas);
        campoBusqueda.textProperty().addListener((observable, textoAnterior, textoNuevo) -> actualizarListado());
        actualizarListado();
    }

    /**
     * Muestra un diálogo para elegir una especie y filtra el listado por ella.
     * Si se cancela, el listado no cambia.
     *
     * @param evento evento generado al pulsar el botón Filtrar.
     */
    @FXML
    private void filtrarPorEspecie(ActionEvent evento) {
        crearDialogoEspecie().showAndWait().ifPresent(especie -> {
            especieFiltrada = especie;
            actualizarListado();
        });
    }

    /**
     * Quita el filtro de especie y vuelve a mostrar todas las especies.
     *
     * @param evento evento generado al pulsar el botón Quitar filtro.
     */
    @FXML
    private void quitarFiltro(ActionEvent evento) {
        especieFiltrada = "";
        actualizarListado();
    }

    /**
     * Indica qué dato de la mascota muestra cada columna.
     */
    private void configurarColumnas() {
        columnaNombre.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getNombre()));
        columnaEspecie.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getEspecie()));
        columnaDueno.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getNombreDueno()));
    }

    /**
     * Vuelve a cargar la tabla aplicando el texto de búsqueda y la especie filtrada.
     */
    private void actualizarListado() {
        cargarMascotas(mascotaDAO.buscar(campoBusqueda.getText(), especieFiltrada));
    }

    /**
     * Sustituye el contenido de la tabla por las mascotas indicadas.
     *
     * @param mascotas mascotas a mostrar.
     */
    private void cargarMascotas(List<Mascota> mascotas) {
        listaMascotas.setAll(mascotas);
    }

    /**
     * Crea el diálogo "Elija especie" con un desplegable y los botones Aceptar y Cancelar.
     *
     * @return diálogo que devuelve la especie elegida al aceptar.
     */
    private ChoiceDialog<String> crearDialogoEspecie() {
        ChoiceDialog<String> dialogo = new ChoiceDialog<>(Mascota.ESPECIES.getFirst(), Mascota.ESPECIES);
        dialogo.setTitle("Filtrar");
        dialogo.setHeaderText("Elija especie");
        ButtonType botonAceptar = new ButtonType("_Aceptar", ButtonBar.ButtonData.OK_DONE);
        ButtonType botonCancelar = new ButtonType("_Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().setAll(botonAceptar, botonCancelar);
        ((Button) dialogo.getDialogPane().lookupButton(botonAceptar)).setTooltip(new Tooltip("Filtrar por la especie elegida"));
        ((Button) dialogo.getDialogPane().lookupButton(botonCancelar)).setTooltip(new Tooltip("Cerrar sin filtrar"));
        return dialogo;
    }
}
