package com.cesur.appexamen.controllers;

import com.cesur.appexamen.common.AppContext;
import com.cesur.appexamen.common.SceneNavigator;
import com.cesur.appexamen.data.MascotaDAO;
import com.cesur.appexamen.models.Mascota;
import com.cesur.appexamen.models.Visita;
import javafx.beans.property.SimpleObjectProperty;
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
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controlador de la ficha de una mascota con sus datos y su historial de visitas.
 */
public class FichaMascotaController implements Initializable {

    /**
     * Acceso a los datos de las mascotas.
     */
    private final MascotaDAO mascotaDAO;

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
     * Botón que abre la ventana "Añadir visita".
     */
    @FXML
    private Button btnRegistrarVisita;

    /**
     * Botón que vuelve al listado.
     */
    @FXML
    private Button btnVolver;

    /**
     * Selector de fecha de la ventana "Añadir visita".
     */
    private final DatePicker selectorFechaVisita = new DatePicker();

    /**
     * Desplegable de motivo de la ventana "Añadir visita", en el que también se puede escribir.
     */
    private final ComboBox<String> comboMotivo = new ComboBox<>();

    /**
     * Campo de importe de la ventana "Añadir visita".
     */
    private final TextField campoImporte = new TextField();

    /**
     * Crea el controlador con el acceso a datos de mascotas.
     *
     * @param mascotaDAO DAO de mascotas.
     */
    public FichaMascotaController(MascotaDAO mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
    }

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
        comboMotivo.setEditable(true);
        comboMotivo.getItems().setAll(Visita.MOTIVOS);
        obtenerMascotaSeleccionada().ifPresent(this::mostrarDatosMascota);
    }

    /**
     * Muestra el número de visitas y el coste total de las visitas de la mascota.
     *
     * @param mascota mascota cuyos totales se muestran.
     */
    private void actualizarTotales(Mascota mascota) {
        etiquetaNumeroVisitas.setText("Visitas: " + mascota.getVisitas().size());
        etiquetaCosteTotal.setText("Coste total: " + formatearEuros(mascota.calcularTotalFacturado()));
    }

    /**
     * Abre la ventana "Añadir visita" y, si se acepta, registra la visita
     * y la muestra al momento en el historial. Si se cancela, no hace nada.
     *
     * @param evento evento generado al pulsar el botón Registrar visita.
     */
    @FXML
    private void registrarVisita(ActionEvent evento) {
        obtenerMascotaSeleccionada().ifPresent(mascota -> {
            ButtonType botonAceptar = new ButtonType("_Aceptar", ButtonBar.ButtonData.OK_DONE);
            crearDialogoVisita(botonAceptar).showAndWait()
                    .filter(respuesta -> respuesta == botonAceptar)
                    .ifPresent(respuesta -> {
                        mascotaDAO.registrarVisita(mascota, crearVisita());
                        mostrarDatosMascota(mascota);
                    });
        });
    }

    /**
     * Crea la ventana "Añadir visita" con Fecha, Motivo e Importe y los botones Aceptar y Cancelar.
     * El botón Aceptar no cierra la ventana si los datos no son válidos.
     *
     * @param botonAceptar tipo de botón que confirma la visita.
     * @return ventana preparada para mostrarse.
     */
    private Dialog<ButtonType> crearDialogoVisita(ButtonType botonAceptar) {
        selectorFechaVisita.setValue(LocalDate.now());
        comboMotivo.getSelectionModel().clearSelection();
        comboMotivo.getEditor().clear();
        campoImporte.clear();
        ButtonType botonCancelar = new ButtonType("_Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Registrar visita");
        SceneNavigator.prepararVentanaEmergente(dialogo);
        dialogo.setHeaderText("Añadir visita");
        dialogo.getDialogPane().setContent(crearFormularioVisita());
        dialogo.getDialogPane().getButtonTypes().setAll(botonAceptar, botonCancelar);
        Button aceptar = (Button) dialogo.getDialogPane().lookupButton(botonAceptar);
        Button cancelar = (Button) dialogo.getDialogPane().lookupButton(botonCancelar);
        aceptar.setTooltip(new Tooltip("Registrar la visita"));
        cancelar.setTooltip(new Tooltip("Cerrar sin registrar"));
        aceptar.addEventFilter(ActionEvent.ACTION, pulsacion -> {
            boolean datosValidos = validarVisita();
            if (!datosValidos) {
                pulsacion.consume();
            }
        });
        return dialogo;
    }

    /**
     * Crea el formulario con las etiquetas y los campos Fecha, Motivo e Importe.
     *
     * @return rejilla con el formulario.
     */
    private GridPane crearFormularioVisita() {
        selectorFechaVisita.setTooltip(new Tooltip("Fecha de la visita"));
        comboMotivo.setTooltip(new Tooltip("Motivo de la visita; se puede escribir uno nuevo"));
        campoImporte.setTooltip(new Tooltip("Importe en euros, por ejemplo 35,50"));
        GridPane formulario = new GridPane();
        formulario.setHgap(10.0);
        formulario.setVgap(10.0);
        formulario.addRow(0, crearEtiqueta("_Fecha", selectorFechaVisita), selectorFechaVisita);
        formulario.addRow(1, crearEtiqueta("_Motivo", comboMotivo), comboMotivo);
        formulario.addRow(2, crearEtiqueta("_Importe (€)", campoImporte), campoImporte);
        return formulario;
    }

    /**
     * Crea una etiqueta con mnemónico asociada a un control.
     *
     * @param texto   texto de la etiqueta con el mnemónico marcado con guion bajo.
     * @param control control al que lleva el mnemónico.
     * @return etiqueta creada.
     */
    private Label crearEtiqueta(String texto, Control control) {
        Label etiqueta = new Label(texto);
        etiqueta.setMnemonicParsing(true);
        etiqueta.setLabelFor(control);
        return etiqueta;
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
        actualizarTotales(mascota);
    }

    /**
     * Recupera la mascota seleccionada en el listado.
     *
     * @return mascota seleccionada o vacío si no hay ninguna.
     */
    private Optional<Mascota> obtenerMascotaSeleccionada() {
        return AppContext.getInstancia().obtener(AppContext.MASCOTA_SELECCIONADA).map(Mascota.class::cast);
    }

    /**
     * Comprueba los datos de la ventana y avisa al usuario si alguno no es válido.
     *
     * @return {@code true} si los datos son válidos.
     */
    private boolean validarVisita() {
        boolean camposVacios = hayCamposVaciosVisita();
        boolean importeValido = esImporteValido();
        if (camposVacios) {
            mostrarAviso("Rellene la fecha, el motivo y el importe.");
        } else if (!importeValido) {
            mostrarAviso("El importe debe ser un número, por ejemplo 35,50.");
        }
        return !camposVacios && importeValido;
    }

    /**
     * Comprueba si queda algún campo de la ventana sin rellenar.
     *
     * @return {@code true} si hay algún campo vacío.
     */
    private boolean hayCamposVaciosVisita() {
        return Optional.ofNullable(selectorFechaVisita.getValue()).isEmpty()
                || comboMotivo.getEditor().getText().isBlank()
                || campoImporte.getText().isBlank();
    }

    /**
     * Comprueba que el importe es un número con, como mucho, dos decimales.
     *
     * @return {@code true} si el importe es válido.
     */
    private boolean esImporteValido() {
        return leerTextoImporte().matches("\\d+(\\.\\d{1,2})?");
    }

    /**
     * Devuelve el texto del importe admitiendo la coma como separador decimal.
     *
     * @return texto del importe con punto decimal.
     */
    private String leerTextoImporte() {
        return campoImporte.getText().trim().replace(",", ".");
    }

    /**
     * Construye la visita con los datos de la ventana.
     *
     * @return visita nueva, sin identificador.
     */
    private Visita crearVisita() {
        Date fecha = Date.from(selectorFechaVisita.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());
        return new Visita(fecha, comboMotivo.getEditor().getText().trim(), Double.valueOf(leerTextoImporte()));
    }

    /**
     * Muestra un aviso con el mensaje indicado.
     *
     * @param mensaje texto del aviso.
     */
    private void mostrarAviso(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje);
        alerta.setTitle("Registrar visita");
        SceneNavigator.prepararVentanaEmergente(alerta);
        alerta.setHeaderText("Datos no válidos");
        alerta.showAndWait();
    }

    /**
     * Da formato de euros con dos decimales a un importe.
     *
     * @param importe importe a formatear.
     * @return importe con el símbolo del euro.
     */
    private String formatearEuros(double importe) {
        return String.format("%.2f €", importe);
    }
}
