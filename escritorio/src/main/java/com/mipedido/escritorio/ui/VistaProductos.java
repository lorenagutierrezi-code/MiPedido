package com.mipedido.escritorio.ui;

import com.mipedido.escritorio.modelo.DatosProducto;
import com.mipedido.escritorio.modelo.Producto;
import com.mipedido.escritorio.modelo.Rol;
import com.mipedido.escritorio.util.Formato;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Productos: consulta para todos; crear, editar y ocultar para el administrador. */
public class VistaProductos extends VBox implements Vista {

    private final VentanaPrincipal ventana;
    private final boolean administra;
    private final TableView<Producto> tabla = new TableView<>();
    private final TextField busqueda = new TextField();
    private final Label subtitulo = new Label("Cargando…");
    private final Aviso aviso = new Aviso();
    private List<Producto> productos = List.of();

    public VistaProductos(VentanaPrincipal ventana) {
        this.ventana = ventana;
        this.administra = ventana.rol().puedeGestionarProductos();

        busqueda.setPromptText("Buscar por nombre o descripción");
        busqueda.getStyleClass().add("campo-busqueda");
        busqueda.textProperty().addListener((obs, antes, ahora) -> filtrar());

        construirTabla();
        VBox.setVgrow(tabla, Priority.ALWAYS);

        List<Node> acciones = new ArrayList<>(List.of(busqueda));
        if (administra) {
            acciones.add(Componentes.primario("Nuevo producto", () -> editar(null)));
        }
        String titulo = ventana.rol() == Rol.CLIENTE ? "Menú" : "Productos";
        VBox contenido = VentanaPrincipal.contenido(
                Componentes.encabezado("CATÁLOGO", titulo, subtitulo, acciones.toArray(Node[]::new)),
                aviso, tabla);
        VBox.setVgrow(contenido, Priority.ALWAYS);
        getChildren().add(contenido);
    }

    @Override
    public String ruta() {
        return ventana.rol() == Rol.CLIENTE ? "Menú" : "Productos";
    }

    @Override
    public void recargar() {
        Tareas.ejecutar(() -> ventana.api().listarProductos(), lista -> {
            productos = lista;
            long activos = lista.stream().filter(Producto::activo).count();
            subtitulo.setText(administra
                    ? activos + " disponibles de " + lista.size() + " productos"
                    : activos + " productos disponibles");
            filtrar();
        }, aviso::error);
    }

    private void construirTabla() {
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("No hay productos que coincidan."));
        TableColumn<Producto, Producto> nombre = Componentes.columnaGrafica("PRODUCTO",
                p -> Componentes.dosLineas(p.nombre(), p.descripcion()), 360);
        TableColumn<Producto, Producto> precio = Componentes.aLaDerecha(Componentes.columnaGrafica("PRECIO",
                p -> Componentes.etiqueta(Formato.moneda(p.precio()), "dinero"), 120));
        TableColumn<Producto, Producto> estado = Componentes.columnaGrafica("DISPONIBILIDAD",
                p -> p.activo() ? Componentes.indicador("Disponible", "punto-disponible")
                        : Componentes.indicador("Oculto del menú", "punto-oculto"), 170);
        tabla.getColumns().addAll(List.of(nombre, precio, estado));
        if (administra) {
            tabla.getColumns().add(Componentes.columnaGrafica("", this::acciones, 200));
        }
        tabla.setFixedCellSize(54);
    }

    private HBox acciones(Producto producto) {
        Button editar = Componentes.boton("Editar", "boton-texto", () -> editar(producto));
        Button disponibilidad = Componentes.boton(producto.activo() ? "Ocultar" : "Mostrar en menú",
                "boton-texto", () -> cambiarDisponibilidad(producto));
        HBox caja = new HBox(6, editar, disponibilidad);
        caja.setAlignment(Pos.CENTER_RIGHT);
        return caja;
    }

    private void filtrar() {
        String texto = busqueda.getText() == null ? "" : busqueda.getText().trim().toLowerCase(Locale.ROOT);
        tabla.getItems().setAll(productos.stream()
                .filter(p -> texto.isEmpty()
                        || p.nombre().toLowerCase(Locale.ROOT).contains(texto)
                        || p.descripcion().toLowerCase(Locale.ROOT).contains(texto))
                .toList());
    }

    private void editar(Producto producto) {
        new DialogoProducto(getScene().getWindow(), producto).showAndWait().ifPresent(datos -> guardar(producto, datos));
    }

    private void guardar(Producto original, DatosProducto datos) {
        aviso.limpiar();
        Tareas.ejecutar(() -> original == null
                        ? ventana.api().crearProducto(datos)
                        : ventana.api().actualizarProducto(original.id(), datos),
                guardado -> {
                    aviso.exito("Producto «" + guardado.nombre() + "» guardado correctamente.");
                    recargar();
                }, aviso::error);
    }

    private void cambiarDisponibilidad(Producto producto) {
        aviso.limpiar();
        Tareas.ejecutar(() -> ventana.api().cambiarDisponibilidad(producto.id(), !producto.activo()),
                actualizado -> {
                    aviso.exito("«" + actualizado.nombre() + "» ahora está "
                            + (actualizado.activo() ? "disponible." : "oculto."));
                    recargar();
                }, aviso::error);
    }
}
