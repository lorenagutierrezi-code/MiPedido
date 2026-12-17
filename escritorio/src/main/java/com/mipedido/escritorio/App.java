package com.mipedido.escritorio;

import com.mipedido.escritorio.api.ApiCliente;
import com.mipedido.escritorio.modelo.Sesion;
import com.mipedido.escritorio.ui.Tareas;
import com.mipedido.escritorio.ui.VentanaPrincipal;
import com.mipedido.escritorio.ui.VistaLogin;
import java.io.InputStream;
import java.util.List;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/** Aplicación de escritorio de MiPedido: inicio de sesión y ventana principal. */
public class App extends Application {

    private static final List<String> FUENTES =
            List.of("Inter-Regular.ttf", "Inter-Medium.ttf", "Inter-SemiBold.ttf");

    private Stage ventana;
    private Scene escena;
    private ApiCliente api;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage ventana) {
        this.ventana = ventana;
        cargarFuentes();
        Tareas.alExpirarSesion(this::mostrarLogin);

        escena = new Scene(new VistaLogin(this::alIniciarSesion, null), 1240, 780);
        escena.getStylesheets().add(getClass().getResource("estilos.css").toExternalForm());

        ventana.setTitle("MiPedido");
        ventana.setMinWidth(1040);
        ventana.setMinHeight(660);
        InputStream icono = getClass().getResourceAsStream("icono.png");
        if (icono != null) {
            ventana.getIcons().add(new Image(icono));
        }
        ventana.setScene(escena);
        ventana.show();
    }

    @Override
    public void stop() {
        if (api != null) {
            api.cerrarSesion();
        }
    }

    private void alIniciarSesion(ApiCliente api, Sesion sesion) {
        this.api = api;
        cambiarRaiz(new VentanaPrincipal(api, sesion, this::cerrarSesion));
    }

    private void cerrarSesion() {
        ApiCliente actual = api;
        api = null;
        Tareas.ejecutar(() -> {
            actual.cerrarSesion();
            return null;
        }, nada -> { }, error -> { });
        mostrarLogin(null);
    }

    private void mostrarLogin(String mensaje) {
        api = null;
        cambiarRaiz(new VistaLogin(this::alIniciarSesion, mensaje));
    }

    private void cambiarRaiz(Parent raiz) {
        escena.setRoot(raiz);
        ventana.setTitle("MiPedido");
    }

    private void cargarFuentes() {
        for (String archivo : FUENTES) {
            try (InputStream fuente = getClass().getResourceAsStream("fuentes/" + archivo)) {
                if (fuente != null) {
                    Font.loadFont(fuente, 13);
                }
            } catch (java.io.IOException ignorada) {
                // Si falla, JavaFX usa la fuente del sistema.
            }
        }
    }
}
