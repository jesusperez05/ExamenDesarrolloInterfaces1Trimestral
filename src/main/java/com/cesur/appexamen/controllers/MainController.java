package com.cesur.appexamen.controllers;

import com.cesur.appexamen.data.DAO;
import com.cesur.appexamen.models.Mascota;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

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
    private final DAO<Mascota> mascotaDAO;

    /**
     * Mascotas mostradas en la tabla.
     */
    private final ObservableList<Mascota> listaMascotas = FXCollections.observableArrayList();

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
    public MainController(DAO<Mascota> mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
    }

    /**
     * Configura las columnas de la tabla y carga todas las mascotas.
     *
     * @param url    ubicación del FXML.
     * @param bundle recursos de internacionalización.
     */
    @Override
    public void initialize(URL url, ResourceBundle bundle) {
        configurarColumnas();
        tablaMascotas.setItems(listaMascotas);
        cargarMascotas(mascotaDAO.obtenerTodos());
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
     * Sustituye el contenido de la tabla por las mascotas indicadas.
     *
     * @param mascotas mascotas a mostrar.
     */
    private void cargarMascotas(List<Mascota> mascotas) {
        listaMascotas.setAll(mascotas);
    }
}
