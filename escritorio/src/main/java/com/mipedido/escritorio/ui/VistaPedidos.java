package com.mipedido.escritorio.ui;

import com.mipedido.escritorio.modelo.EstadoPedido;
import com.mipedido.escritorio.modelo.Pedido;
import com.mipedido.escritorio.modelo.Rol;
import com.mipedido.escritorio.util.Formato;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Lista de pedidos con filtro por estado, igual que /pedidos/ del panel web. */
public class VistaPedidos extends VBox implements Vista {

    private static final Duration INTERVALO_ACTUALIZACION = Duration.seconds(30);

    private final VentanaPrincipal ventana;
    private final TableView<Pedido> tabla = TablaPedidos.crear(true);
    private final Map<EstadoPedido, Button> filtros = new LinkedHashMap<>();
    private final Button filtroTodos;
    private final TextField busqueda = new TextField();
    private final Label subtitulo = new Label("Cargando…");
    private final Aviso aviso = new Aviso();
    private final Timeline actualizacion;
    private List<Pedido> pedidos = List.of();
    private EstadoPedido filtro;

    public VistaPedidos(VentanaPrincipal ventana) {
        this.ventana = ventana;
        boolean cliente = ventana.rol() == Rol.CLIENTE;

        busqueda.setPromptText(cliente ? "Buscar por número o producto" : "Buscar por número, cliente o producto");
        busqueda.getStyleClass().add("campo-busqueda");
        busqueda.textProperty().addListener((obs, antes, ahora) -> aplicarFiltro());

        HBox barraFiltros = new HBox();
        barraFiltros.getStyleClass().add("filtros");
        filtroTodos = botonFiltro("Todos", null);
        barraFiltros.getChildren().add(filtroTodos);
        for (EstadoPedido estado : EstadoPedido.values()) {
            Button boton = botonFiltro(estado.etiqueta(), estado);
            filtros.put(estado, boton);
            barraFiltros.getChildren().add(boton);
        }

        tabla.setPlaceholder(new Label("No hay pedidos con este filtro."));
        TablaPedidos.alAbrir(tabla, pedido -> ventana.irADetalle(pedido.id(), null));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        List<javafx.scene.Node> acciones = new ArrayList<>(List.of(busqueda,
                Componentes.secundario("Actualizar", this::recargar)));
        if (ventana.rol().puedeHacerPedidos()) {
            acciones.add(Componentes.primario("Nuevo pedido", ventana::irANuevoPedido));
        }
        VBox contenido = VentanaPrincipal.contenido(
                Componentes.encabezado("PEDIDOS", cliente ? "Mis pedidos" : "Pedidos", subtitulo,
                        acciones.toArray(javafx.scene.Node[]::new)),
                aviso, barraFiltros, tabla);
        VBox.setVgrow(contenido, Priority.ALWAYS);
        getChildren().add(contenido);

        // El mostrador ve los pedidos nuevos sin tener que pulsar "Actualizar".
        actualizacion = new Timeline(new KeyFrame(INTERVALO_ACTUALIZACION, evento -> cargar(false)));
        actualizacion.setCycleCount(Timeline.INDEFINITE);
        if (ventana.rol().puedeCambiarEstados()) {
            actualizacion.play();
        }
        marcarFiltro();
    }

    @Override
    public String ruta() {
        return ventana.rol() == Rol.CLIENTE ? "Mis pedidos" : "Pedidos";
    }

    @Override
    public void recargar() {
        cargar(true);
    }

    @Override
    public void alSalir() {
        actualizacion.stop();
    }

    private void cargar(boolean mostrarErrores) {
        if (mostrarErrores) {
            aviso.limpiar();
        }
        Tareas.ejecutar(() -> ventana.api().listarPedidos(), lista -> {
            pedidos = lista;
            aplicarFiltro();
            String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT));
            subtitulo.setText(lista.size() + (lista.size() == 1 ? " pedido" : " pedidos") + " · actualizado a las " + hora);
        }, error -> {
            if (mostrarErrores) {
                aviso.error(error);
            }
        });
    }

    private Button botonFiltro(String texto, EstadoPedido estado) {
        Button boton = new Button(texto);
        boton.getStyleClass().setAll("filtro");
        boton.setOnAction(evento -> {
            filtro = estado;
            marcarFiltro();
            aplicarFiltro();
        });
        return boton;
    }

    private void marcarFiltro() {
        filtroTodos.getStyleClass().remove("activo");
        filtros.values().forEach(b -> b.getStyleClass().remove("activo"));
        (filtro == null ? filtroTodos : filtros.get(filtro)).getStyleClass().add("activo");
    }

    private void aplicarFiltro() {
        String texto = busqueda.getText() == null ? "" : busqueda.getText().trim().toLowerCase(Locale.ROOT);
        Pedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        List<Pedido> visibles = pedidos.stream()
                .filter(p -> filtro == null || p.estado() == filtro)
                .filter(p -> texto.isEmpty() || coincide(p, texto))
                .toList();
        tabla.getItems().setAll(visibles);
        if (seleccionado != null) {
            visibles.stream().filter(p -> p.id() == seleccionado.id()).findFirst()
                    .ifPresent(p -> tabla.getSelectionModel().select(p));
        }
        filtroTodos.setText("Todos  " + pedidos.size());
        filtros.forEach((estado, boton) -> boton.setText(estado.etiqueta() + "  "
                + pedidos.stream().filter(p -> p.estado() == estado).count()));
    }

    private static boolean coincide(Pedido pedido, String texto) {
        String numero = texto.startsWith("#") ? texto.substring(1) : texto;
        return String.valueOf(pedido.id()).equals(numero)
                || pedido.nombreCliente().toLowerCase(Locale.ROOT).contains(texto)
                || pedido.detalles().stream()
                .anyMatch(d -> d.nombreProducto().toLowerCase(Locale.ROOT).contains(texto))
                || Formato.fecha(pedido.creadoEn()).toLowerCase(Locale.ROOT).contains(texto);
    }
}
