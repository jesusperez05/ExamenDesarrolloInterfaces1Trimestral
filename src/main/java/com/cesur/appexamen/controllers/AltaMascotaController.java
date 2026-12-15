package com.cesur.appexamen.controllers;

import com.cesur.appexamen.common.SceneNavigator;
import com.cesur.appexamen.data.MascotaDAO;
import com.cesur.appexamen.models.Mascota;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

import java.net.URL;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controlador de la vista de alta de mascota.
 */
public class AltaMascotaController implements Initializable {

    /**
     * Acceso a los datos de las mascotas.
     */
    private final MascotaDAO mascotaDAO;

    /**
     * Campo con el nombre de la mascota.
     */
    @FXML
    private TextField campoNombre;

    /**
     * Desplegable con la especie de la mascota.
     */
    @FXML
    private ComboBox<String> comboEspecie;

    /**
     * Selector de la fecha de nacimiento.
     */
    @FXML
    private DatePicker selectorFechaNacimiento;

    /**
     * Campo con el nombre del dueño.
     */
    @FXML
    private TextField campoDueno;

    /**
     * Campo con el teléfono del dueño.
     */
    @FXML
    private TextField campoTelefono;

    /**
     * Botón que guarda la mascota.
     */
    @FXML
    private Button btnAceptar;

    /**
     * Botón que vuelve al listado sin guardar.
     */
    @FXML
    private Button btnCancelar;

    /**
     * Crea el controlador con el acceso a datos de mascotas.
     *
     * @param mascotaDAO DAO de mascotas.
     */
    public AltaMascotaController(MascotaDAO mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
    }

    /**
     * Carga las especies en el desplegable.
     *
     * @param url    ubicación del FXML.
     * @param bundle recursos de internacionalización.
     */
    @Override
    public void initialize(URL url, ResourceBundle bundle) {
        comboEspecie.getItems().setAll(Mascota.ESPECIES);
    }

    /**
     * Valida el formulario, guarda la mascota y vuelve a la ventana principal.
     * Si algún dato no es válido, avisa al usuario y no guarda.
     *
     * @param evento evento generado al pulsar el botón Aceptar.
     */
    @FXML
    private void guardarMascota(ActionEvent evento) {
        boolean camposVacios = hayCamposVacios();
        boolean telefonoValido = esTelefonoValido();
        if (camposVacios) {
            mostrarAviso("Rellene todos los campos del formulario.");
        } else if (!telefonoValido) {
            mostrarAviso("El teléfono sólo admite números (máximo 9 cifras).");
        } else {
            mascotaDAO.insertar(crearMascota());
            volverAlListado();
        }
    }

    /**
     * Vuelve a la ventana principal sin guardar.
     *
     * @param evento evento generado al pulsar el botón Cancelar.
     */
    @FXML
    private void cancelarAlta(ActionEvent evento) {
        volverAlListado();
    }

    /**
     * Comprueba si queda algún campo del formulario sin rellenar.
     *
     * @return {@code true} si hay algún campo vacío.
     */
    private boolean hayCamposVacios() {
        return campoNombre.getText().isBlank()
                || comboEspecie.getEditor().getText().isBlank()
                || Optional.ofNullable(selectorFechaNacimiento.getValue()).isEmpty()
                || campoDueno.getText().isBlank()
                || campoTelefono.getText().isBlank();
    }

    /**
     * Comprueba que el teléfono sólo contiene números (como máximo 9).
     *
     * @return {@code true} si el teléfono es válido.
     */
    private boolean esTelefonoValido() {
        return campoTelefono.getText().trim().matches("\\d{1,9}");
    }

    /**
     * Construye la mascota con los datos del formulario.
     *
     * @return mascota nueva, sin identificador ni visitas.
     */
    private Mascota crearMascota() {
        Date fechaNacimiento = Date.from(selectorFechaNacimiento.getValue()
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
        return new Mascota(campoNombre.getText().trim(), comboEspecie.getEditor().getText().trim(), fechaNacimiento,
                campoDueno.getText().trim(), Integer.valueOf(campoTelefono.getText().trim()));
    }

    /**
     * Muestra un aviso con el mensaje indicado.
     *
     * @param mensaje texto del aviso.
     */
    private void mostrarAviso(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje);
        alerta.setTitle("Alta de mascota");
        SceneNavigator.prepararVentanaEmergente(alerta);
        alerta.setHeaderText("Datos no válidos");
        alerta.showAndWait();
    }

    /**
     * Navega a la ventana principal.
     */
    private void volverAlListado() {
        SceneNavigator.navegarA("main-view.fxml", "Clínica veterinaria");
    }
}
