package com.gymmanager.client;

import javafx.application.Application;

/**
 * Punto de entrada separado de {@link App} para poder arrancar la aplicación
 * también desde un jar sin módulos (la clase principal no puede extender Application).
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
