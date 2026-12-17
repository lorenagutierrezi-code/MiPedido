package com.mipedido.escritorio.ui;

import static com.mipedido.escritorio.ui.Componentes.espacio;
import static com.mipedido.escritorio.ui.Componentes.etiqueta;

import com.mipedido.escritorio.api.ApiCliente;
import com.mipedido.escritorio.modelo.Rol;
import com.mipedido.escritorio.modelo.Sesion;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

/** Estructura de la app: barra lateral, barra superior y la vista activa. */
public class VentanaPrincipal extends BorderPane {

    private final ApiCliente api;
    private final Sesion sesion;
    private final Map<String, Button> menu = new LinkedHashMap<>();
    private final Label rutaActual = etiqueta("", "ruta-actual");
    private Vista vistaActual;
    private HBox barraSuperior;

    public VentanaPrincipal(ApiCliente api, Sesion sesion, Runnable alCerrarSesion) {
        this.api = api;
        this.sesion = sesion;
        setLeft(barraLateral(alCerrarSesion));
        barraSuperior = barraSuperior();
        irAResumen();
    }

    public ApiCliente api() {
        return api;
    }

    public Sesion sesion() {
        return sesion;
    }

    public Rol rol() {
        return sesion.rol();
    }

    // ---- Navegación ----

    public void irAResumen() {
        mostrar("resumen", () -> new VistaResumen(this));
    }

    public void irAProductos() {
        mostrar("productos", () -> new VistaProductos(this));
    }

    public void irAPedidos() {
        mostrar("pedidos", () -> new VistaPedidos(this));
    }

    public void irANuevoPedido() {
        mostrar("nuevo", () -> new VistaNuevoPedido(this));
    }

    public void irADetalle(long idPedido, String mensajeExito) {
        mostrar("pedidos", () -> new VistaDetallePedido(this, idPedido, mensajeExito));
    }

    private void mostrar(String opcion, Supplier<? extends Node> fabrica) {
        if (vistaActual != null) {
            vistaActual.alSalir();
        }
        Node nodo = fabrica.get();
        vistaActual = (Vista) nodo;
        rutaActual.setText(vistaActual.ruta());
        menu.forEach((clave, boton) -> boton.getStyleClass().remove("activo"));
        Button activo = menu.get(opcion);
        if (activo != null) {
            activo.getStyleClass().add("activo");
        }
        VBox centro = new VBox(barraSuperior, nodo);
        VBox.setVgrow(nodo, javafx.scene.layout.Priority.ALWAYS);
        setCenter(centro);
        vistaActual.recargar();
    }

    // ---- Estructura ----

    private VBox barraLateral(Runnable alCerrarSesion) {
        Label icono = etiqueta("M", "marca-icono");
        VBox nombres = new VBox(1, etiqueta("MiPedido", "marca-nombre"),
                etiqueta("Escritorio · " + sesion.rol().etiqueta(), "marca-detalle"));
        HBox marca = new HBox(icono, nombres);
        marca.getStyleClass().add("marca");

        VBox lateral = new VBox(marca, etiqueta("MENÚ", "menu-titulo"));
        lateral.getStyleClass().add("barra-lateral");

        agregarOpcion(lateral, "resumen", "Resumen", this::irAResumen);
        agregarOpcion(lateral, "productos", rol() == Rol.CLIENTE ? "Menú" : "Productos", this::irAProductos);
        agregarOpcion(lateral, "pedidos", rol() == Rol.CLIENTE ? "Mis pedidos" : "Pedidos", this::irAPedidos);
        if (rol().puedeHacerPedidos()) {
            agregarOpcion(lateral, "nuevo", "Nuevo pedido", this::irANuevoPedido);
        }

        Circle punto = new Circle(3.5);
        punto.getStyleClass().add("punto-en-linea");
        HBox conexion = new HBox(punto, new Label("Conectado a " + host(api.urlBase())));
        conexion.getStyleClass().add("estado-conexion");

        Button salir = new Button("Cerrar sesión");
        salir.getStyleClass().setAll("nav-item");
        salir.setOnAction(evento -> {
            if (vistaActual != null) {
                vistaActual.alSalir();
            }
            alCerrarSesion.run();
        });

        lateral.getChildren().addAll(espacio(), conexion, salir);
        return lateral;
    }

    private void agregarOpcion(VBox lateral, String clave, String texto, Runnable accion) {
        Button boton = new Button(texto);
        boton.getStyleClass().setAll("nav-item");
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setOnAction(evento -> accion.run());
        menu.put(clave, boton);
        lateral.getChildren().add(boton);
    }

    private HBox barraSuperior() {
        Label inicial = etiqueta(sesion.usuario().substring(0, 1).toUpperCase(), "avatar");
        VBox datos = new VBox(0, etiqueta(sesion.usuario(), "usuario-nombre"),
                etiqueta(sesion.rol().etiqueta(), "usuario-rol"));
        datos.setAlignment(Pos.CENTER_LEFT);
        HBox usuario = new HBox(9, inicial, datos);
        usuario.setAlignment(Pos.CENTER_LEFT);

        HBox barra = new HBox(etiqueta("MiPedido  /", "ruta"), rutaActual, espacio(), usuario);
        barra.getStyleClass().add("barra-superior");
        return barra;
    }

    private static String host(String url) {
        try {
            URI uri = URI.create(url);
            return uri.getPort() > 0 ? uri.getHost() + ":" + uri.getPort() : uri.getHost();
        } catch (IllegalArgumentException e) {
            return url;
        }
    }

    /** Envuelve el contenido de una vista con el margen estándar. */
    static VBox contenido(Node... hijos) {
        VBox caja = new VBox(hijos);
        caja.getStyleClass().add("contenido");
        return caja;
    }

    static Region crecer(Region region) {
        VBox.setVgrow(region, javafx.scene.layout.Priority.ALWAYS);
        return region;
    }
}
