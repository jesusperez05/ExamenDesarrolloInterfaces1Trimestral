package com.cesur.appexamen;

import com.cesur.appexamen.common.SceneNavigator;
import com.cesur.appexamen.data.MascotaMemoriaDAO;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Clase principal de la aplicación JavaFX. Prepara la navegación y muestra la primera vista.
 */
public class App extends Application {

    /**
     * Pone el logo como icono de la ventana, configura el navegador de escenas y muestra la vista principal.
     *
     * @param escenario escenario principal proporcionado por JavaFX.
     */
    @Override
    public void start(Stage escenario) {
        escenario.getIcons().add(new Image(App.class.getResource("imagenes/logo.png").toExternalForm()));
        SceneNavigator.inicializar(escenario, new MascotaMemoriaDAO());
        SceneNavigator.navegarA("main-view.fxml", "Clínica veterinaria");
        escenario.show();
    }
}
