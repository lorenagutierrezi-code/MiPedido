package com.mipedido.escritorio.ui;

import static com.mipedido.escritorio.ui.Componentes.etiqueta;

import com.mipedido.escritorio.modelo.DetallePedido;
import com.mipedido.escritorio.modelo.EstadoPedido;
import com.mipedido.escritorio.modelo.Pedido;
import com.mipedido.escritorio.util.Formato;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

/** Detalle de un pedido y, para empleado o administrador, el cambio de estado (PATCH). */
public class VistaDetallePedido extends ScrollPane implements Vista {

    private static final List<EstadoPedido> FLUJO = List.of(
            EstadoPedido.PENDIENTE, EstadoPedido.EN_PREPARACION, EstadoPedido.LISTO, EstadoPedido.ENTREGADO);

    private final VentanaPrincipal ventana;
    private final long idPedido;
    private final String mensajeInicial;
    private final VBox contenido;
    private final Aviso aviso = new Aviso();

    public VistaDetallePedido(VentanaPrincipal ventana, long idPedido, String mensajeInicial) {
        this.ventana = ventana;
        this.idPedido = idPedido;
        this.mensajeInicial = mensajeInicial;
        getStyleClass().add("scroll-contenido");
        setFitToWidth(true);
        contenido = VentanaPrincipal.contenido(volver(), aviso, new Label("Cargando pedido…"));
        setContent(contenido);
    }

    @Override
    public String ruta() {
        return "Pedidos  /  #" + idPedido;
    }

    @Override
    public void recargar() {
        Tareas.ejecutar(() -> ventana.api().obtenerPedido(idPedido), pedido -> {
            mostrar(pedido);
            if (mensajeInicial != null) {
                aviso.exito(mensajeInicial);
            }
        }, aviso::error);
    }

    private Label volver() {
        Label volver = etiqueta("← Volver a pedidos", "enlace");
        volver.setOnMouseClicked(evento -> ventana.irAPedidos());
        return volver;
    }

    private void mostrar(Pedido pedido) {
        Label subtitulo = new Label("Creado el " + Formato.fecha(pedido.creadoEn())
                + "  ·  Cliente: " + pedido.nombreCliente());
        HBox estadoGrande = Componentes.estado(pedido.estado());

        VBox principal = new VBox(18, tablaProductos(pedido), observaciones(pedido));
        HBox.setHgrow(principal, Priority.ALWAYS);

        HBox cuerpo = new HBox(20, principal);
        if (ventana.rol().puedeCambiarEstados()) {
            cuerpo.getChildren().add(gestion(pedido));
        }

        contenido.getChildren().setAll(volver(),
                Componentes.encabezado("DETALLE DEL PEDIDO", "Pedido #" + pedido.id(), subtitulo, estadoGrande),
                aviso, avance(pedido.estado()), cuerpo);
    }

    /** Línea de avance pendiente → en preparación → listo → entregado. */
    private HBox avance(EstadoPedido actual) {
        HBox linea = new HBox(10);
        linea.setAlignment(Pos.CENTER_LEFT);
        linea.getStyleClass().add("superficie");
        if (actual == EstadoPedido.CANCELADO) {
            linea.getChildren().add(Componentes.indicador("Este pedido fue cancelado.", "punto-cancelado"));
            return linea;
        }
        int posicion = FLUJO.indexOf(actual);
        for (int i = 0; i < FLUJO.size(); i++) {
            Circle marca = new Circle(5);
            marca.getStyleClass().add("paso-marca");
            HBox paso = new HBox(marca, etiqueta(FLUJO.get(i).etiqueta(), "paso-texto"));
            paso.getStyleClass().add("paso");
            if (i < posicion || (i == posicion && actual == EstadoPedido.ENTREGADO)) {
                paso.getStyleClass().add("hecho");
            } else if (i == posicion) {
                paso.getStyleClass().add("actual");
            }
            linea.getChildren().add(paso);
            if (i < FLUJO.size() - 1) {
                Region union = new Region();
                union.getStyleClass().add("paso-linea");
                if (i < posicion) {
                    union.getStyleClass().add("hecho");
                }
                HBox.setHgrow(union, Priority.ALWAYS);
                linea.getChildren().add(union);
            }
        }
        return linea;
    }

