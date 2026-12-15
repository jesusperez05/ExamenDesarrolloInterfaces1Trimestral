package com.cesur.appexamen;

import javafx.application.Application;

/**
 * Clase lanzadora de la aplicación. Delega el arranque en {@link App}.
 */
public class Launcher {

    /**
     * Inicia la aplicación JavaFX.
     *
     * @param args argumentos de línea de comandos.
     */
    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
