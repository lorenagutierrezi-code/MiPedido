package com.mipedido.escritorio.ui;

import static com.mipedido.escritorio.ui.Componentes.etiqueta;

import com.mipedido.escritorio.modelo.EstadoPedido;
import com.mipedido.escritorio.modelo.Pedido;
import com.mipedido.escritorio.modelo.Producto;
import com.mipedido.escritorio.modelo.Rol;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Resumen: las mismas cifras del panel web y los pedidos más recientes. */
public class VistaResumen extends VBox implements Vista {

    private static final int RECIENTES = 6;

    private final VentanaPrincipal ventana;
    private final GridPane metricas = new GridPane();
    private final TableView<Pedido> tabla = TablaPedidos.crear(false);
    private final Aviso aviso = new Aviso();

    public VistaResumen(VentanaPrincipal ventana) {
        this.ventana = ventana;
        String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale.of("es", "CO")));
        Label subtitulo = new Label(fecha.substring(0, 1).toUpperCase() + fecha.substring(1));

        metricas.setHgap(16);
        for (int i = 0; i < 4; i++) {
            javafx.scene.layout.ColumnConstraints columna = new javafx.scene.layout.ColumnConstraints();
            columna.setPercentWidth(25);
            metricas.getColumnConstraints().add(columna);
        }

        Label verTodos = etiqueta("Ver todos los pedidos", "enlace");
        verTodos.setOnMouseClicked(evento -> ventana.irAPedidos());
        HBox tituloTabla = new HBox(etiqueta("Pedidos recientes", "titulo-seccion"), Componentes.espacio(), verTodos);
        tituloTabla.setAlignment(Pos.BASELINE_LEFT);

        tabla.setPlaceholder(new Label("Todavía no hay pedidos."));
        TablaPedidos.alAbrir(tabla, pedido -> ventana.irADetalle(pedido.id(), null));
        tabla.setFixedCellSize(46);
        tabla.setPrefHeight(46 * RECIENTES + 40);
        tabla.setMaxHeight(46 * RECIENTES + 40);

        VBox contenido = VentanaPrincipal.contenido(
                Componentes.encabezado("RESUMEN", "Hola, " + ventana.sesion().usuario(), subtitulo,
                        Componentes.secundario("Actualizar", this::recargar)),
                aviso, metricas, tituloTabla, tabla);
        getChildren().add(contenido);
        VBox.setVgrow(contenido, Priority.ALWAYS);
    }

    @Override
    public String ruta() {
        return "Resumen";
    }

    @Override
    public void recargar() {
        aviso.limpiar();
        Tareas.ejecutar(() -> new Datos(ventana.api().listarProductos(), ventana.api().listarPedidos()),
                this::mostrar, aviso::error);
    }

    private record Datos(List<Producto> productos, List<Pedido> pedidos) {
    }

    private void mostrar(Datos datos) {
        List<Pedido> pedidos = datos.pedidos();
        metricas.getChildren().clear();
        if (ventana.rol() == Rol.CLIENTE) {
            long enCurso = pedidos.stream().filter(p -> !p.estado().esFinal()).count();
            long listos = contar(pedidos, EstadoPedido.LISTO);
            agregar(0, "Mis pedidos", pedidos.size(), "Desde que creaste tu cuenta");
            agregar(1, "En curso", enCurso, "Pendientes o en preparación");
            agregar(2, "Listos para recoger", listos, "Pasa por el mostrador");
            agregar(3, "Productos en el menú", datos.productos().size(), "Disponibles hoy");
        } else {
            long activos = datos.productos().stream().filter(Producto::activo).count();
            String notaProductos = ventana.rol() == Rol.ADMINISTRADOR
                    ? datos.productos().size() + " registrados en total" : "Disponibles en el menú";
            agregar(0, "Productos activos", activos, notaProductos);
            agregar(1, "Pedidos pendientes", contar(pedidos, EstadoPedido.PENDIENTE), "Esperan preparación");
            agregar(2, "En preparación", contar(pedidos, EstadoPedido.EN_PREPARACION), "En cocina ahora");
            agregar(3, "Listos para entregar", contar(pedidos, EstadoPedido.LISTO), "Esperan en el mostrador");
        }
        tabla.getItems().setAll(pedidos.subList(0, Math.min(RECIENTES, pedidos.size())));
    }

    private static long contar(List<Pedido> pedidos, EstadoPedido estado) {
        return pedidos.stream().filter(p -> p.estado() == estado).count();
    }

    private void agregar(int columna, String nombre, long valor, String nota) {
        javafx.scene.layout.Region acento = new javafx.scene.layout.Region();
        acento.getStyleClass().add("metrica-acento");
        VBox caja = new VBox(acento, etiqueta(nombre, "metrica-nombre"),
                etiqueta(String.valueOf(valor), "metrica-valor"), etiqueta(nota, "metrica-nota"));
        caja.getStyleClass().addAll("superficie", "metrica");
        caja.setMaxWidth(Double.MAX_VALUE);
        metricas.add(caja, columna, 0);
    }
}
