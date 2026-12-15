package com.cesur.appexamen.controllers;

import com.cesur.appexamen.common.AppContext;
import com.cesur.appexamen.common.SceneNavigator;
import com.cesur.appexamen.data.MascotaDAO;
import com.cesur.appexamen.models.Mascota;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.util.List;
import java.util.Optional;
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
     * Botón que abre la ventana "Elija especie".
     */
    @FXML
    private Button btnFiltrar;

    /**
     * Botón que quita el filtro de especie; sólo se ve cuando hay un filtro aplicado.
     */
    @FXML
    private Button btnQuitarFiltro;

    /**
     * Botón que abre el alta de mascota.
     */
    @FXML
    private Button btnAnadir;

    /**
     * Botón que elimina la mascota seleccionada.
     */
    @FXML
    private Button btnEliminar;

    /**
     * Etiqueta con el número de mascotas de cada especie.
     */
    @FXML
    private Label etiquetaResumenEspecies;

    /**
     * Etiqueta con el total facturado por la clínica.
     */
    @FXML
    private Label etiquetaTotalFacturado;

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
        actualizarResumen();
    }

    /**
     * Muestra la ventana "Elija especie" con un desplegable en el que también se puede escribir.
     * Al aceptar filtra el listado por esa especie y muestra el botón Quitar filtro.
     * Si se cancela, el listado no cambia.
     *
     * @param evento evento generado al pulsar el botón Filtrar.
     */
    @FXML
    private void filtrarPorEspecie(ActionEvent evento) {
        ComboBox<String> comboEspecie = new ComboBox<>();
        comboEspecie.setEditable(true);
        comboEspecie.getItems().setAll(Mascota.ESPECIES);
        comboEspecie.getSelectionModel().selectFirst();
        ButtonType botonAceptar = new ButtonType("_Aceptar", ButtonBar.ButtonData.OK_DONE);
        ButtonType botonCancelar = new ButtonType("_Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Filtrar");
        SceneNavigator.prepararVentanaEmergente(dialogo);
        dialogo.setHeaderText("Elija especie");
        dialogo.getDialogPane().setContent(comboEspecie);
        dialogo.getDialogPane().getButtonTypes().setAll(botonAceptar, botonCancelar);
        ((Button) dialogo.getDialogPane().lookupButton(botonAceptar)).setTooltip(new Tooltip("Filtrar por la especie elegida"));
        ((Button) dialogo.getDialogPane().lookupButton(botonCancelar)).setTooltip(new Tooltip("Cerrar sin filtrar"));
        dialogo.showAndWait()
                .filter(respuesta -> respuesta == botonAceptar)
                .ifPresent(respuesta -> aplicarFiltro(comboEspecie.getEditor().getText().trim()));
    }

    /**
     * Filtra el listado por la especie indicada y muestra el botón Quitar filtro.
     * Si la especie está vacía, no hace nada.
     *
     * @param especie especie elegida o escrita.
     */
    private void aplicarFiltro(String especie) {
        boolean hayEspecie = !especie.isEmpty();
        if (hayEspecie) {
            especieFiltrada = especie;
            btnQuitarFiltro.setVisible(true);
            actualizarListado();
        }
    }

    /**
     * Quita el filtro de especie, oculta el botón Quitar filtro y vuelve a mostrar todas las especies.
     *
     * @param evento evento generado al pulsar el botón Quitar filtro.
     */
    @FXML
    private void quitarFiltro(ActionEvent evento) {
        especieFiltrada = "";
        btnQuitarFiltro.setVisible(false);
        actualizarListado();
    }

    /**
     * Abre la vista de alta de mascota.
     *
     * @param evento evento generado al pulsar el botón Añadir.
     */
    @FXML
    private void abrirAltaMascota(ActionEvent evento) {
        SceneNavigator.navegarA("altamascota-view.fxml", "Alta de mascota");
    }

    /**
     * Al hacer doble clic en una mascota, la guarda como seleccionada y abre su ficha.
     *
     * @param evento evento generado al hacer clic en la tabla.
     */
    @FXML
    private void abrirFichaMascota(MouseEvent evento) {
        boolean esDobleClic = evento.getClickCount() == 2;
        if (esDobleClic) {
            Optional.ofNullable(tablaMascotas.getSelectionModel().getSelectedItem())
                    .ifPresent(mascota -> {
                        AppContext.getInstancia().guardar(AppContext.MASCOTA_SELECCIONADA, mascota);
                        SceneNavigator.navegarA("fichamascota-view.fxml", "Ficha de mascota");
                    });
        }
    }

    /**
     * Elimina la mascota seleccionada tras pedir confirmación.
     * Si no hay ninguna seleccionada, avisa al usuario.
     *
     * @param evento evento generado al pulsar el botón Eliminar.
     */
    @FXML
    private void eliminarMascota(ActionEvent evento) {
        Optional.ofNullable(tablaMascotas.getSelectionModel().getSelectedItem())
                .ifPresentOrElse(this::confirmarEliminacion, this::avisarSinSeleccion);
    }

    /**
     * Pide confirmación con los botones Sí y No y, si se acepta, elimina la mascota.
     *
     * @param mascota mascota a eliminar.
     */
    private void confirmarEliminacion(Mascota mascota) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, "¿Estás seguro de eliminar esta mascota?",
                ButtonType.YES, ButtonType.NO);
        alerta.setTitle("Eliminar mascota");
        SceneNavigator.prepararVentanaEmergente(alerta);
        alerta.setHeaderText("Baja de " + mascota.getNombre());
        alerta.showAndWait()
                .filter(respuesta -> respuesta == ButtonType.YES)
                .ifPresent(respuesta -> {
                    mascotaDAO.eliminar(mascota);
                    actualizarListado();
                    actualizarResumen();
                });
    }

    /**
     * Avisa de que hay que seleccionar una mascota antes de eliminar.
     */
    private void avisarSinSeleccion() {
        Alert alerta = new Alert(Alert.AlertType.WARNING, "Seleccione una mascota de la tabla.");
        alerta.setTitle("Eliminar mascota");
        SceneNavigator.prepararVentanaEmergente(alerta);
        alerta.setHeaderText("Ninguna mascota seleccionada");
        alerta.showAndWait();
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
     * Muestra cuántas mascotas hay de cada especie y el total facturado por la clínica.
     */
    private void actualizarResumen() {
        String resumenEspecies = "";
        for (String especie : Mascota.ESPECIES) {
            resumenEspecies = resumenEspecies + especie + ": " + mascotaDAO.contarPorEspecie(especie) + "    ";
        }
        etiquetaResumenEspecies.setText(resumenEspecies.trim());
        etiquetaTotalFacturado.setText(String.format("Total facturado: %.2f €", mascotaDAO.calcularTotalFacturado()));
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
