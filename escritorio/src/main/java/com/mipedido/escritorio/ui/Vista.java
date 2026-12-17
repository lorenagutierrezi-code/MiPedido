package com.mipedido.escritorio.ui;

/** Vista de la ventana principal que sabe recargar sus datos desde la API. */
public interface Vista {

    /** Texto que se muestra en la ruta de la barra superior. */
    String ruta();

    /** Vuelve a pedir los datos a la API. */
    void recargar();

    /** Se llama cuando la vista deja de mostrarse (para detener la actualización automática). */
    default void alSalir() {
    }
}
