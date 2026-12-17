package com.mipedido.escritorio;

/**
 * Punto de entrada del JAR. JavaFX exige que la clase principal no herede de Application
 * cuando se ejecuta desde el classpath (JAR único o jpackage).
 */
public final class Lanzador {

    private Lanzador() {
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
