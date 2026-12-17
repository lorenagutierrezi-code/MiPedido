package com.mipedido.escritorio.ui;

import static com.mipedido.escritorio.ui.Componentes.etiqueta;

import com.mipedido.escritorio.modelo.ItemPedido;
import com.mipedido.escritorio.modelo.Producto;
import com.mipedido.escritorio.util.Formato;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** El cliente arma un pedido con productos activos y lo envía con POST /api/pedidos/. */
public class VistaNuevoPedido extends ScrollPane implements Vista {

    private static final int MAXIMO_POR_PRODUCTO = 20;

    private final VentanaPrincipal ventana;
    private final VBox listaProductos = new VBox();
    private final Map<Producto, Spinner<Integer>> cantidades = new LinkedHashMap<>();
    private final Label resumen = etiqueta("Aún no has elegido productos.", "subtitulo");
    private final Label total = etiqueta(Formato.moneda(BigDecimal.ZERO), "metrica-valor");
    private final TextArea observaciones = new TextArea();
    private final Button enviar;
    private final Aviso aviso = new Aviso();

    public VistaNuevoPedido(VentanaPrincipal ventana) {
        this.ventana = ventana;
        getStyleClass().add("scroll-contenido");
        setFitToWidth(true);

        listaProductos.getStyleClass().add("superficie-plana");
        HBox.setHgrow(listaProductos, Priority.ALWAYS);

        observaciones.setPromptText("Ej. sin azúcar, para llevar");
        observaciones.setPrefRowCount(3);
        observaciones.setWrapText(true);
        enviar = Componentes.primario("Enviar pedido", this::enviar);
        enviar.setMaxWidth(Double.MAX_VALUE);
        enviar.setDisable(true);

        VBox panel = new VBox(10, etiqueta("TU PEDIDO", "antetitulo"), resumen, Componentes.separador(),
                etiqueta("Total", "metrica-nombre"), total, Componentes.separador(),
                etiqueta("Observaciones", "etiqueta-campo"), observaciones, enviar);
        panel.getStyleClass().add("superficie");
        panel.setPrefWidth(300);
        panel.setMinWidth(280);

        HBox cuerpo = new HBox(20, listaProductos, panel);
        cuerpo.setAlignment(Pos.TOP_LEFT);
        cuerpo.setFillHeight(false);

        setContent(VentanaPrincipal.contenido(
                Componentes.encabezado("NUEVO PEDIDO", "Arma tu pedido",
                        new Label("Elige los productos y la cantidad. El precio se toma del menú vigente.")),
                aviso, cuerpo));
    }

    @Override
    public String ruta() {
        return "Nuevo pedido";
    }

    @Override
    public void recargar() {
        Tareas.ejecutar(() -> ventana.api().listarProductos(), this::mostrar, aviso::error);
    }

    private void mostrar(List<Producto> productos) {
        cantidades.clear();
        listaProductos.getChildren().clear();
        List<Producto> activos = productos.stream().filter(Producto::activo).toList();
        if (activos.isEmpty()) {
            Label vacio = etiqueta("No hay productos disponibles en este momento.", "subtitulo");
            vacio.setStyle("-fx-padding: 20;");
            listaProductos.getChildren().add(vacio);
            return;
        }
        for (int i = 0; i < activos.size(); i++) {
            Producto producto = activos.get(i);
            Spinner<Integer> cantidad = new Spinner<>(0, MAXIMO_POR_PRODUCTO, 0);
            cantidad.setPrefWidth(86);
            cantidad.valueProperty().addListener((obs, antes, ahora) -> actualizarResumen());
            cantidades.put(producto, cantidad);

            VBox textos = Componentes.dosLineas(producto.nombre(), producto.descripcion());
            HBox.setHgrow(textos, Priority.ALWAYS);
            Label precio = etiqueta(Formato.moneda(producto.precio()), "dinero");
            precio.setMinWidth(90);
            precio.setAlignment(Pos.CENTER_RIGHT);
            HBox fila = new HBox(18, textos, precio, cantidad);
            fila.setAlignment(Pos.CENTER_LEFT);
            fila.setStyle("-fx-padding: 12 18 12 18;");
            if (i > 0) {
                listaProductos.getChildren().add(Componentes.separador());
            }
            listaProductos.getChildren().add(fila);
        }
    }

    private void actualizarResumen() {
        BigDecimal suma = BigDecimal.ZERO;
        int articulos = 0;
        StringBuilder lineas = new StringBuilder();
        for (Map.Entry<Producto, Spinner<Integer>> entrada : cantidades.entrySet()) {
            int cantidad = entrada.getValue().getValue();
            if (cantidad > 0) {
                suma = suma.add(entrada.getKey().precio().multiply(BigDecimal.valueOf(cantidad)));
                articulos += cantidad;
                lineas.append(cantidad).append(" × ").append(entrada.getKey().nombre()).append('\n');
            }
        }
        resumen.setText(articulos == 0 ? "Aún no has elegido productos." : lineas.toString().trim());
        total.setText(Formato.moneda(suma));
        enviar.setDisable(articulos == 0);
    }

    private void enviar() {
        List<ItemPedido> items = cantidades.entrySet().stream()
                .filter(e -> e.getValue().getValue() > 0)
                .map(e -> new ItemPedido(e.getKey().id(), e.getValue().getValue()))
                .toList();
        if (items.isEmpty()) {
            aviso.error("Elige al menos un producto.");
            return;
        }
        aviso.limpiar();
        enviar.setDisable(true);
        enviar.setText("Enviando…");
        Tareas.ejecutar(() -> ventana.api().crearPedido(observaciones.getText(), items),
                pedido -> ventana.irADetalle(pedido.id(), "Tu pedido #" + pedido.id() + " fue enviado a la cafetería."),
                error -> {
                    aviso.error(error);
                    enviar.setText("Enviar pedido");
                    enviar.setDisable(false);
                });
    }
}
