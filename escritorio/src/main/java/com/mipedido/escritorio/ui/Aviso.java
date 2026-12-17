package com.mipedido.escritorio.ui;

import javafx.animation.PauseTransition;
import javafx.scene.control.Label;
import javafx.util.Duration;

/** Mensaje en línea (error, éxito o información) que se oculta cuando no hay texto. */
public class Aviso extends Label {

    private final PauseTransition ocultar = new PauseTransition(Duration.seconds(5));

    public Aviso() {
        getStyleClass().add("aviso");
        setWrapText(true);
        limpiar();
        ocultar.setOnFinished(evento -> limpiar());
    }

    public void error(String mensaje) {
        mostrar(mensaje, "aviso-error", false);
    }

    public void exito(String mensaje) {
        mostrar(mensaje, "aviso-exito", true);
    }

    public void info(String mensaje) {
        mostrar(mensaje, "aviso-info", false);
    }

    public void limpiar() {
        ocultar.stop();
        setText("");
        setVisible(false);
        setManaged(false);
    }

    private void mostrar(String mensaje, String clase, boolean temporal) {
        ocultar.stop();
        getStyleClass().removeAll("aviso-error", "aviso-exito", "aviso-info");
        getStyleClass().add(clase);
        setText(mensaje);
        setVisible(true);
        setManaged(true);
        if (temporal) {
            ocultar.playFromStart();
        }
    }
}