    private VBox tablaProductos(Pedido pedido) {
        TableView<DetallePedido> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.getColumns().addAll(List.of(
                Componentes.<DetallePedido>columna("PRODUCTO", DetallePedido::nombreProducto, 260),
                Componentes.<DetallePedido>columna("CANTIDAD", d -> String.valueOf(d.cantidad()), 90),
                Componentes.aLaDerecha(Componentes.<DetallePedido>columna("PRECIO",
                        d -> Formato.moneda(d.precioUnitario()), 110)),
                Componentes.aLaDerecha(Componentes.<DetallePedido>columnaGrafica("SUBTOTAL",
                        d -> etiqueta(Formato.moneda(d.subtotal()), "dinero"), 120))));
        tabla.getItems().setAll(pedido.detalles());
        tabla.setPlaceholder(new Label("Este pedido no tiene productos."));
        tabla.setFixedCellSize(46);
        tabla.setPrefHeight(46 * Math.max(1, pedido.detalles().size()) + 42);
        tabla.setMinHeight(Region.USE_PREF_SIZE);

        HBox total = new HBox(etiqueta("Total", "medio"), Componentes.espacio(),
                etiqueta(Formato.moneda(pedido.total()) + " COP", "titulo-seccion"));
        total.setAlignment(Pos.CENTER_LEFT);
        total.setStyle("-fx-padding: 14 8 0 8;");

        VBox caja = new VBox(12, etiqueta("Productos solicitados", "titulo-seccion"), tabla, total);
        caja.getStyleClass().add("superficie");
        return caja;
    }

    private VBox observaciones(Pedido pedido) {
        String texto = pedido.observaciones().isBlank() ? "Sin observaciones." : pedido.observaciones();
        Label nota = new Label(texto);
        nota.setWrapText(true);
        if (pedido.observaciones().isBlank()) {
            nota.getStyleClass().add("gris");
        }
        VBox caja = new VBox(8, etiqueta("Observaciones", "titulo-seccion"), nota);
        caja.getStyleClass().add("superficie");
        return caja;
    }

    /** Panel lateral para el mostrador: avanzar al siguiente estado o elegir uno. */
    private VBox gestion(Pedido pedido) {
        VBox panel = new VBox(12);
        panel.getStyleClass().add("superficie");
        panel.setPrefWidth(300);
        panel.setMinWidth(280);
        panel.setMaxWidth(320);
        panel.getChildren().addAll(etiqueta("GESTIÓN", "antetitulo"),
                etiqueta("Actualizar pedido", "titulo-seccion"),
                wrap(etiqueta("Cambia el estado para que el equipo y el cliente puedan hacer seguimiento.", "subtitulo")));

        if (!pedido.estado().esFinal()) {
            EstadoPedido siguiente = pedido.estado().siguiente();
            Button avanzar = Componentes.primario("Marcar como " + siguiente.etiqueta().toLowerCase(),
                    () -> cambiar(pedido, siguiente));
            avanzar.setMaxWidth(Double.MAX_VALUE);
            panel.getChildren().add(avanzar);
        }

        ComboBox<EstadoPedido> selector = new ComboBox<>();
        selector.getItems().setAll(EstadoPedido.values());
        selector.setValue(pedido.estado());
        selector.setMaxWidth(Double.MAX_VALUE);
        Button guardar = Componentes.secundario("Guardar estado", () -> cambiar(pedido, selector.getValue()));
        guardar.setMaxWidth(Double.MAX_VALUE);
        guardar.disableProperty().bind(selector.valueProperty().isEqualTo(pedido.estado()));

        panel.getChildren().addAll(Componentes.separador(),
                etiqueta("Otro estado", "etiqueta-campo"), selector, guardar);

        if (pedido.estado() != EstadoPedido.CANCELADO && pedido.estado() != EstadoPedido.ENTREGADO) {
            Button cancelar = Componentes.boton("Cancelar pedido", "boton-peligro", () -> {
                if (confirmar("¿Cancelar el pedido #" + pedido.id() + "?",
                        "El cliente verá el pedido como cancelado.")) {
                    cambiar(pedido, EstadoPedido.CANCELADO);
                }
            });
            panel.getChildren().addAll(Componentes.separador(), cancelar);
        }
        return panel;
    }

    private void cambiar(Pedido pedido, EstadoPedido nuevo) {
        if (nuevo == null || nuevo == pedido.estado()) {
            return;
        }
        aviso.limpiar();
        Tareas.ejecutar(() -> ventana.api().cambiarEstado(pedido.id(), nuevo), actualizado -> {
            mostrar(actualizado);
            aviso.exito("El pedido #" + actualizado.id() + " ahora está " + actualizado.estado().etiqueta().toLowerCase() + ".");
        }, aviso::error);
    }

    private boolean confirmar(String titulo, String detalle) {
        ButtonType si = new ButtonType("Sí, cancelar", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("Volver", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.NONE, detalle, si, no);
        alerta.setTitle("MiPedido");
        alerta.setHeaderText(titulo);
        alerta.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());
        alerta.initOwner(getScene().getWindow());
        return alerta.showAndWait().filter(si::equals).isPresent();
    }

    private static Label wrap(Label etiqueta) {
        etiqueta.setWrapText(true);
        return etiqueta;
    }
}
