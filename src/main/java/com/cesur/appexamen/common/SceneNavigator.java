package com.cesur.appexamen.common;

import com.cesur.appexamen.App;
import com.cesur.appexamen.controllers.AltaMascotaController;
import com.cesur.appexamen.controllers.FichaMascotaController;
import com.cesur.appexamen.controllers.MainController;
import com.cesur.appexamen.data.MascotaDAO;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Dialog;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Centraliza la navegación entre las vistas FXML cambiando la escena del escenario principal.
 */
public class SceneNavigator {

    /**
     * Escenario principal de la aplicación.
     */
    private static Stage escenario;

    /**
     * Acceso a datos de mascotas que se inyecta en los controladores.
     */
    private static MascotaDAO mascotaDAO;

    /**
     * Registra el escenario principal y las dependencias de los controladores.
     *
     * @param escenarioPrincipal escenario principal de la aplicación.
     * @param daoMascotas        DAO de mascotas compartido por las vistas.
     */
    public static void inicializar(Stage escenarioPrincipal, MascotaDAO daoMascotas) {
        escenario = escenarioPrincipal;
        mascotaDAO = daoMascotas;
    }

    /**
     * Carga la vista indicada, crea su controlador con sus dependencias y la muestra.
     *
     * @param vista  nombre del fichero FXML dentro de {@code views/}.
     * @param titulo título de la ventana.
     * @throws IllegalStateException si la vista no se puede cargar.
     */
    public static void navegarA(String vista, String titulo) {
        FXMLLoader cargador = new FXMLLoader(App.class.getResource("views/" + vista));
        cargador.setControllerFactory(tipo -> crearControlador(vista));
        try {
            Scene escena = new Scene(cargador.load());
            escenario.setTitle(titulo);
            escenario.setScene(escena);
        } catch (IOException excepcion) {
            throw new IllegalStateException("No se ha podido cargar la vista " + vista, excepcion);
        }
    }

    /**
     * Prepara una ventana emergente (diálogo o alerta) para que siga el manual de estilo:
     * la coloca sobre la ventana principal, le pone el logo como icono y le aplica la hoja de estilos.
     *
     * @param dialogo ventana emergente a preparar.
     */
    public static void prepararVentanaEmergente(Dialog<?> dialogo) {
        dialogo.initOwner(escenario);
        Stage ventana = (Stage) dialogo.getDialogPane().getScene().getWindow();
        ventana.getIcons().setAll(escenario.getIcons());
        dialogo.getDialogPane().getStylesheets().add(App.class.getResource("style.css").toExternalForm());
    }

    /**
     * Crea el controlador correspondiente a la vista indicada.
     *
     * @param vista nombre del fichero FXML.
     * @return controlador de la vista.
     * @throws IllegalArgumentException si la vista no está registrada.
     */
    private static Object crearControlador(String vista) {
        return switch (vista) {
            case "main-view.fxml" -> new MainController(mascotaDAO);
            case "altamascota-view.fxml" -> new AltaMascotaController(mascotaDAO);
            case "fichamascota-view.fxml" -> new FichaMascotaController(mascotaDAO);
            default -> throw new IllegalArgumentException("Vista no soportada: " + vista);
        };
    }
}
