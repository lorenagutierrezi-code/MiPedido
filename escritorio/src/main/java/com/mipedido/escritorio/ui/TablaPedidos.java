package com.mipedido.escritorio.ui;

import com.mipedido.escritorio.modelo.Pedido;
import com.mipedido.escritorio.util.Formato;
import java.util.function.Consumer;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;

/** Tabla de pedidos compartida por el resumen y la lista de pedidos. */
final class TablaPedidos {

    private TablaPedidos() {
    }

    static TableView<Pedido> crear(boolean ordenable) {
        TableView<Pedido> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        var numero = Componentes.<Pedido>columna("PEDIDO", p -> "#" + p.id(), 90);
        var cliente = Componentes.<Pedido>columna("CLIENTE", Pedido::nombreCliente, 170);
        var fecha = Componentes.<Pedido>columnaGrafica("FECHA",
                p -> new Label(Formato.fecha(p.creadoEn())), 170);
        var articulos = Componentes.<Pedido>columnaGrafica("PRODUCTOS",
                p -> Componentes.dosLineas(resumenDetalles(p), p.cantidadArticulos() + (p.cantidadArticulos() == 1 ? " artículo" : " artículos")), 260);
        var total = Componentes.aLaDerecha(Componentes.<Pedido>columnaGrafica("TOTAL",
                p -> Componentes.etiqueta(Formato.moneda(p.total()), "dinero"), 110));
        var estado = Componentes.<Pedido>columnaGrafica("ESTADO", p -> Componentes.estado(p.estado()), 150);
        if (ordenable) {
            numero.setSortable(true);
            numero.setComparator((a, b) -> Long.compare(a.id(), b.id()));
            cliente.setSortable(true);
            total.setSortable(true);
            total.setComparator((a, b) -> a.total().compareTo(b.total()));
        }
        tabla.getColumns().addAll(java.util.List.of(numero, cliente, fecha, articulos, total, estado));
        return tabla;
    }

    static void alAbrir(TableView<Pedido> tabla, Consumer<Pedido> accion) {
        tabla.setRowFactory(t -> {
            TableRow<Pedido> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (!fila.isEmpty() && evento.getButton() == MouseButton.PRIMARY && evento.getClickCount() == 1) {
                    accion.accept(fila.getItem());
                }
            });
            fila.setStyle("-fx-cursor: hand;");
            return fila;
        });
        tabla.setOnKeyPressed(evento -> {
            Pedido elegido = tabla.getSelectionModel().getSelectedItem();
            if (evento.getCode() == KeyCode.ENTER && elegido != null) {
                accion.accept(elegido);
            }
        });
    }

    private static String resumenDetalles(Pedido pedido) {
        if (pedido.detalles().isEmpty()) {
            return "Sin productos";
        }
        String primero = pedido.detalles().get(0).cantidad() + " × " + pedido.detalles().get(0).nombreProducto();
        int resto = pedido.detalles().size() - 1;
        return resto > 0 ? primero + " y " + resto + " más" : primero;
    }
}
