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
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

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
     * Botón que abre el panel para filtrar por especie.
     */
    @FXML
    private Button btnFiltrar;

    /**
     * Botón que quita el filtro de especie; sólo se ve cuando hay un filtro aplicado.
     */
    @FXML
    private Button btnQuitarFiltro;

    /**
     * Panel "Elija especie" que se muestra al pulsar Filtrar.
     */
    @FXML
    private VBox panelFiltro;

    /**
     * Desplegable con las especies del panel de filtro.
     */
    @FXML
    private ComboBox<String> cmbEspecieFiltro;

    /**
     * Botón que aplica el filtro elegido.
     */
    @FXML
    private Button btnAceptarFiltro;

    /**
     * Botón que cierra el panel de filtro sin filtrar.
     */
    @FXML
    private Button btnCancelarFiltro;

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
        cmbEspecieFiltro.getItems().setAll(Mascota.ESPECIES);
        campoBusqueda.textProperty().addListener((observable, textoAnterior, textoNuevo) -> actualizarListado());
        actualizarListado();
        actualizarResumen();
    }

    /**
     * Muestra el panel "Elija especie" con la primera especie seleccionada.
     *
     * @param evento evento generado al pulsar el botón Filtrar.
     */
    @FXML
    private void abrirFiltro(ActionEvent evento) {
        cmbEspecieFiltro.getSelectionModel().selectFirst();
        mostrarPanelFiltro(true);
    }

    /**
     * Filtra el listado por la especie elegida, cierra el panel y muestra el botón Quitar filtro.
     *
     * @param evento evento generado al pulsar el botón Aceptar del panel de filtro.
     */
    @FXML
    private void aplicarFiltro(ActionEvent evento) {
        especieFiltrada = cmbEspecieFiltro.getValue();
        btnQuitarFiltro.setVisible(true);
        mostrarPanelFiltro(false);
        actualizarListado();
    }

    /**
     * Cierra el panel de filtro sin cambiar el listado.
     *
     * @param evento evento generado al pulsar el botón Cancelar del panel de filtro.
     */
    @FXML
    private void cancelarFiltro(ActionEvent evento) {
        mostrarPanelFiltro(false);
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
     * Muestra u oculta el panel de filtro.
     *
     * @param visible {@code true} para mostrarlo.
     */
    private void mostrarPanelFiltro(boolean visible) {
        panelFiltro.setVisible(visible);
        panelFiltro.setManaged(visible);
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
        String resumenEspecies = Mascota.ESPECIES.stream()
                .map(especie -> especie + ": " + mascotaDAO.contarPorEspecie(especie))
                .collect(Collectors.joining("    "));
        etiquetaResumenEspecies.setText(resumenEspecies);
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
