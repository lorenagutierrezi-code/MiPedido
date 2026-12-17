package com.mipedido.escritorio.ui;

import static com.mipedido.escritorio.ui.Componentes.espacio;
import static com.mipedido.escritorio.ui.Componentes.etiqueta;

import com.mipedido.escritorio.api.ApiCliente;
import com.mipedido.escritorio.modelo.Sesion;
import com.mipedido.escritorio.util.Configuracion;
import java.util.function.BiConsumer;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Pantalla de inicio de sesión contra POST /api/login/. */
public class VistaLogin extends BorderPane {

    private final BiConsumer<ApiCliente, Sesion> alEntrar;
    private final TextField usuario = new TextField(Configuracion.ultimoUsuario());
    private final PasswordField clave = new PasswordField();
    private final Aviso aviso = new Aviso();
    private final Button entrar;

    public VistaLogin(BiConsumer<ApiCliente, Sesion> alEntrar, String mensaje) {
        this.alEntrar = alEntrar;
        getStyleClass().add("login-fondo");

        setLeft(lateral());

        usuario.setPromptText("Tu usuario");
        clave.setPromptText("Tu contraseña");
        entrar = Componentes.primario("Iniciar sesión", this::iniciar);
        entrar.getStyleClass().add("boton-ancho");
        entrar.setDefaultButton(true);


        Label titulo = etiqueta("Inicia sesión", "titulo");
        Label subtitulo = etiqueta("Usa la misma cuenta del sistema MiPedido.", "subtitulo");

        VBox formulario = new VBox(
                titulo, subtitulo, espacioFijo(18), aviso,
                etiqueta("Usuario", "etiqueta-campo"), usuario, espacioFijo(8),
                etiqueta("Contraseña", "etiqueta-campo"), clave, espacioFijo(14),
                entrar);
        formulario.getStyleClass().add("login-formulario");
        formulario.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        VBox.setMargin(aviso, new Insets(0, 0, 10, 0));

        StackPane centro = new StackPane(formulario);
        centro.setAlignment(Pos.CENTER);
        centro.setPadding(new Insets(40));
        setCenter(centro);

        if (mensaje != null) {
            aviso.info(mensaje);
        }
        Platform.runLater(() -> (usuario.getText().isBlank() ? usuario : clave).requestFocus());
    }

    private VBox lateral() {
        Label icono = etiqueta("M", "marca-icono");
        icono.setMinSize(32, 32);
        VBox nombres = new VBox(1, etiqueta("MiPedido", "marca-nombre"), etiqueta("Escritorio", "marca-detalle"));
        HBox marca = new HBox(11, icono, nombres);
        marca.setAlignment(Pos.CENTER_LEFT);

        Label lema = etiqueta("Los pedidos de la cafetería, en orden y a tiempo.", "login-lema");
        Label texto = etiqueta("Consulta el menú, sigue cada pedido y actualiza su estado desde el mostrador. "
                + "La app trabaja con la misma información del panel web.", "login-texto");
        VBox lateral = new VBox(marca, espacio(), lema, texto, espacioFijo(28),
                etiqueta("ACA Calidad de Software · 2026", "login-pie"));
        lateral.getStyleClass().add("login-lateral");
        lateral.setSpacing(14);
        return lateral;
    }

    private static javafx.scene.layout.Region espacioFijo(double alto) {
        javafx.scene.layout.Region espacio = new javafx.scene.layout.Region();
        espacio.setMinHeight(alto);
        return espacio;
    }

    private void iniciar() {
        aviso.limpiar();
        String nombre = usuario.getText().trim();
        String contrasena = clave.getText();
        if (nombre.isEmpty() || contrasena.isEmpty()) {
            aviso.error("Escribe tu usuario y tu contraseña.");
            return;
        }
        ApiCliente api = new ApiCliente(Configuracion.servidor());
        ocupado(true);
        // El plan gratuito de Render "duerme" el servidor; la primera petición puede tardar.
        PauseTransition espera = new PauseTransition(Duration.seconds(5));
        espera.setOnFinished(evento -> aviso.info("Conectando con el servidor. La primera vez del día puede tardar hasta un minuto."));
        espera.play();
        Tareas.ejecutar(() -> api.iniciarSesion(nombre, contrasena), sesion -> {
            espera.stop();
            Configuracion.guardarUltimoUsuario(nombre);
            alEntrar.accept(api, sesion);
        }, error -> {
            espera.stop();
            ocupado(false);
            aviso.error(error);
            clave.selectAll();
            clave.requestFocus();
        });
    }

    private void ocupado(boolean si) {
        entrar.setDisable(si);
        entrar.setText(si ? "Conectando…" : "Iniciar sesión");
        usuario.setDisable(si);
        clave.setDisable(si);
    }
}
